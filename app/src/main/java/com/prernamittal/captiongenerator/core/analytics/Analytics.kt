package com.prernamittal.captiongenerator.core.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * Sends anonymous usage events to Firebase Analytics, so the Firebase console can show which
 * screens and features people use most.
 *
 * Only names and small numbers are sent: a screen name, a tool name, a language code, an export
 * size. Video and audio, caption text, project names and file paths are never passed in here.
 */
object Analytics {

    private var firebase: FirebaseAnalytics? = null

    /** Call once when the app starts. Until then every call below does nothing. */
    fun init(context: Context) {
        firebase = runCatching { FirebaseAnalytics.getInstance(context.applicationContext) }.getOrNull()
    }

    /** Records that [name] is now the screen in front. Shown in the console's screen report. */
    fun screen(name: String) {
        log(FirebaseAnalytics.Event.SCREEN_VIEW, FirebaseAnalytics.Param.SCREEN_NAME to name)
    }

    /**
     * Records one use of a feature.
     *
     * @param event lower case with underscores, at most 40 characters, for example "tool_opened"
     * @param params up to 25 details; values may be String, Int, Long, Float, Double or Boolean
     */
    fun log(event: String, vararg params: Pair<String, Any?>) {
        val target = firebase ?: return
        val bundle = Bundle()
        for ((key, value) in params) {
            when (value) {
                null -> Unit
                is String -> bundle.putString(key, value.take(MAX_TEXT))
                is Int -> bundle.putLong(key, value.toLong())
                is Long -> bundle.putLong(key, value)
                is Float -> bundle.putDouble(key, value.toDouble())
                is Double -> bundle.putDouble(key, value)
                is Boolean -> bundle.putString(key, value.toString())
                else -> bundle.putString(key, value.toString().take(MAX_TEXT))
            }
        }
        target.logEvent(event, bundle)
    }

    /** Firebase cuts off longer text values. */
    private const val MAX_TEXT = 100
}
