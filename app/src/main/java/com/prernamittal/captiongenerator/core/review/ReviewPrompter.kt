package com.prernamittal.captiongenerator.core.review

import com.prernamittal.captiongenerator.core.analytics.Analytics
import android.app.Activity
import android.content.Context
import com.google.android.play.core.review.ReviewManagerFactory

/**
 * Asks for a Play Store rating with Google Play's own in-app review dialog.
 *
 * The app only counts how often it was opened and asks Google Play to show the dialog on the
 * opens listed in [ASK_ON_OPENS]. Google Play draws the dialog and decides whether it appears:
 * it stays hidden for someone who already rated the app, and it has its own limit on how often
 * one person is asked. Google Play does not tell the app whether a rating was given, so the
 * second ask is always requested and Google Play skips it when it is not needed.
 */
object ReviewPrompter {

    /** The opens of the app (first open = 1) on which the rating dialog is requested. */
    val ASK_ON_OPENS = setOf(3, 10)

    private const val PREFS = "review_prompt"
    private const val KEY_OPEN_COUNT = "open_count"

    /** True when the app should request the rating dialog on its [openCount]-th open. */
    fun shouldAsk(openCount: Int): Boolean = openCount in ASK_ON_OPENS

    /** Counts one more open of the app and returns the new total. Call once per fresh start. */
    fun recordOpen(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val count = prefs.getInt(KEY_OPEN_COUNT, 0) + 1
        prefs.edit().putInt(KEY_OPEN_COUNT, count).apply()
        return count
    }

    /**
     * Requests Google Play's rating dialog over [activity]. Nothing happens when Google Play
     * declines (no Play Store, app not installed from it, already rated, asked too recently).
     */
    fun ask(activity: Activity) {
        Analytics.log("review_requested")
        val manager = ReviewManagerFactory.create(activity)
        manager.requestReviewFlow().addOnCompleteListener { request ->
            if (request.isSuccessful && !activity.isFinishing && !activity.isDestroyed) {
                manager.launchReviewFlow(activity, request.result)
            }
        }
    }
}
