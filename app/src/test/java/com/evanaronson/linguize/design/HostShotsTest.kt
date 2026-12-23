package com.evanaronson.linguize.design

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.os.PowerManager
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.platform.WindowRecomposerPolicy
import androidx.lifecycle.ViewModelProvider
import com.evanaronson.linguize.App
import com.evanaronson.linguize.accessibility.LinguizeAccessibilityService
import com.evanaronson.linguize.accessibility.OverlayWindow
import com.evanaronson.linguize.accessibility.ReplacementRecoveryTest
import com.evanaronson.linguize.core.CheckResult
import com.evanaronson.linguize.core.Edit
import com.evanaronson.linguize.core.EditKind
import com.evanaronson.linguize.core.Revision
import com.evanaronson.linguize.menu.ShareActivity
import com.evanaronson.linguize.testing.finishFrames
import com.evanaronson.linguize.ui.card.CardState
import com.evanaronson.linguize.ui.card.CheckViewModel
import java.io.File
import java.time.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadow.api.Shadow
import org.robolectric.util.ReflectionHelpers

/**
 * The two cards that only their hosts compose: what to do with shared text, and the accepted
 * text that could not be put back. The hosts are real; their windows compose on a frame clock
 * of this test's own, for the reason [com.evanaronson.linguize.testing.OwnComposition] has one.
 */
@OptIn(InternalComposeUiApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = App::class, shadows = [ReplacementRecoveryTest.FocusShadow::class])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HostShotsTest {
    private val clock = BroadcastFrameClock()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate + clock)
    private val recomposer = Recomposer(scope.coroutineContext).also { scope.launch { it.runRecomposeAndApplyChanges() } }
    private var time = 0L

    @After fun tearDown() {
        recomposer.cancel()
        scope.cancel()
        finishFrames()
    }

    /** Draws the window [open] opens, light and dark; what it returns with it closes it. */
    private fun draw(name: String, open: () -> Pair<View, () -> Unit>) {
        for (theme in listOf("light", "dark")) {
            RuntimeEnvironment.setQualifiers("en-rUS-w360dp-h800dp-${if (theme == "dark") "night" else "notnight"}-xxhdpi")
            WindowRecomposerPolicy.withFactory({ recomposer }) {
                val (window, close) = open()
                play(window)
                val pixels = ScreenShots.pixels(window)
                // The window is see-through where the app under it shows.
                val picture = Bitmap.createBitmap(pixels.width, pixels.height, Bitmap.Config.ARGB_8888)
                Canvas(picture).apply { drawColor(if (theme == "dark") Color.BLACK else Color.WHITE); drawBitmap(pixels, 0f, 0f, null) }
                File("build/screens").mkdirs()
                File("build/screens/$name-$theme.png").outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
                close()
            }
        }
    }

    private fun play(window: View) = repeat(40) {
        Snapshot.sendApplyNotifications()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
        time += 16_000_000L
        clock.sendFrame(time)
        roots(window).also { check(it.isNotEmpty()) { "Nothing composed" } }.forEach { it.measureAndLayoutForTest() }
    }

    private fun share(name: String, text: String) = draw(name) {
        val shared = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        val controller = Robolectric.buildActivity(ShareActivity::class.java, shared).setup().visible()
        controller.get().window.decorView to { controller.pause().stop().destroy() }
    }

    @Test fun sharedText() = share("share-choose", "Et va bé si quedem dissabte a les cinc?")

    @Test fun longSharedText() = share("share-choose-long", "Et va bé si quedem dissabte a les cinc a la plaça de la Vila? ".repeat(8))

    /** As ReplacementRecoveryTest opens it: a field that refuses the accepted text as the card closes. */
    @Test fun recovery() = draw("recovery") {
        val revision = Revision(CardSamples.TEXT, listOf(Edit(0, EditKind.Fix, 0, 4, "Ayer", "Anteayer", null))).accept(0)
        val service = Robolectric.buildService(LinguizeAccessibilityService::class.java).create().get()
        shadowOf(service.getSystemService(PowerManager::class.java)).setIsInteractive(true)
        shadowOf(service.getSystemService(KeyguardManager::class.java)).setKeyguardLocked(false)
        val field = AccessibilityNodeInfo.obtain(View(service as Context)).apply {
            packageName = "other.app"
            isEditable = true
            isFocused = true
            isVisibleToUser = true
            isEnabled = true
            text = revision.original
        }
        shadowOf(field).setRefreshReturnValue(true)
        shadowOf(field).setOnPerformActionListener { action, _ -> action != AccessibilityNodeInfo.ACTION_SET_TEXT }
        Shadow.extract<ReplacementRecoveryTest.FocusShadow>(service).field = field
        fun window(): OverlayWindow = ReflectionHelpers.getField(ReflectionHelpers.getField<Any>(service, "card"), "window")
        ReflectionHelpers.callInstanceMethod<Unit>(service, "tapped")
        val review = window()
        val check = ViewModelProvider(review)[CheckViewModel::class.java]
        check.dismiss(applied = false)
        ReflectionHelpers.getField<MutableState<CardState?>>(check, "state\$delegate").value =
            CardState.Done(CheckResult.Reviewed(revision, EditKind.entries))
        ReflectionHelpers.getField<() -> Unit>(review, "onBack").invoke()
        check(window() !== review) { "No recovery card" }
        ReflectionHelpers.getField<View>(window(), "root") to { service.onDestroy() }
    }
}
