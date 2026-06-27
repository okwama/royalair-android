package com.cit.airlogix.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {

    /**
     * Return a context wrapped with the desired locale. Call this in Activity.attachBaseContext for
     * reliable locale injection.
     */
    fun wrap(context: Context, languageCode: String): Context {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    /** BCP-47 code → display name in that language. */
    fun displayName(code: String): String {
        val locale = Locale(code)
        return locale.getDisplayLanguage(locale).replaceFirstChar { it.uppercase() }
    }
}
