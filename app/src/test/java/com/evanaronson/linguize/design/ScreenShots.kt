package com.evanaronson.linguize.design

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.InputDevice
import android.view.MotionEvent
import android.view.PixelCopy
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inspector.WindowInspector
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ApplicationProvider
import com.evanaronson.linguize.core.language.LanguageNames
import com.evanaronson.linguize.core.language.Languages
import com.evanaronson.linguize.data.language.CatalogLanguageNames
import com.evanaronson.linguize.data.language.LanguageCatalogAsset
import com.evanaronson.linguize.testing.OwnComposition
import com.evanaronson.linguize.ui.components.MenuHost
import com.evanaronson.linguize.ui.components.MenuState
import com.evanaronson.linguize.ui.theme.LinguizeTheme
import java.io.File
import java.time.Duration
import java.util.Locale
import java.util.TimeZone
import org.junit.rules.ExternalResource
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
 *
 * The functions below use the screen on the way to a state: they press, type, hold and wait.
 */
internal object ScreenShots {
    /** What a phone shows. */
    const val PHONE = 800

    private val folder = File("build/screens")

    /**
     * Draws [content] on the app's ground, [height] dp tall: [PHONE], or more to take in a
     * scrolling screen whole. [frames] is how many 16 ms frames it settles for, and so how far a
     * loading bar has got. [after] runs once it has settled, to open or press something; it
     * settles again afterwards. [windows] is how many menus, dialogs and sheets are then open
     * over it: one that didn't open fails.
     */
    fun draw(
        name: String,
        height: Int = PHONE,
        frames: Int = 40,
        windows: Int = 0,
        after: (OwnComposition) -> Unit = {},
        content: @Composable () -> Unit,
    ) {
        require(name.matches(Regex("[a-z0-9-]+"))) { name }
        val locale = Locale.getDefault()
        val zone = TimeZone.getDefault()
        Locale.setDefault(Locale.US)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        try {
            for (dark in listOf(false, true)) draw(name, height, dark, frames, windows, after, content)
        } finally {
            Locale.setDefault(locale)
            TimeZone.setDefault(zone)
        }
    }

    private fun draw(
        name: String, height: Int, dark: Boolean, frames: Int, windows: Int, after: (OwnComposition) -> Unit,
        content: @Composable () -> Unit,
    ) {
        RuntimeEnvironment.setQualifiers("en-rUS-w360dp-h${height}dp-${if (dark) "night" else "notnight"}-xxhdpi")
        val controller = Robolectric.buildActivity(ComponentActivity::class.java).setup().visible()
        val activity = controller.get()
        val compose = OwnComposition(activity, width = 360 * 3, height = height * 3, exactHeight = true)
        try {
            compose.show(frames = 0) {
                LinguizeTheme(dark) {
                    MenuHost(remember { MenuState() }) {
                        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
                            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
                        }
                    }
                }
            }
            compose.play(frames)
            after(compose)
            compose.play(frames)
            val over = compose.windows()
            check(over.size == windows) { "$name has ${over.size} windows over it, not $windows" }
            save(activity.window.decorView, over, File(folder, "$name-${if (dark) "dark" else "light"}.png"))
        } finally {
            compose.dispose()
            controller.pause().stop().destroy()
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        }
    }

    /** Saves [screen] with the windows [over] it where they go, each on the dimmed ground it asks for. */
    private fun save(screen: View, over: List<View>, file: File) {
        val picture = pixels(screen)
        val canvas = Canvas(picture)
        for (window in over) {
            val params = window.layoutParams as WindowManager.LayoutParams
            if (params.flags and WindowManager.LayoutParams.FLAG_DIM_BEHIND != 0) canvas.drawColor(Color.argb((params.dimAmount * 255).toInt(), 0, 0, 0))
            // Robolectric leaves every window at the top left; the system goes by its gravity.
            val at = Rect()
            Gravity.apply(params.gravity, window.width, window.height, Rect(0, 0, screen.width, screen.height), params.x, params.y, at)
            canvas.drawBitmap(pixels(window), at.left.toFloat(), at.top.toFloat(), null)
        }
        file.parentFile!!.mkdirs()
        file.outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** What [window], the root view of a window, shows. */
    fun pixels(window: View): Bitmap {
        val bitmap = Bitmap.createBitmap(window.width, window.height, Bitmap.Config.ARGB_8888)
        var result = -1
        val request = PixelCopy.Request.Builder.ofWindow(window).setSourceRect(Rect(0, 0, window.width, window.height))
            .setDestinationBitmap(bitmap).build()
        PixelCopy.request(request, { it.run() }) { result = it.status }
        shadowOf(Looper.getMainLooper()).idle()
        check(result == PixelCopy.SUCCESS) { "PixelCopy failed: $result" }
        return bitmap
    }
}

