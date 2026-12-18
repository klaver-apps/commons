package com.klaver.commons.extensions

import android.content.Context
import android.text.format.DateFormat
import android.text.format.DateUtils
import android.text.format.Time
import com.klaver.commons.helpers.DATE_SKELETON
import com.klaver.commons.helpers.DATE_SKELETON_NO_YEAR
import com.klaver.commons.helpers.FileSizeFormatter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun Long.formatSize(): String = FileSizeFormatter.format(this)

/**
 * La date et l'heure au format du téléphone. [dateFormat] et [timeFormat] restent possibles pour un motif imposé ;
 * sans eux, le motif vient de la locale de l'app et du réglage 12 h / 24 h du téléphone.
 */
fun Long.formatDate(context: Context, dateFormat: String? = null, timeFormat: String? = null): String {
    val pattern = if (dateFormat == null && timeFormat == null) {
        context.getBestDateTimePattern(DATE_SKELETON + context.getTimeSkeleton())
    } else {
        "${dateFormat ?: context.getSystemDateFormat()}, ${timeFormat ?: context.getTimeFormat()}"
    }
    return format(context, pattern)
}

fun Long.formatTime(context: Context): String = format(context, context.getTimeFormat())

/**
 * L'heure seule pour aujourd'hui (si [hideTodaysDate]), sinon la date (avec l'année si ce n'est pas l'année en cours
 * ou si [showCurrentYear]) et l'heure (sauf si [hideTimeOnOtherDays]). Toujours au format du téléphone.
 */
fun Long.formatDateOrTime(
    context: Context,
    hideTimeOnOtherDays: Boolean,
    showCurrentYear: Boolean,
    hideTodaysDate: Boolean = true,
): String {
    return if (hideTodaysDate && DateUtils.isToday(this)) {
        formatTime(context)
    } else {
        var skeleton = if (!showCurrentYear && isThisYear()) DATE_SKELETON_NO_YEAR else DATE_SKELETON
        if (!hideTimeOnOtherDays) {
            skeleton += context.getTimeSkeleton()
        }
        format(context, context.getBestDateTimePattern(skeleton))
    }
}

private fun Long.format(context: Context, pattern: String): String =
    SimpleDateFormat(pattern, context.formattingLocale).format(Date(this))

fun Long.isThisYear(): Boolean {
    val time = Time()
    time.set(this)

    val thenYear = time.year
    time.set(System.currentTimeMillis())

    return (thenYear == time.year)
}

fun Long.toDayCode(format: String = "ddMMyy"): String {
    val cal = Calendar.getInstance(Locale.ENGLISH)
    cal.timeInMillis = this
    return DateFormat.format(format, cal).toString()
}
