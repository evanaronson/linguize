package com.evanaronson.linguize.design

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.test.core.app.ApplicationProvider
import com.evanaronson.linguize.core.chat.ReplyRead
import com.evanaronson.linguize.core.time.TimeRecord
import com.evanaronson.linguize.data.time.TimeStore
import com.evanaronson.linguize.history.Origin
import com.evanaronson.linguize.history.SessionText
import com.evanaronson.linguize.ui.reliance.TranslationRelianceViewModel
import com.evanaronson.linguize.ui.time.TimeSpentViewModel
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.rules.ExternalResource

/** Holds the Time spent and Translations view models where their screens look for them, on sample data as of [NOW]. */
internal class TimeModels : ExternalResource() {
    private class Owner : ViewModelStoreOwner {
        override val viewModelStore = ViewModelStore()
    }

    private val owners = mutableListOf<Owner>()
    private val stores = mutableListOf<TimeStore>()

    override fun after() {
        owners.forEach { it.viewModelStore.clear() }
        stores.forEach { it.close() }
    }

    /** Time measured in [records], with the messages in [history] (null: unreadable), and [reads] replies. */
    fun owner(
        records: List<TimeRecord> = emptyList(),
        history: suspend () -> List<SessionText>? = { null },
        reads: suspend () -> List<ReplyRead> = { emptyList() },
    ): ViewModelStoreOwner {
        val owner = Owner().also { owners += it }
        val store = TimeStore(ApplicationProvider.getApplicationContext<Context>(), CoroutineScope(Dispatchers.Unconfined), name = null,
            dispatcher = Dispatchers.Unconfined).also { stores += it }
        runBlocking { records.forEach { check(store.save(it)) } }
        val provider = ViewModelProvider(owner, viewModelFactory {
            initializer { TimeSpentViewModel(store, history, { NOW }, Dispatchers.Unconfined) }
            initializer { TranslationRelianceViewModel(reads) { NOW } }
        })
        provider[TimeSpentViewModel::class.java]
        provider[TranslationRelianceViewModel::class.java]
        return owner
    }

    companion object {
        /** A Thursday. */
        val NOW: Long = Instant.parse("2025-11-20T12:00:00Z").toEpochMilli()
        const val WEEK = 7 * Writing.DAY

        /** A message sent in the app's chat, its writing measured. */
        private fun chat(id: String, language: String, weeksAgo: Int, msPerWord: Long, words: Int = 12) =
            TimeRecord(id, "chat", language, msPerWord * words, 14_000, words, 3, 2, NOW - weeksAgo * WEEK)

        /** A message written in another app, whose writing is estimated. */
        fun elsewhere(id: String, language: String, weeksAgo: Int) =
            TimeRecord(id, "menu", language, null, 21_000, 15, 2, 1, NOW - weeksAgo * WEEK)

        /** Eight weeks of Spanish, some Catalan (too little for its own speed), and a French message. */
        val records: List<TimeRecord> = (0..7).flatMap { week ->
            List(5 + week % 3) { chat("es-$week-$it", "es", week, 3_000L + week * 150) } + elsewhere("es-menu-$week", "es", week)
        } + List(2) { chat("ca-$it", "ca", it * 2, 4_200) } + elsewhere("ca-menu", "ca", 1) + elsewhere("fr-menu", "fr", 3)

        /** What History holds: every measured message, and three checks from before Time spent. */
        val older: List<SessionText> = records.map { SessionText(it.sessionId, Origin.Menu, it.language, "Hola", it.at) } +
            List(3) { SessionText("old-$it", Origin.Menu, "es", "Hola, ¿cómo estás hoy? Yo muy bien.", NOW - (it + 5) * WEEK) }

        /** Replies by week, newest first: how many of [each] needed their translation. */
        fun replies(vararg needed: Int, each: Int = 10, language: String = "es"): List<ReplyRead> = needed.flatMapIndexed { week, count ->
            List(each) { n ->
                val at = NOW - week * WEEK - n * Writing.MINUTE
                ReplyRead("$language-$week-$n", language, at, neededAt = (at + 5_000).takeIf { n < count })
            }
        }
    }
}
