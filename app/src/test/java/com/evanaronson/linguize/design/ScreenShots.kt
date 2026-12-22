package com.evanaronson.linguize.design

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.components.MenuHost
import com.evanaronson.linguize.ui.components.MenuState
import com.evanaronson.linguize.ui.theme.LinguizeTheme
import java.io.File
import java.time.Duration
import java.util.Locale
import java.util.TimeZone
import org.robolectric.Robolectric
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/**
 * Draws a screen state as the app shows it at 360 dp wide, light and dark, into
 * `app/build/screens/<name>-<light|dark>.png`. scripts/compare_screens.py compares two such
 * folders, which is how a change meant to be invisible is shown to be invisible.
 *
 * Content comes from fixed sample data and composes on [OwnComposition]. The pixels are the
 * window's own ([PixelCopy]), so shadows are drawn. States are deterministic: pass fixed times,
 * never the current time; the locale and time zone are fixed here.
 */
internal object ScreenShots {
    /** What a phone shows. */
    const val PHONE = 800

    private val folder = File("build/screens")

    /**
     * Draws [content] on the app's ground, [height] dp tall: [PHONE], or more to take in a
     * scrolling screen whole. [frames] is how many 16 ms frames it settles for. [after] runs
     * once it has settled, to open or press something; it settles again afterwards.
     */
    fun draw(
        name: String,
        height: Int = PHONE,
        frames: Int = 40,
        after: (OwnComposition) -> Unit = {},
        content: @Composable () -> Unit,
    ) {
        require(name.matches(Regex("[a-z0-9-]+"))) { name }
        val locale = Locale.getDefault()
        val zone = TimeZone.getDefault()
        Locale.setDefault(Locale.US)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        try {
            for (dark in listOf(false, true)) draw(name, height, dark, frames, after, content)
        } finally {
            Locale.setDefault(locale)
            TimeZone.setDefault(zone)
        }
    }

    private fun draw(
        name: String, height: Int, dark: Boolean, frames: Int, after: (OwnComposition) -> Unit, content: @Composable () -> Unit,
    ) {
        RuntimeEnvironment.setQualifiers("en-rUS-w360dp-h${height}dp-${if (dark) "night" else "notnight"}-xxhdpi")
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup().visible()
        val activity = controller.get()
        val compose = OwnComposition(activity, width = 360 * 3, height = height * 3, exactHeight = true)
        try {
            compose.show(frames) {
                LinguizeTheme(dark) {
                    MenuHost(remember { MenuState() }) {
                        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
                            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
                        }
                    }
                }
            }
            after(compose)
            compose.settle(frames)
            save(activity, File(folder, "$name-${if (dark) "dark" else "light"}.png"))
        } finally {
            compose.dispose()
            controller.pause().stop().destroy()
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        }
    }

    private fun save(activity: ComponentActivity, file: File) {
        val decor = activity.window.decorView
        val bitmap = Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)
        var result = -1
        PixelCopy.request(activity.window, bitmap, { result = it }, Handler(Looper.getMainLooper()))
        shadowOf(Looper.getMainLooper()).idle()
        check(result == PixelCopy.SUCCESS) { "PixelCopy failed: $result" }
        file.parentFile!!.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
