package com.evanaronson.linguize.design

import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.compose.runtime.Composable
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
import com.evanaronson.linguize.core.language.Languages
import com.evanaronson.linguize.data.language.CatalogLanguageNames
import com.evanaronson.linguize.data.language.LanguageCatalogAsset
import com.evanaronson.linguize.testing.OwnComposition
import java.io.File
import org.junit.rules.ExternalResource
import org.robolectric.Shadows.shadowOf

/**
 * [ScreenShots] for states reached by using the screen: `after` presses, types and holds through
 * the helpers below, and a menu, dialog or sheet it opens is in the picture. Those are windows of
 * their own, so the activity's pixels don't have them: each one's pixels are laid over the
 * screen where its window goes, on the dimmed ground it asks for.
 */
internal object StateShots {
    private class Shown(val pixels: Bitmap, val at: Rect, val dim: Float)

    /** Draws [content] after [after]. [windows] is how many windows are then over it: a menu that didn't open fails. */
    fun draw(
        name: String,
        height: Int = ScreenShots.PHONE,
        frames: Int = 40,
        windows: Int = 0,
        after: (OwnComposition) -> Unit = {},
        content: @Composable () -> Unit,
    ) {
        val drawn = mutableListOf<List<Shown>>()
        ScreenShots.draw(name, height, frames, after = { compose ->
            compose.play(frames)
            after(compose)
            compose.play(frames)
            val over = compose.windows()
            check(over.size == windows) { "$name has ${over.size} windows over it, not $windows" }
            drawn += over.map { capture(it, compose.view) }
        }, content)
        if (windows > 0) for ((over, theme) in drawn.zip(listOf("light", "dark"))) lay(over, File("build/screens/$name-$theme.png"))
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

    private fun capture(window: View, screen: View): Shown {
        val params = window.layoutParams as WindowManager.LayoutParams
        // Robolectric leaves every window at the top left; the system goes by its gravity.
        val at = Rect()
        Gravity.apply(params.gravity, window.width, window.height, Rect(0, 0, screen.width, screen.height), params.x, params.y, at)
        val dims = params.flags and WindowManager.LayoutParams.FLAG_DIM_BEHIND != 0
        return Shown(pixels(window), at, if (dims) params.dimAmount else 0f)
    }

    private fun lay(windows: List<Shown>, file: File) {
        val screen = BitmapFactory.decodeFile(file.path).copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(screen)
        for (window in windows) {
            canvas.drawColor(Color.argb((window.dim * 255).toInt(), 0, 0, 0))
            canvas.drawBitmap(window.pixels, window.at.left.toFloat(), window.at.top.toFloat(), null)
        }
        file.outputStream().use { screen.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}

/** The windows over this content's activity, back to front: its menus, dialogs and sheets. */
internal fun OwnComposition.windows(): List<View> {
    val global = Class.forName("android.view.WindowManagerGlobal")
    val instance = global.getMethod("getInstance").invoke(null)
    val views = global.getDeclaredField("mViews").apply { isAccessible = true }.get(instance) as List<*>
    tailrec fun ours(context: Context?): Boolean =
        context != null && (context === view.context || ours((context as? ContextWrapper)?.baseContext))
    return views.filterIsInstance<View>().filter { it !== view.rootView && ours(it.context) }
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

/** Lets frames go by until [condition], which work off the main thread brings about. */
internal fun OwnComposition.await(what: String, condition: () -> Boolean) {
    val deadline = System.nanoTime() + 10_000_000_000L
    while (!condition()) {
        check(System.nanoTime() < deadline) { "Waited too long for $what" }
        Thread.sleep(2)
        play(1)
    }
}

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

/**
 * Languages named as in the app, from its catalog, which only the app itself puts in place: a
 * picture mustn't depend on whether a test of the whole app ran before it.
 */
internal class AppLanguageNames : ExternalResource() {
    private val before = Languages.names

    override fun before() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        Languages.names = CatalogLanguageNames { LanguageCatalogAsset.get(context) }
    }

    override fun after() { Languages.names = before }
}
