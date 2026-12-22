package com.evanaronson.linguize.design

import android.app.Activity
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inspector.WindowInspector
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsOwner
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.AnnotatedString
import com.evanaronson.linguize.testing.OwnComposition
import org.robolectric.Shadows.shadowOf

/** Reaching a state to draw: pressing and typing, waiting for storage, and drawing dialogs and menus. */
internal object ShotTools {
    /**
     * One value for each time [ScreenShots.draw] composes its content (light, then dark), made
     * before drawing starts, so that a press in one never shows in the other and what [make]
     * waits for doesn't take frames.
     */
    class PerTheme<T>(make: () -> T) {
        private val all = List(2) { make() }
        private var shown = -1

        /** The value being drawn. */
        val now: T get() = all[shown]

        @Composable fun take(): T = remember { all[++shown] }
    }

    /**
     * Waits for work on another thread. Sends no frames, so an animation is at the same point
     * however long it takes.
     */
    fun until(what: String, condition: () -> Boolean) {
        val deadline = System.nanoTime() + 60_000_000_000L
        while (true) {
            Snapshot.sendApplyNotifications()
            shadowOf(Looper.getMainLooper()).idle()
            if (condition()) return
            check(System.nanoTime() < deadline) { "Timed out waiting for $what" }
            Thread.sleep(2)
        }
    }

    /** Waits, frame by frame, for [text] to show. Only for a screen where nothing is moving. */
    fun OwnComposition.untilShown(text: String) = until(text) {
        settle(1)
        everyNode().any { it.says(text) }
    }

    /** Presses the [index]th control that reads [label], in the front window that has one, and settles. */
    fun OwnComposition.press(label: String, index: Int = 0) {
        measureAndLayout(decor)
        val node = windows().asReversed().firstNotNullOfOrNull { window ->
            val controls = nodesIn(window).filter { it.config.getOrNull(SemanticsActions.OnClick) != null }
            controls.filter { label in it.words() }.ifEmpty { controls.filter { it.says(label) } }.getOrNull(index)
        }
        checkNotNull(node) { "Nothing to press reads \"$label\": ${everyNode().flatMap { it.words() }}" }
        check(node.config[SemanticsActions.OnClick].action!!.invoke())
        place()
    }

    /** Runs the screen-reader action whose label starts with [label], and settles. */
    fun OwnComposition.act(label: String) {
        val action = everyNode().flatMap { it.config.getOrNull(SemanticsActions.CustomActions).orEmpty() }
            .firstOrNull { it.label.startsWith(label) }
        check(checkNotNull(action) { "No action \"$label\"" }.action())
        place()
    }

    /** Types [text] into the [field]th text field, and settles. */
    fun OwnComposition.type(text: String, field: Int = 0) {
        val node = nodes().filter { it.config.getOrNull(SemanticsActions.SetText) != null }[field]
        check(node.config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text)))
        settle(40)
    }

    /**
     * Settles, with everything in its place. Compose reports positions as it draws, which a
     * test doesn't do between frames, and a menu opens at its control's position.
     */
    fun OwnComposition.place() {
        repeat(3) {
            settle(1)
            windows().forEach(::measureAndLayout)
        }
        settle(40)
    }

    private fun measureAndLayout(view: View) {
        view.javaClass.methods.firstOrNull { it.name == "measureAndLayout" && it.parameterTypes.contentEquals(arrayOf(Boolean::class.javaPrimitiveType)) }
            ?.invoke(view, true)
        if (view is ViewGroup) for (index in 0 until view.childCount) measureAndLayout(view.getChildAt(index))
    }

    /**
     * Has the open dialog or menu drawn when [ScreenShots] takes its picture. Each is a window
     * of its own, which a picture of the activity's window leaves out; this draws it over the
     * activity, at its place on the screen, dimming what's behind a dialog.
     */
    fun OwnComposition.showWindows() {
        val open = windows().drop(1)
        check(open.isNotEmpty()) { "No dialog or menu is open" }
        open.forEach { decor.overlay.add(Front(it).apply { setBounds(0, 0, decor.width, decor.height) }) }
    }

    /** [window]'s content, drawn within the whole screen. */
    private class Front(private val window: View) : Drawable() {
        override fun draw(canvas: Canvas) {
            val params = window.layoutParams as WindowManager.LayoutParams
            if (params.flags and WindowManager.LayoutParams.FLAG_DIM_BEHIND != 0) {
                canvas.drawColor(Color.argb(params.dimAmount, 0f, 0f, 0f))
            }
            val place = Rect()
            Gravity.apply(params.gravity, window.width, window.height, bounds, params.x, params.y, place)
            val saved = canvas.save()
            canvas.translate(place.left.toFloat(), place.top.toFloat())
            window.draw(canvas)
            canvas.restoreToCount(saved)
        }

        override fun setAlpha(alpha: Int) = Unit
        override fun setColorFilter(colorFilter: ColorFilter?) = Unit
        @Deprecated("Part of Drawable") override fun getOpacity() = PixelFormat.TRANSLUCENT
    }

    private val OwnComposition.decor: View get() = (view.context as Activity).window.decorView

    /** The activity's window, then the dialogs and menus opened over it. */
    private fun OwnComposition.windows(): List<View> = listOf(decor) +
        WindowInspector.getGlobalWindowViews().filter { it !== decor && it.isAttachedToWindow && it.isShown && it.width > 0 }

    private fun OwnComposition.everyNode(): List<SemanticsNode> = windows().flatMap(::nodesIn)

    private fun nodesIn(root: View): List<SemanticsNode> {
        fun owner(view: View): SemanticsOwner? {
            val method = view.javaClass.methods.firstOrNull { it.name == "getSemanticsOwner" && it.parameterCount == 0 }
            if (method != null) return method.invoke(view) as SemanticsOwner
            if (view is ViewGroup) for (index in 0 until view.childCount) owner(view.getChildAt(index))?.let { return it }
            return null
        }
        fun flatten(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::flatten)
        return owner(root)?.let { flatten(it.rootSemanticsNode) }.orEmpty()
    }

    private fun SemanticsNode.words(): List<String> =
        config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } +
            config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()

    private fun SemanticsNode.says(label: String) = words().any { it == label || it.startsWith(label) }
}
