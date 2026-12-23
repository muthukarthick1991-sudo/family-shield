package com.familyshield.app.child

import android.content.Context

/**
 * A reference list of app categories worth a parent's attention — dating,
 * anonymous/stranger chat, disappearing-message and random-video-chat apps.
 *
 * This works on APP METADATA ONLY (which apps are installed). It never reads any
 * message, chat or content inside those apps. The list isn't exhaustive — it's a
 * prompt for a conversation, not a verdict about any app.
 */
object RiskyAppCatalog {

    data class Entry(val pkg: String, val label: String, val category: String)

    val entries: List<Entry> = listOf(
        // Dating
        Entry("com.tinder", "Tinder", "Dating"),
        Entry("com.bumble.app", "Bumble", "Dating"),
        Entry("com.okcupid.okcupid", "OkCupid", "Dating"),
        Entry("com.p1.mobile.putong", "Tantan", "Dating"),
        Entry("co.hinge.app", "Hinge", "Dating"),
        Entry("com.grindrapp.android", "Grindr", "Dating"),
        // Anonymous / stranger chat
        Entry("com.omegle.web", "Omegle", "Stranger chat"),
        Entry("com.callapp.contacts", "", "Stranger chat"),
        Entry("com.monkey.app", "Monkey", "Random video chat"),
        Entry("com.holla.datchat", "Holla", "Random video chat"),
        Entry("com.azarlive.android", "Azar", "Random video chat"),
        Entry("com.yubo.ios", "Yubo", "Stranger chat"),
        Entry("com.whisper.app", "Whisper", "Anonymous posting"),
        Entry("com.enflick.android.TextNow", "TextNow", "Anonymous numbers"),
        Entry("com.enflick.android.tn2ndLine", "2ndLine", "Anonymous numbers"),
        // Disappearing / hidden
        Entry("com.snapchat.android", "Snapchat", "Disappearing messages"),
        Entry("com.calculator.vault", "Calculator Vault", "Hidden-content vault"),
        // Open chat communities (stranger contact possible)
        Entry("com.discord", "Discord", "Open chat"),
        Entry("com.kik.android", "Kik", "Open chat"),
        Entry("org.telegram.messenger", "Telegram", "Open chat"),
        Entry("com.reddit.frontpage", "Reddit", "Mature content")
    )

    private val byPkg = entries.associateBy { it.pkg }

    fun lookup(pkg: String): Entry? = byPkg[pkg]

    /** Risky-category apps currently installed (launchable) on this device. */
    fun installed(context: Context): List<Entry> {
        val pm = context.packageManager
        return entries.filter { pm.getLaunchIntentForPackage(it.pkg) != null }
            .map { if (it.label.isBlank()) it.copy(label = it.pkg) else it }
    }
}
