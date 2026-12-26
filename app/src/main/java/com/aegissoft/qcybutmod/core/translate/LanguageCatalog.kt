package com.aegissoft.qcybutmod.core.translate

import android.content.Context
import com.google.mlkit.nl.translate.TranslateLanguage

data class SupportedLanguage(
    val code: String,          // BCP-47 / ML Kit code
    val nameTr: String,        // Turkish display name
    val nativeName: String,    // Native language display name
    val flag: String           // Country flag representation or symbol
)

object LanguageCatalog {
    private const val PREFS_NAME = "qcy_translate_prefs"
    private const val KEY_FAVORITES = "favorite_languages"

    val ALL_LANGUAGES: List<SupportedLanguage> = listOf(
        SupportedLanguage(TranslateLanguage.TURKISH, "Turkish", "Türkçe", "🇹🇷"),
        SupportedLanguage(TranslateLanguage.ENGLISH, "English", "English", "🇬🇧"),
        SupportedLanguage(TranslateLanguage.GERMAN, "German", "Deutsch", "🇩🇪"),
        SupportedLanguage(TranslateLanguage.FRENCH, "French", "Français", "🇫🇷"),
        SupportedLanguage(TranslateLanguage.SPANISH, "Spanish", "Español", "🇪🇸"),
        SupportedLanguage(TranslateLanguage.ITALIAN, "Italian", "Italiano", "🇮🇹"),
        SupportedLanguage(TranslateLanguage.RUSSIAN, "Russian", "Русский", "🇷🇺"),
        SupportedLanguage(TranslateLanguage.ARABIC, "Arabic", "العربية", "🇸🇦"),
        SupportedLanguage(TranslateLanguage.JAPANESE, "Japanese", "日本語", "🇯🇵"),
        SupportedLanguage(TranslateLanguage.KOREAN, "Korean", "한국어", "🇰🇷"),
        SupportedLanguage(TranslateLanguage.CHINESE, "Chinese", "中文", "🇨🇳"),
        SupportedLanguage(TranslateLanguage.PORTUGUESE, "Portuguese", "Português", "🇵🇹"),
        SupportedLanguage(TranslateLanguage.DUTCH, "Dutch", "Nederlands", "🇳🇱"),
        SupportedLanguage(TranslateLanguage.POLISH, "Polish", "Polski", "🇵🇱"),
        SupportedLanguage(TranslateLanguage.UKRAINIAN, "Ukrainian", "Українська", "🇺🇦"),
        SupportedLanguage(TranslateLanguage.GREEK, "Greek", "Ελληνικά", "🇬🇷"),
        SupportedLanguage(TranslateLanguage.SWEDISH, "Swedish", "Svenska", "🇸🇪"),
        SupportedLanguage(TranslateLanguage.NORWEGIAN, "Norwegian", "Norsk", "🇳🇴"),
        SupportedLanguage(TranslateLanguage.DANISH, "Danish", "Dansk", "🇩🇰"),
        SupportedLanguage(TranslateLanguage.FINNISH, "Finnish", "Suomi", "🇫🇮"),
        SupportedLanguage(TranslateLanguage.CZECH, "Czech", "Čeština", "🇨🇿"),
        SupportedLanguage(TranslateLanguage.HUNGARIAN, "Hungarian", "Magyar", "🇭🇺"),
        SupportedLanguage(TranslateLanguage.ROMANIAN, "Romanian", "Română", "🇷🇴"),
        SupportedLanguage(TranslateLanguage.BULGARIAN, "Bulgarian", "Български", "🇧🇬"),
        SupportedLanguage(TranslateLanguage.CROATIAN, "Croatian", "Hrvatski", "🇭🇷"),
        SupportedLanguage(TranslateLanguage.SLOVAK, "Slovak", "Slovenčina", "🇸🇰"),
        SupportedLanguage(TranslateLanguage.SLOVENIAN, "Slovenian", "Slovenščina", "🇸🇮"),
        SupportedLanguage(TranslateLanguage.HINDI, "Hindi", "हिन्दी", "🇮🇳"),
        SupportedLanguage(TranslateLanguage.INDONESIAN, "Indonesian", "Bahasa Indonesia", "🇮🇩"),
        SupportedLanguage(TranslateLanguage.MALAY, "Malay", "Bahasa Melayu", "🇲🇾"),
        SupportedLanguage(TranslateLanguage.THAI, "Thai", "ไทย", "🇹🇭"),
        SupportedLanguage(TranslateLanguage.VIETNAMESE, "Vietnamese", "Tiếng Việt", "🇻🇳"),
        SupportedLanguage(TranslateLanguage.HEBREW, "Hebrew", "עברית", "🇮🇱"),
        SupportedLanguage(TranslateLanguage.PERSIAN, "Persian", "فارسی", "🇮🇷"),
        SupportedLanguage(TranslateLanguage.URDU, "Urdu", "اردو", "🇵🇰"),
        SupportedLanguage(TranslateLanguage.BENGALI, "Bengali", "বাংলা", "🇧🇩"),
        SupportedLanguage(TranslateLanguage.CATALAN, "Catalan", "Català", "🇪🇸"),
        SupportedLanguage(TranslateLanguage.ALBANIAN, "Albanian", "Shqip", "🇦🇱"),
        SupportedLanguage(TranslateLanguage.ESTONIAN, "Estonian", "Eesti", "🇪🇪"),
        SupportedLanguage(TranslateLanguage.LATVIAN, "Latvian", "Latviešu", "🇱🇻"),
        SupportedLanguage(TranslateLanguage.LITHUANIAN, "Lithuanian", "Lietuvių", "🇱🇹"),
        SupportedLanguage(TranslateLanguage.MACEDONIAN, "Macedonian", "Македонски", "🇲🇰"),
        SupportedLanguage(TranslateLanguage.BELARUSIAN, "Belarusian", "Беларуская", "🇧🇾"),
        SupportedLanguage(TranslateLanguage.GEORGIAN, "Georgian", "ქართული", "🇬🇪"),
        SupportedLanguage(TranslateLanguage.IRISH, "Irish", "Gaeilge", "🇮🇪"),
        SupportedLanguage(TranslateLanguage.ICELANDIC, "Icelandic", "Íslenska", "🇮🇸"),
        SupportedLanguage(TranslateLanguage.AFRIKAANS, "Afrikaans", "Afrikaans", "🇿🇦"),
        SupportedLanguage(TranslateLanguage.SWAHILI, "Swahili", "Kiswahili", "🇰🇪"),
        SupportedLanguage(TranslateLanguage.TAGALOG, "Tagalog", "Tagalog", "🇵🇭"),
        SupportedLanguage(TranslateLanguage.WELSH, "Welsh", "Cymraeg", "🏴󠁧󠁢󠁷󠁬󠁳󠁿"),
        SupportedLanguage(TranslateLanguage.GALICIAN, "Galician", "Galego", "🇪🇸"),
        SupportedLanguage(TranslateLanguage.GUJARATI, "Gujarati", "ગુજરાતી", "🇮🇳"),
        SupportedLanguage(TranslateLanguage.KANNADA, "Kannada", "ಕನ್ನಡ", "🇮🇳"),
        SupportedLanguage(TranslateLanguage.MARATHI, "Marathi", "मराठी", "🇮🇳"),
        SupportedLanguage(TranslateLanguage.TAMIL, "Tamil", "தமிழ்", "🇮🇳"),
        SupportedLanguage(TranslateLanguage.TELUGU, "Telugu", "తెలుగు", "🇮🇳"),
        // Official ML Kit list (developers.google.com/ml-kit/language/translation/
        // translation-language-support) has 59 languages — these two completed it
        SupportedLanguage(TranslateLanguage.HAITIAN_CREOLE, "Haitian Creole", "Kreyòl ayisyen", "🇭🇹"),
        SupportedLanguage(TranslateLanguage.MALTESE, "Maltese", "Malti", "🇲🇹"),
        SupportedLanguage(TranslateLanguage.ESPERANTO, "Esperanto", "Esperanto", "🌐")
    )

