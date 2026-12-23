package com.evanaronson.linguize.ui.components

import android.content.res.Resources
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import com.evanaronson.linguize.ui.components.uiLocale
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.util.Locale

/** Match the current app configuration, including Android's per-app language setting. */
internal val Resources.uiLocale: Locale
    get() = configuration.locales[0] ?: Locale.getDefault()

/** A locale-appropriate short date, with the year only when it differs from this year. */
internal fun shortDate(
    at: Long,
    now: Long = System.currentTimeMillis(),
    zone: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
): String {
    val moment = Instant.ofEpochMilli(at).atZone(zone)
    val thisYear = moment.year == Instant.ofEpochMilli(now).atZone(zone).year
    val pattern = DateFormat.getBestDateTimePattern(locale, if (thisYear) "MMMd" else "yMMMd")
    return DateTimeFormatter.ofPattern(pattern, locale).withDecimalStyle(DecimalStyle.of(locale)).format(moment)
}

/** [day] as every other date of the app: "Nov 3". */
@Composable
fun dayLabel(day: LocalDate): String =
    shortDate(day.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(), locale = LocalResources.current.uiLocale)
