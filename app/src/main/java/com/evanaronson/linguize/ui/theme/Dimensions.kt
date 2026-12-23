package com.evanaronson.linguize.ui.theme

import androidx.compose.ui.unit.dp

/*
 * The app's sizes, corner radii, strokes and alphas, named for what they are for. A size, radius
 * or stroke is here once two files use it; before that it's a private named value at the top of
 * its one file. Padding and gaps have no names: they are plain numbers on the spacing scale.
 * docs/components.md has the rules and the scale, scripts/check_architecture.py checks them.
 */

/** How large things are. */
object Sizes {
    /** The least height of anything tapped, and an icon button's side. */
    val touchTarget = 48.dp

    /** A button; a line that may hold one, such as a section's header. */
    val controlHeight = 40.dp

    /** The least height of a row in a card. */
    val rowHeight = 56.dp

    /** An icon by itself, and a language's. */
    val icon = 24.dp

    /** An icon inside a field, a button or a row. */
    val iconInControl = 20.dp

    /** An icon on a line of text. */
    val iconInText = 18.dp

    /** A page's one large chart. */
    val chartHeight = 120.dp

    /** A chart of weeks. */
    val weeklyChartHeight = 96.dp

    /** A sparkline at the end of a row. */
    val sparklineWidth = 56.dp
    val sparklineHeight = 24.dp

    /** What a chart draws for a time with nothing to count. */
    val emptyBar = 2.dp

    /** A chart under its numbers. */
    val numberChartHeight = 80.dp

    /** A bar that shows how far along something is. */
    val barHeight = 8.dp
}

/** How round corners are. Fully round is CircleShape, and a menu's corners are Material's `shapes.medium`. */
object Radii {
    /** A section's card, the popup, the composer. */
    val card = 24.dp

    /** A strip across the screen, a conversation's row. */
    val strip = 16.dp

    /** An inset in a card, a field. */
    val inset = 12.dp

    /** Something small to press in a card: a link, a quiz's option, a conjugation. */
    val cell = 8.dp

    /** A bar of a chart or a scale. */
    val bar = 4.dp
}

/** How thick lines are. */
object Strokes {
    /** An outline, a chart's baseline. */
    val hairline = 1.dp

    /** A line that says something: a focused field's outline, a fix's underline, a chart's line. */
    val strong = 2.dp
}

/**
 * How much of a colour shows. All of them are here, even those one file uses: with the colour
 * they make another one, and every colour is the theme's. The language icons' own is with them
 * (`LanguageIconAlpha`).
 */
object Alphas {
    /** Anything disabled: it keeps its colours and fades. */
    val disabled = 0.38f

    /** The send button while there's nothing to send. */
    val sendDisabled = 0.5f

    /** The scrim behind the popup. */
    val scrim = 0.32f

    /** Behind the change with the keyboard's focus. */
    val focusedChange = 0.3f

    /** Behind the open change. */
    val selectedChangeLight = 0.06f
    val selectedChangeDark = 0.1f

    /** Behind a correctly typed change, at its strongest. */
    val settleGlow = 0.22f

    /** Behind the words that set a text's tone. */
    val toneDriver = 0.22f

    /** A bubble that shows its translation, and its outline. */
    val translatedBubble = 0.08f
    val translatedBubbleBorder = 0.35f

    /** The line about a check in the writer's bubble. */
    val bubbleMeta = 0.72f

    /** The outline of a conjugation never used. */
    val emptyCellOutline = 0.45f

    /** Under a chart's line. */
    val chartArea = 0.12f

    /** The part of a time that is estimated. */
    val estimated = 0.4f

    /** The third language's line, after red and black. */
    val thirdLanguage = 0.4f

    /** Time has no language, so it's in greys: what of it is estimated, and reviewing. */
    val timeEstimated = 0.3f
    val timeReviewing = 0.62f

    /** A day with little time, with more, and with a lot. The most is the whole colour. */
    val dayLittle = 0.3f
    val dayMore = 0.52f
    val dayLot = 0.76f
}