    val DEFAULT_SOURCE: SupportedLanguage = ALL_LANGUAGES.first { it.code == TranslateLanguage.TURKISH }
    val DEFAULT_TARGET: SupportedLanguage = ALL_LANGUAGES.first { it.code == TranslateLanguage.ENGLISH }

    fun findByCode(code: String): SupportedLanguage {
        return ALL_LANGUAGES.find { it.code.equals(code, ignoreCase = true) } ?: DEFAULT_TARGET
    }

    fun getFavoriteLanguages(context: Context): List<SupportedLanguage> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getStringSet(KEY_FAVORITES, null)
        if (saved == null || saved.isEmpty()) {
            val defaults = listOf(
                TranslateLanguage.TURKISH,
                TranslateLanguage.ENGLISH,
                TranslateLanguage.GERMAN,
                TranslateLanguage.RUSSIAN,
                TranslateLanguage.ARABIC,
                TranslateLanguage.FRENCH,
                TranslateLanguage.SPANISH,
                TranslateLanguage.JAPANESE
            )
            return ALL_LANGUAGES.filter { defaults.contains(it.code) }
        }
        return ALL_LANGUAGES.filter { saved.contains(it.code) }
    }

    fun toggleFavorite(context: Context, code: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY_FAVORITES, null)?.toMutableSet()
            ?: mutableSetOf(
                TranslateLanguage.TURKISH,
                TranslateLanguage.ENGLISH,
                TranslateLanguage.GERMAN,
                TranslateLanguage.RUSSIAN,
                TranslateLanguage.ARABIC,
                TranslateLanguage.FRENCH,
                TranslateLanguage.SPANISH,
                TranslateLanguage.JAPANESE
            )
        if (current.contains(code)) {
            if (current.size > 1) current.remove(code)
        } else {
            current.add(code)
        }
        prefs.edit().putStringSet(KEY_FAVORITES, current).apply()
    }
}
