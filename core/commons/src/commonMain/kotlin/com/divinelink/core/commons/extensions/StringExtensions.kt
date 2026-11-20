@file:Suppress("NestedBlockDepth")

package com.divinelink.core.commons.extensions

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.FormatStringsInDatetimeFormats
import kotlinx.datetime.format.byUnicodePattern
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(FormatStringsInDatetimeFormats::class)
fun String.formatTo(
  inputFormat: String,
  outputFormat: String,
): String? = try {
  val inputFormatter = LocalDateTime.Format {
    byUnicodePattern(inputFormat)
  }
  val dateTime = inputFormatter.parse(this)

  val outputFormatter = LocalDateTime.Format {
    byUnicodePattern(outputFormat)
  }
  dateTime.format(outputFormatter)
} catch (_: Exception) {
  null
}

fun String.toLocalDate(): LocalDate? = try {
  LocalDate.parse(this)
} catch (_: Exception) {
  null
}

fun String.toLocalDateTime(timeZone: TimeZone = TimeZone.UTC): LocalDateTime? = try {
  Instant.parse(this).toLocalDateTime(timeZone)
} catch (_: Exception) {
  null
}

fun calculateAge(
  fromDate: String,
  toDate: String? = null,
  clock: Clock = Clock.System,
): Int {
  // Parse the birthday string into a LocalDate object
  val birthDate = LocalDate.parse(fromDate)
  // Get the current date or the date of death in the specified timezone
  val currentDate = if (toDate == null) {
    clock.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
  } else {
    LocalDate.parse(toDate)
  }

  // Calculate the age by finding the difference in years
  var age = currentDate.year - birthDate.year

  // Check if the birthday has not occurred yet this year, subtract one year if so
  if (currentDate < birthDate.plus(DatePeriod(years = age))) {
    age--
  }

  return age
}

fun String.calculateFourteenDayRange(clock: Clock = Clock.System): List<Pair<String, String>> {
  val startInstant = Instant.fromEpochSeconds(this.toLong())

  val startDate = startInstant.toLocalDateTime(TimeZone.currentSystemDefault()).date
  val currentDate = clock.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

  val periods = mutableListOf<Pair<String, String>>()

  var periodStartDate = startDate

  while (periodStartDate <= currentDate) {
    // Calculate the end date for the current period (14 days after the start date)
    val periodEndDate = (periodStartDate + DatePeriod(days = 14)).coerceAtMost(currentDate)

    periods.add(
      Pair(
        periodStartDate.toString(),
        periodEndDate.toString(),
      ),
    )

    periodStartDate = periodEndDate + DatePeriod(days = 1)
  }

  return periods
}

fun String.epochSecondsToLocalDateTime(): LocalDateTime =
  Instant.fromEpochSeconds(this.toLong()).toLocalDateTime(TimeZone.currentSystemDefault())

fun Long.epochSecondsToLocalDate(timeZone: TimeZone): LocalDate = Instant
  .fromEpochSeconds(this)
  .toLocalDateTime(timeZone).date

fun Long.epochSecondsToLocalDateTime(timeZone: TimeZone): LocalDateTime = Instant
  .fromEpochSeconds(this)
  .toLocalDateTime(timeZone)

/**
 * Check if the string in format "yyyy-MM-dd" is today's date
 */
fun String.isDateToday(clock: Clock = Clock.System): Boolean =
  this == clock.now().toLocalDateTime(TimeZone.currentSystemDefault()).date.toString()

/**
 * Check if timestamp is today's date
 */
fun String.isInstantToday(clock: Clock = Clock.System): Boolean {
  val instant = Instant.fromEpochSeconds(this.toLong())
  val date = instant.toLocalDateTime(TimeZone.currentSystemDefault()).date

  return date == clock.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
}

fun String.isValidEmail(): Boolean {
  val emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
  return this.matches(emailRegex.toRegex())
}

fun String.markdownToHtml(): String = this
  .replace("&", "&amp;")
  .replace("<", "&lt;")
  .replace(">", "&gt;")
  .replace("\"", "&quot;")
  .replace("'", "&#39;")
  .replace("\r\n", "<br>")
  .replace(Regex("""\*\*(.*?)\*\*"""), "<b>$1</b>")
  .replace(Regex("""_(.*?)_"""), "<i>$1</i>")
  .replace(Regex("""\*(.*?)\*"""), "<i>$1</i>")
  .replace(Regex("""`(.*?)`"""), "<code>$1</code>")

fun String.formatAsDisplayHex(): String {
  val value = if (length == 8 && startsWith("ff", ignoreCase = true)) {
    substring(2, 8).uppercase()
  } else {
    uppercase()
  }

  return "#$value"
}

fun String.compareVersions(other: String): Int {
  val thisParts = this.split(".").map { it.toIntOrNull() ?: 0 }
  val otherParts = other.split(".").map { it.toIntOrNull() ?: 0 }

  val maxLength = maxOf(thisParts.size, otherParts.size)

  for (i in 0 until maxLength) {
    val v1 = thisParts.getOrElse(i) { 0 }
    val v2 = otherParts.getOrElse(i) { 0 }

    if (v1 > v2) return 1
    if (v1 < v2) return -1
  }

  return 0
}

fun String.isNewerThan(other: String): Boolean = compareVersions(other) > 0

/**
 * Helper functions to extract attributes from HTML.
 */
fun String.extractAttributes(vararg attributes: String): Map<String, String?> = attributes
  .associateWith { attr ->
    val pattern = """$attr="([^"]*)"""".toRegex()
    pattern.find(this)?.groupValues?.get(1)
  }