/**
 * One value for each time [ScreenShots.draw] composes its content (light, then dark), made before
 * drawing starts, so that a press in one never shows in the other and what [make] waits for
 * doesn't take frames.
 */
internal class PerTheme<T>(make: () -> T) {
    private val all = List(2) { make() }
    private var shown = -1

    /** The value being drawn. */
    val now: T get() = all[shown]

    @Composable fun take(): T = remember { all[++shown] }
}

/** The windows over this content's activity, back to front: its menus, dialogs and sheets. */
internal fun OwnComposition.windows(): List<View> {
    tailrec fun ours(context: Context?): Boolean =
        context != null && (context === view.context || ours((context as? ContextWrapper)?.baseContext))
    return WindowInspector.getGlobalWindowViews().filter { it !== view.rootView && ours(it.context) }
}

/** The Compose content in [view]. */
internal fun roots(view: View): List<RootForTest> = if (view is RootForTest) listOf(view)
    else (view as? ViewGroup)?.let { group -> (0 until group.childCount).flatMap { roots(group.getChildAt(it)) } }.orEmpty()

private fun OwnComposition.roots(): List<RootForTest> = (listOf<View>(view) + windows()).flatMap(::roots)

/**
 * Lets [frames] frames go by as on a phone, where each is drawn: what hears where it was placed
 * as it is drawn (a menu's anchor, say) hears it.
 */
internal fun OwnComposition.play(frames: Int = 40) = repeat(frames) {
    settle(1)
    roots().forEach { it.measureAndLayoutForTest() }
}

/**
 * Waits for work on another thread to bring [condition] about. No frames go by, so an animation
 * is at the same point however long it takes.
 */
internal fun until(what: String, condition: () -> Boolean) {
    val deadline = System.nanoTime() + 60_000_000_000L
    while (true) {
        Snapshot.sendApplyNotifications()
        shadowOf(Looper.getMainLooper()).idle()
        if (condition()) return
        check(System.nanoTime() < deadline) { "Waited too long for $what" }
        Thread.sleep(2)
    }
}

/** [until], but with frames going by: for what the screen brings about, where nothing is moving. */
internal fun OwnComposition.await(what: String, condition: () -> Boolean) = until(what) { condition().also { if (!it) play(1) } }

/** Lets frames go by until something says [text], or starts with it. */
internal fun OwnComposition.await(text: String) = await(text) { allNodes().any { node -> node.words().any { it.startsWith(text) } } }

/** The semantics nodes of the screen and of every window over it. */
internal fun OwnComposition.allNodes(): List<SemanticsNode> {
    fun flatten(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::flatten)
    return roots().flatMap { flatten(it.semanticsOwner.rootSemanticsNode) }
}

private fun SemanticsNode.words(): List<String> =
    config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } +
        config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + children.flatMap { it.words() }

private fun OwnComposition.press(what: String, frames: Int, index: Int = 0, matches: (SemanticsNode) -> Boolean) {
    val all = allNodes().filter { it.config.getOrNull(SemanticsActions.OnClick) != null }
    val node = all.filter(matches).also { check(it.size > index) { "No $what among ${all.map { node -> node.words() }}" } }
        // The innermost first: a button in a row, not the row.
        .sortedBy { it.words().size }[index]
    checkNotNull(node.config[SemanticsActions.OnClick].action).invoke()
    play(frames)
}

/** Presses what says [text], itself or inside it: the innermost such thing, or the [index]th. */
internal fun OwnComposition.press(text: String, index: Int = 0, frames: Int = 40) = press(text, frames, index) { text in it.words() }

/** Presses what says the string [id]. */
internal fun OwnComposition.press(id: Int, vararg args: Any, index: Int = 0) = press(string(id, *args), index)

