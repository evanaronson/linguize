package com.evanaronson.linguize.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.evanaronson.linguize.ui.theme.Alphas
import com.evanaronson.linguize.ui.theme.Sizes
import com.evanaronson.linguize.ui.theme.Strokes

/**
 * Four button weights, plus a destructive text treatment. A card has at most one
 * [Filled] action at a time: the next step (Apply, Clarify, Open settings).
 * [Tonal] is a section's own action (Accept, Accept all). [Outlined] steps back from Filled
 * when another action takes over.
 * [Text] is everything else. [Destructive] uses that same weight in proof red.
 */
enum class ButtonKind { Filled, Tonal, Outlined, Text, Destructive }

/**
 * A 40dp pill in one of the [ButtonKind] weights. Disabled buttons keep their colours
 * at 38% opacity, so a disabled primary still reads as the primary it will become.
 */
@Composable
fun LinguizeButton(
    text: String,
    onClick: () -> Unit,
    kind: ButtonKind,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    LinguizeButton(onClick, kind, modifier, enabled) { Text(text) }
}

/** The same with more than a text in it. One that opens a menu is a [MenuButton]. */
@Composable
fun LinguizeButton(
    onClick: () -> Unit,
    kind: ButtonKind,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    // Material dims disabled buttons to grey; the design keeps the button and fades it.
    val faded = if (enabled) modifier else modifier.alpha(Alphas.disabled)
    val sized = faded.heightIn(min = Sizes.controlHeight)
    fun ButtonColors.kept() = copy(disabledContainerColor = containerColor, disabledContentColor = contentColor)
    when (kind) {
        ButtonKind.Filled -> Button(
            onClick, sized, enabled,
            colors = ButtonDefaults.buttonColors(colors.primary, colors.onPrimary).kept(),
            contentPadding = contentPadding ?: ButtonDefaults.ContentPadding,
            content = content,
        )
        ButtonKind.Tonal -> Button(
            onClick, sized, enabled,
            colors = ButtonDefaults.buttonColors(colors.secondaryContainer, colors.onSecondaryContainer).kept(),
            contentPadding = contentPadding ?: ButtonDefaults.ContentPadding,
            content = content,
        )
        ButtonKind.Outlined -> OutlinedButton(
            onClick, sized, enabled,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface).kept(),
            border = BorderStroke(Strokes.hairline, colors.outline),
            contentPadding = contentPadding ?: ButtonDefaults.ContentPadding,
            content = content,
        )
        ButtonKind.Text, ButtonKind.Destructive -> TextButton(
            onClick, sized, enabled,
            colors = ButtonDefaults.textButtonColors(
                contentColor = if (kind == ButtonKind.Destructive) colors.error else colors.onSurface,
            ).kept(),
            contentPadding = contentPadding ?: ButtonDefaults.TextButtonContentPadding,
            content = content,
        )
    }
}

/** An icon that is a button, 48dp to touch: for an action the icon says by itself. Otherwise a [LinguizeButton]. */
@Composable
fun LinguizeIconButton(
    @DrawableRes icon: Int,
    /** What screen readers say. */
    label: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    /** Unspecified is the button's own content colour. */
    tint: Color = Color.Unspecified,
    /** Null draws the icon at its own size. */
    iconSize: Dp? = null,
) {
    IconButton(onClick = onClick, modifier = modifier, enabled = enabled) {
        Icon(
            painterResource(icon),
            contentDescription = label,
            // Read inside the button, where it's the button's colour.
            tint = tint.takeOrElse { LocalContentColor.current },
            modifier = if (iconSize == null) Modifier else Modifier.size(iconSize),
        )
    }
}

/** The end of a form in a card or a sheet: [cancel], then the filled [confirm]. A question on its own is a [ConfirmDialog]. */
@Composable
fun FormActions(
    confirm: String,
    onConfirm: () -> Unit,
    cancel: String,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    /** Whether [confirm] can be pressed. */
    enabled: Boolean = true,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
        LinguizeButton(cancel, onCancel, ButtonKind.Text)
        LinguizeButton(confirm, onConfirm, ButtonKind.Filled, enabled = enabled)
    }
}
