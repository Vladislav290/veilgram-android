package it.belloworld.mercurygram

import org.json.JSONObject
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.FileLog
import org.telegram.messenger.LocaleController

/** The fork's own texts. Russian and English are in the code, the rest is in assets/veil_lang, see langs.py. */
object MgLang {

    private val FILES = setOf("uk", "be", "de", "es", "fr")

    @Volatile
    private var loaded: Pair<String, Map<String, String>>? = null

    @JvmStatic
    fun pick(ru: String, en: String): String {
        val code = LocaleController.getInstance().currentLocale?.language ?: return en
        if (code == "ru") return ru
        if (code !in FILES) return en
        return (loaded?.takeIf { it.first == code } ?: load(code)).second[en] ?: en
    }

    private fun load(code: String): Pair<String, Map<String, String>> {
        val texts = HashMap<String, String>()
        try {
            val json = ApplicationLoader.applicationContext.assets.open("veil_lang/$code.json").bufferedReader().use { JSONObject(it.readText()) }
            json.keys().forEach { texts[it] = json.getString(it) }
        } catch (e: Exception) {
            FileLog.e(e)
        }
        return Pair(code, texts as Map<String, String>).also { loaded = it }
    }
}
