package com.pixelsms.app;

import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.common.model.RemoteModelManager;
import com.google.mlkit.nl.languageid.LanguageIdentification;
import com.google.mlkit.nl.translate.TranslateLanguage;
import com.google.mlkit.nl.translate.TranslateRemoteModel;
import com.google.mlkit.nl.translate.Translation;
import com.google.mlkit.nl.translate.TranslatorOptions;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

final class MessageTranslation {
    record Result(String text, String status) {}
    private static final Set<String> pending = new HashSet<>();

    static boolean changing(String code) { return pending.contains(code); }

    static void installed(Consumer<Set<String>> callback) {
        RemoteModelManager.getInstance().getDownloadedModels(TranslateRemoteModel.class).addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                callback.accept(null);
                return;
            }
            Set<String> codes = new HashSet<>();
            for (var model : task.getResult()) codes.add(model.getLanguage());
            codes.add(TranslateLanguage.ENGLISH);
            callback.accept(codes);
        });
    }

    static void setPack(String code, boolean enabled, Consumer<Boolean> callback) {
        if (TranslateLanguage.ENGLISH.equals(code) || !pending.add(code)) return;
        var manager = RemoteModelManager.getInstance();
        var model = new TranslateRemoteModel.Builder(code).build();
        var task = enabled ? manager.download(model, new DownloadConditions.Builder().requireWifi().build())
            : manager.deleteDownloadedModel(model);
        task.addOnCompleteListener(result -> {
            pending.remove(code);
            callback.accept(result.isSuccessful());
        });
    }

    static void translate(String text, String tag, Consumer<Result> callback) {
        String target = TranslateLanguage.fromLanguageTag(tag);
        if (target == null || text.isBlank() || text.length() > 16_000) {
            callback.accept(new Result(null, "This message or target language is unavailable for translation."));
            return;
        }
        installed(packs -> {
            if (packs == null || !packs.contains(target) || changing(target)) {
                callback.accept(new Result(null, "Download the target language pack in App language."));
                return;
            }
            var identifier = LanguageIdentification.getClient();
            identifier.identifyLanguage(text).addOnCompleteListener(task -> {
                identifier.close();
                String source = task.isSuccessful() ? TranslateLanguage.fromLanguageTag(task.getResult()) : null;
                if (source == null || target.equals(source)) {
                    callback.accept(new Result(null, source == null ? "Could not identify the message language." :
                        "This message is already in the target language."));
                    return;
                }
                if (!packs.contains(source) || changing(source) || changing(target)) {
                    callback.accept(new Result(null, "Download the source pack for " +
                        java.util.Locale.forLanguageTag(source).getDisplayLanguage() + " in App language."));
                    return;
                }
                var translator = Translation.getClient(new TranslatorOptions.Builder()
                    .setSourceLanguage(source).setTargetLanguage(target).build());
                translator.translate(text).addOnCompleteListener(result -> {
                    translator.close();
                    callback.accept(result.isSuccessful() ? new Result(result.getResult(), null)
                        : new Result(null, "Could not translate with the installed packs."));
                });
            });
        });
    }
}
