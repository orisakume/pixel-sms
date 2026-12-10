package com.pixelsms.app;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class AppLanguage {
    static final String KEY = "appLanguage";
    static final String[] CODES = {"", "en", "fr", "ru", "hi", "te", "ta", "bn"};
    static final String[] NAMES = {"Device language", "English", "Français", "Русский", "हिन्दी", "తెలుగు", "தமிழ்", "বাংলা"};
    private static final Map<String, String[]> LABELS = new HashMap<>();

    static {
        String table = """
            Messages|Messages|Сообщения|संदेश|సందేశాలు|செய்திகள்|বার্তা
            People|Contacts|Контакты|लोग|వ్యక్తులు|தொடர்புகள்|পরিচিতি
            Themes|Thèmes|Темы|थीम|థీమ్‌లు|தீம்கள்|থিম
            Settings|Paramètres|Настройки|सेटिंग्स|సెట్టింగ్‌లు|அமைப்புகள்|সেটিংস
            App language|Langue de l’application|Язык приложения|ऐप की भाषा|యాప్ భాష|செயலி மொழி|অ্যাপের ভাষা
            Device language|Langue de l’appareil|Язык устройства|डिवाइस की भाषा|పరికరం భాష|சாதன மொழி|ডিভাইসের ভাষা
            Appearance|Apparence|Оформление|दिखावट|రూపం|தோற்றம்|চেহারা
            Fonts|Polices|Шрифты|फ़ॉन्ट|ఫాంట్‌లు|எழுத்துருக்கள்|ফন্ট
            App icon|Icône de l’application|Значок приложения|ऐप आइकन|యాప్ చిహ్నం|செயலி சின்னம்|অ্যাপ আইকন
            App lock|Verrouillage de l’application|Блокировка приложения|ऐप लॉक|యాప్ లాక్|செயலி பூட்டு|অ্যাপ লক
            Quick Settings|Réglages rapides|Быстрые настройки|त्वरित सेटिंग्स|త్వరిత సెట్టింగ్‌లు|விரைவு அமைப்புகள்|দ্রুত সেটিংস
            About Pixel SMS|À propos de Pixel SMS|О Pixel SMS|Pixel SMS के बारे में|Pixel SMS గురించి|Pixel SMS பற்றி|Pixel SMS সম্পর্কে
            New conversation|Nouvelle conversation|Новый чат|नई बातचीत|కొత్త సంభాషణ|புதிய உரையாடல்|নতুন কথোপকথন
            Search messages|Rechercher des messages|Поиск сообщений|संदेश खोजें|సందేశాలను వెతకండి|செய்திகளைத் தேடு|বার্তা খুঁজুন
            Inbox options|Options de la boîte de réception|Параметры входящих|इनबॉक्स विकल्प|ఇన్‌బాక్స్ ఎంపికలు|இன்பாக்ஸ் விருப்பங்கள்|ইনবক্স অপশন
            Conversation options|Options de la conversation|Параметры чата|बातचीत के विकल्प|సంభాషణ ఎంపికలు|உரையாடல் விருப்பங்கள்|কথোপকথনের অপশন
            Name or phone number|Nom ou numéro|Имя или номер|नाम या फ़ोन नंबर|పేరు లేదా ఫోన్ నంబర్|பெயர் அல்லது தொலைபேசி எண்|নাম বা ফোন নম্বর
            Message actions|Actions du message|Действия с сообщением|संदेश की कार्रवाइयाँ|సందేశ చర్యలు|செய்தி செயல்கள்|বার্তার কাজ
            Copy text|Copier le texte|Копировать текст|टेक्स्ट कॉपी करें|వచనాన్ని కాపీ చేయండి|உரையை நகலெடு|লেখা কপি করুন
            Delete message|Supprimer le message|Удалить сообщение|संदेश हटाएँ|సందేశాన్ని తొలగించండి|செய்தியை நீக்கு|বার্তা মুছুন
            Translate|Traduire|Перевести|अनुवाद करें|అనువదించండి|மொழிபெயர்|অনুবাদ করুন
            Recently deleted|Supprimés récemment|Недавно удалённые|हाल में हटाए गए|ఇటీవల తొలగించినవి|சமீபத்தில் நீக்கியவை|সম্প্রতি মুছে ফেলা
            Scheduled SMS|SMS programmés|Запланированные SMS|शेड्यूल किए गए SMS|షెడ్యూల్ చేసిన SMS|திட்டமிட்ட SMS|নির্ধারিত SMS
            Private conversations|Conversations privées|Приватные чаты|निजी बातचीत|ప్రైవేట్ సంభాషణలు|தனிப்பட்ட உரையாடல்கள்|ব্যক্তিগত কথোপকথন
            Live preview|Aperçu en direct|Предпросмотр|लाइव पूर्वावलोकन|ప్రత్యక్ష ప్రివ్యూ|நேரடி முன்னோட்டம்|লাইভ প্রিভিউ
            Active theme|Thème actif|Активная тема|सक्रिय थीम|సక్రియ థీమ్|செயலில் உள்ள தீம்|সক্রিয় থিম
            All|Tout|Все|सभी|అన్నీ|அனைத்தும்|সব
            Featured|Sélection|Избранное|चुनिंदा|ప్రత్యేకం|சிறப்புத் தேர்வு|বিশেষ
            Seasonal|Saisons|Сезоны|मौसमी|ఋతువులు|பருவங்கள்|ঋতু
            Festivals|Fêtes|Праздники|त्योहार|పండుగలు|பண்டிகைகள்|উৎসব
            Featured themes|Thèmes sélectionnés|Избранные темы|चुनिंदा थीम|ప్రత్యేక థీమ్‌లు|சிறப்புத் தீம்கள்|বিশেষ থিম
            Seasonal themes|Thèmes saisonniers|Сезонные темы|मौसमी थीम|ఋతువుల థీమ్‌లు|பருவத் தீம்கள்|ঋতুভিত্তিক থিম
            Festival themes|Thèmes festifs|Праздничные темы|त्योहारों की थीम|పండుగ థీమ్‌లు|பண்டிகைத் தீம்கள்|উৎসবের থিম
            Theme options|Options des thèmes|Параметры тем|थीम विकल्प|థీమ్ ఎంపికలు|தீம் விருப்பங்கள்|থিম অপশন
            Colors|Couleurs|Цвета|रंग|రంగులు|நிறங்கள்|রং
            Automatic Themes|Thèmes automatiques|Автоматические темы|स्वचालित थीम|ఆటోమేటిక్ థీమ్‌లు|தானியங்கி தீம்கள்|স্বয়ংক্রিয় থিম
            Community theme|Thème communautaire|Тема сообщества|समुदाय की थीम|కమ్యూనిటీ థీమ్|சமூகத் தீம்|কমিউনিটি থিম
            Send|Envoyer|Отправить|भेजें|పంపండి|அனுப்பு|পাঠান
            Cancel|Annuler|Отмена|रद्द करें|రద్దు చేయండి|ரத்து செய்|বাতিল
            Back|Retour|Назад|वापस|వెనక్కి|பின்செல்|ফিরুন
            On|Activé|Вкл.|चालू|ఆన్|இயக்கு|চালু
            Off|Désactivé|Выкл.|बंद|ఆఫ్|முடக்கு|বন্ধ
            Spam & blocked|Spam et blocages|Спам и блокировки|स्पैम और ब्लॉक किए गए|స్పామ్ మరియు బ్లాక్ చేసినవి|ஸ்பேம் மற்றும் தடுத்தவை|স্প্যাম ও ব্লক করা
            Automatic spam detection|Détection automatique du spam|Автоопределение спама|स्वचालित स्पैम पहचान|ఆటోమేటిక్ స్పామ్ గుర్తింపు|தானாக ஸ்பேம் கண்டறிதல்|স্বয়ংক্রিয় স্প্যাম শনাক্তকরণ
            Unread|Non lus|Непрочитанные|अपठित|చదవనివి|படிக்காதவை|অপঠিত
            Favorites|Favoris|Избранное|पसंदीदा|ఇష్టమైనవి|பிடித்தவை|পছন্দের
            Archived|Archivés|Архив|संग्रहीत|ఆర్కైవ్|காப்பகம்|আর্কাইভ
            Mark as read|Marquer comme lu|Отметить прочитанным|पढ़ा हुआ चिह्नित करें|చదివినట్లు గుర్తించండి|படித்ததாகக் குறி|পঠিত হিসেবে চিহ্নিত করুন
            Mark as unread|Marquer comme non lu|Отметить непрочитанным|अपठित चिह्नित करें|చదవనట్లు గుర్తించండి|படிக்காததாகக் குறி|অপঠিত হিসেবে চিহ্নিত করুন
            Mark all as read|Tout marquer comme lu|Отметить всё прочитанным|सभी को पढ़ा हुआ चिह्नित करें|అన్నీ చదివినట్లు గుర్తించండి|அனைத்தையும் படித்ததாகக் குறி|সব পঠিত হিসেবে চিহ্নিত করুন
            Select conversations|Sélectionner des conversations|Выбрать чаты|बातचीत चुनें|సంభాషణలను ఎంచుకోండి|உரையாடல்களைத் தேர்ந்தெடு|কথোপকথন নির্বাচন করুন
            Schedule SMS|Programmer un SMS|Запланировать SMS|SMS शेड्यूल करें|SMS షెడ్యూల్ చేయండి|SMS திட்டமிடு|SMS নির্ধারণ করুন
            Scheduled messages|Messages programmés|Запланированные сообщения|शेड्यूल किए गए संदेश|షెడ్యూల్ చేసిన సందేశాలు|திட்டமிட்ட செய்திகள்|নির্ধারিত বার্তা
            Send SMS|Envoyer un SMS|Отправить SMS|SMS भेजें|SMS పంపండి|SMS அனுப்பு|SMS পাঠান
            Send message|Envoyer le message|Отправить сообщение|संदेश भेजें|సందేశం పంపండి|செய்தியை அனுப்பு|বার্তা পাঠান
            Text message|Message texte|Текстовое сообщение|टेक्स्ट संदेश|వచన సందేశం|உரைச் செய்தி|টেক্সট বার্তা
            Search|Rechercher|Поиск|खोजें|వెతకండి|தேடு|খুঁজুন
            No matching conversations|Aucune conversation trouvée|Чаты не найдены|कोई मिलती-जुलती बातचीत नहीं|సరిపోలే సంభాషణలు లేవు|பொருந்தும் உரையாடல்கள் இல்லை|কোনো কথোপকথন মেলেনি
            Name, number, or message|Nom, numéro ou message|Имя, номер или сообщение|नाम, नंबर या संदेश|పేరు, నంబర్ లేదా సందేశం|பெயர், எண் அல்லது செய்தி|নাম, নম্বর বা বার্তা
            Conversation wallpaper|Fond de la conversation|Фон чата|बातचीत का वॉलपेपर|సంభాషణ వాల్‌పేపర్|உரையாடல் பின்னணி|কথোপকথনের ওয়ালপেপার
            Choose a photo|Choisir une photo|Выбрать фото|फ़ोटो चुनें|ఫోటోను ఎంచుకోండి|படத்தைத் தேர்ந்தெடு|ছবি বেছে নিন
            Restore|Restaurer|Восстановить|वापस लाएँ|పునరుద్ధరించండి|மீட்டெடு|পুনরুদ্ধার করুন
            Delete permanently|Supprimer définitivement|Удалить навсегда|हमेशा के लिए हटाएँ|శాశ్వతంగా తొలగించండి|நிரந்தரமாக நீக்கு|স্থায়ীভাবে মুছুন
            Archive|Archiver|Архивировать|संग्रह करें|ఆర్కైవ్ చేయండి|காப்பகப்படுத்து|আর্কাইভ করুন
            Unarchive|Désarchiver|Разархивировать|संग्रह से निकालें|ఆర్కైవ్ నుంచి తీసివేయండి|காப்பகத்திலிருந்து நீக்கு|আর্কাইভ থেকে সরান
            Move to Private|Déplacer vers les conversations privées|Переместить в приватные|निजी में ले जाएँ|ప్రైవేట్‌కు తరలించండి|தனிப்பட்ட பகுதிக்கு நகர்த்து|ব্যক্তিগত তালিকায় নিন
            Remove from Private|Retirer des conversations privées|Убрать из приватных|निजी से हटाएँ|ప్రైవేట్ నుంచి తీసివేయండి|தனிப்பட்ட பகுதியிலிருந்து நீக்கு|ব্যক্তিগত তালিকা থেকে সরান
            Block sender|Bloquer l’expéditeur|Заблокировать отправителя|भेजने वाले को ब्लॉक करें|పంపినవారిని బ్లాక్ చేయండి|அனுப்புநரைத் தடு|প্রেরককে ব্লক করুন
            Unblock sender|Débloquer l’expéditeur|Разблокировать отправителя|भेजने वाले को अनब्लॉक करें|పంపినవారిని అన్‌బ్లాక్ చేయండి|அனுப்புநரை விடுவி|প্রেরককে আনব্লক করুন
            Not spam|Pas un spam|Не спам|स्पैम नहीं|స్పామ్ కాదు|ஸ்பேம் இல்லை|স্প্যাম নয়
            Privacy and security|Confidentialité et sécurité|Конфиденциальность и безопасность|गोपनीयता और सुरक्षा|గోప్యత మరియు భద్రత|தனியுரிமையும் பாதுகாப்பும்|গোপনীয়তা ও নিরাপত্তা
            Recognized sender|Expéditeur reconnu|Распознанный отправитель|पहचाना गया प्रेषक|గుర్తించిన ప్రేషకుడు|அடையாளம் தெரிந்த அனுப்புநர்|পরিচিত প্রেরক
            Automatic festivals|Fêtes automatiques|Автоматические праздничные темы|स्वचालित त्योहार|ఆటోమేటిక్ పండుగలు|தானியங்கி பண்டிகைகள்|স্বয়ংক্রিয় উৎসব
            Automatic seasons|Saisons automatiques|Автоматические сезонные темы|स्वचालित मौसम|ఆటోమేటిక్ ఋతువులు|தானியங்கி பருவங்கள்|স্বয়ংক্রিয় ঋতু
            Animations|Animations|Анимация|ऐनिमेशन|యానిమేషన్లు|அசைவூட்டங்கள்|অ্যানিমেশন
            Full background|Arrière-plan complet|Полный фон|पूरा बैकग्राउंड|పూర్తి నేపథ్యం|முழுப் பின்னணி|সম্পূর্ণ পটভূমি
            Screen privacy|Confidentialité de l’écran|Защита экрана|स्क्रीन गोपनीयता|స్క్రీన్ గోప్యత|திரைத் தனியுரிமை|স্ক্রিন গোপনীয়তা
            Continue|Continuer|Продолжить|जारी रखें|కొనసాగించండి|தொடர்|চালিয়ে যান
            Later|Plus tard|Позже|बाद में|తర్వాత|பின்னர்|পরে
            System|Système|Системная|सिस्टम|సిస్టమ్|அமைப்பு|সিস্টেম
            Light|Clair|Светлая|हल्की|లైట్|ஒளி|হালকা
            Dark|Sombre|Тёмная|गहरी|డార్క్|இருள்|গাঢ়
            Done|Terminé|Готово|हो गया|పూర్తయింది|முடிந்தது|সম্পন্ন
            Save|Enregistrer|Сохранить|सहेजें|సేవ్ చేయండి|சேமி|সংরক্ষণ করুন
            """;
        for (String row : table.split("\\R")) {
            String[] columns = row.split("\\|");
            LABELS.put(columns[0], columns);
        }
    }

    static int column(String code) {
        if (code.isEmpty()) code = Locale.getDefault().getLanguage();
        for (int i = 2; i < CODES.length; i++) {
            if (CODES[i].equals(code)) return i - 1;
        }
        return 0;
    }

    static String text(int column, String english) {
        if (column == 0 || english == null) return english;
        String[] translations = LABELS.get(english);
        return translations == null ? english : translations[column];
    }
}
