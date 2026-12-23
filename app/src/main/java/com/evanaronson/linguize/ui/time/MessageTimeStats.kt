package com.evanaronson.linguize.ui.time

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.evanaronson.linguize.App
import com.evanaronson.linguize.R
import com.evanaronson.linguize.core.time.MessageTime
import com.evanaronson.linguize.data.time.TimeStore
import com.evanaronson.linguize.history.HistoryStore
import com.evanaronson.linguize.history.SessionDetailResult
import com.evanaronson.linguize.history.SessionText
import com.evanaronson.linguize.ui.components.Stat
import com.evanaronson.linguize.ui.components.Stats
import com.evanaronson.linguize.ui.time.MessageTimes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Finds one History session's time; null when there's none to show. */
fun interface MessageTimes {
    suspend fun of(sessionId: String): MessageTime?

    companion object {
        /**
         * The app's: the session's record, or for a History session with none (an older check)
         * its writing estimated and review not timed, as Time spent counts it. Null when the
         * session isn't in History (deleted) or couldn't be read.
         */
        fun of(store: TimeStore, history: HistoryStore) = MessageTimes { sessionId ->
            val records = store.all()
            MessageTime.of(sessionId, records) ?: run {
                val session = (history.detail(sessionId) as? SessionDetailResult.Found)?.detail?.session ?: return@run null
                val text = SessionText(session.id, session.origin, session.targetLanguage, session.text, session.closedAt ?: session.startedAt)
                withContext(Dispatchers.Default) { MessageTime.of(text.untimed(), records) }
            }
        }
    }
}

/**
 * Lab, Time spent: where one message's time comes from. Null uses the app's time store; tests
 * provide their own. Outside the app (no [App]) nothing shows.
 */
val LocalMessageTimes = staticCompositionLocalOf<MessageTimes?> { null }

/**
 * The time of History session [sessionId], read once it's asked for; null while reading, when
 * the session is gone from History, or when there's no session (History off).
 */
@Composable
fun rememberMessageTime(sessionId: String?): MessageTime? {
    val times = LocalMessageTimes.current
        ?: (LocalContext.current.applicationContext as? App)?.let { app -> remember(app) { MessageTimes.of(app.timeStore, app.history) } }
    val time by produceState<MessageTime?>(null, sessionId, times) {
        value = if (sessionId == null || times == null) null else times.of(sessionId)
    }
    return time
}

/**
 * What one message took, for [Stats][com.evanaronson.linguize.ui.components.Stats]: its writing, which says so when
 * it's an estimate, and its review, unless it's an older check, whose review wasn't timed. Null when there's
 * nothing to show.
 */
@Composable
fun messageTimeStats(sessionId: String?): List<Stat>? {
    val time = rememberMessageTime(sessionId) ?: return null
    return listOfNotNull(
        Stat(duration(time.writingMs, precise = true),
            stringResource(if (time.writingEstimated) R.string.progress_writing_estimated else R.string.progress_writing)),
        time.reviewMs?.let { Stat(duration(it, precise = true), stringResource(R.string.progress_reviewing)) },
    )
}
