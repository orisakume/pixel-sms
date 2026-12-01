package com.pixelsms.app;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileNotFoundException;

public final class MmsPduProvider extends ContentProvider {
    static Uri uri(Context context, String token) {
        return new Uri.Builder().scheme("content").authority(context.getPackageName() + ".mms").appendPath(token).build();
    }

    static File file(Context context, String token) {
        return new File(context.getCacheDir(), "mms-" + token);
    }

    @Override public boolean onCreate() { return true; }

    @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        String token = uri.getLastPathSegment();
        if (uri.getPathSegments().size() != 1 || token == null || !token.matches("[a-f0-9-]{36}")) {
            throw new FileNotFoundException();
        }
        File file = file(getContext(), token);
        if (!file.isFile()) throw new FileNotFoundException();
        return switch (mode) {
            case "r" -> ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
            case "w", "wt" -> ParcelFileDescriptor.open(file,
                ParcelFileDescriptor.MODE_WRITE_ONLY | ParcelFileDescriptor.MODE_TRUNCATE);
            default -> throw new FileNotFoundException();
        };
    }

    @Override public String getType(Uri uri) { return "application/vnd.wap.mms-message"; }
    @Override public Cursor query(Uri uri, String[] columns, String selection, String[] args, String order) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] args) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String selection, String[] args) { throw new UnsupportedOperationException(); }
}