/** Presses what says something that starts with [text]. */
internal fun OwnComposition.pressStarting(text: String) = press("$text…", 40) { node -> node.words().any { it.startsWith(text) } }

/** Presses what says something that ends in [text]. */
internal fun OwnComposition.pressEnding(text: String) = press("…$text", 40) { node -> node.words().any { it.endsWith(text) } }

/** Presses what screen readers hear the press of as [label]. */
internal fun OwnComposition.pressLabelled(label: String, index: Int = 0) =
    press(label, 40, index) { it.config[SemanticsActions.OnClick].label == label }

/** Presses the link in a text over the words [says] (a change written in it, its old words and new). */
internal fun OwnComposition.pressLink(says: String) {
    val texts = allNodes().flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }
    val link = texts.flatMap { text -> text.getLinkAnnotations(0, text.length).filter { text.text.substring(it.start, it.end) == says } }
        .firstNotNullOfOrNull { it.item as? LinkAnnotation.Clickable }
    checkNotNull(link) { "No link $says in ${texts.map { it.text }}" }.let { checkNotNull(it.linkInteractionListener).onClick(it) }
    play()
}

/** Presses the last thing there is to press. */
internal fun OwnComposition.pressLast() {
    checkNotNull(allNodes().last { it.config.getOrNull(SemanticsActions.OnClick) != null }.config[SemanticsActions.OnClick].action).invoke()
    play()
}

/** Runs the screen reader action [label]. */
internal fun OwnComposition.act(label: String) {
    val actions = allNodes().flatMap { it.config.getOrNull(SemanticsActions.CustomActions).orEmpty() }
    checkNotNull(actions.firstOrNull { it.label == label }) { "No $label among ${actions.map { it.label }}" }.action()
    play()
}

private fun OwnComposition.field(index: Int): SemanticsNode =
    allNodes().filter { it.config.getOrNull(SemanticsActions.SetText) != null }.also { check(it.size > index) { "${it.size} fields" } }[index]

/** Puts [text] in the [index]th text field, in place of what it had. */
internal fun OwnComposition.type(text: String, index: Int = 0, frames: Int = 40) {
    checkNotNull(field(index).config[SemanticsActions.SetText].action).invoke(AnnotatedString(text))
    play(frames)
}

/** Puts the cursor in the [index]th text field. */
internal fun OwnComposition.focus(index: Int = 0) {
    checkNotNull(field(index).config[SemanticsActions.RequestFocus].action).invoke()
    play()
}

/** The keyboard comes up, 280 dp tall, as the system tells the window. */
internal fun OwnComposition.keyboard() {
    val insets = WindowInsetsCompat.Builder().setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, 280 * 3))
        .setVisible(WindowInsetsCompat.Type.ime(), true).build()
    fun send(view: View) {
        ViewCompat.dispatchApplyWindowInsets(view, insets)
        if (view is ViewGroup) for (index in 0 until view.childCount) send(view.getChildAt(index))
    }
    send(view)
    play(80)
}

/** A finger held on what says [text], [x] and [y] pixels in from its top left corner. */
internal fun OwnComposition.hold(text: String, x: Float = 12f, y: Float = 12f) {
    val at = allNodes().filter { text in it.words() }.minBy { it.words().size }.boundsInRoot.topLeft
    val from = SystemClock.uptimeMillis()
    fun touch(action: Int) = MotionEvent.obtain(from, SystemClock.uptimeMillis(), action, at.x + x, at.y + y, 0)
        .apply { source = InputDevice.SOURCE_TOUCHSCREEN }.let { view.dispatchTouchEvent(it); it.recycle() }
    touch(MotionEvent.ACTION_DOWN)
    play(60)
    touch(MotionEvent.ACTION_UP)
    play()
}

/** A string of the app, as this content's activity has it. */
internal fun OwnComposition.string(id: Int, vararg args: Any): String = view.context.getString(id, *args)

/** Names languages from the bundled catalog, as the app does, whatever an earlier test left. */
internal class CatalogNames : ExternalResource() {
    private lateinit var previous: LanguageNames

    override fun before() {
        previous = Languages.names
        Languages.names = CatalogLanguageNames { LanguageCatalogAsset.get(ApplicationProvider.getApplicationContext()) }
    }

    override fun after() {
        Languages.names = previous
    }
}
