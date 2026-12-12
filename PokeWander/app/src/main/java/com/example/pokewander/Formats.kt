package com.example.pokewander

import android.content.Context
import android.icu.text.PluralRules
import java.text.DateFormat
import java.util.Date
import java.util.Locale

/** The app is in Czech, so dates and numbers are formatted in Czech regardless of the phone language. */
object Formats {
    val CZECH: Locale = Locale.forLanguageTag("cs-CZ")

    fun date(millis: Long): String =
        DateFormat.getDateInstance(DateFormat.MEDIUM, CZECH).format(Date(millis))

    fun dateTime(millis: Long): String =
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, CZECH).format(Date(millis))

    fun decimal(value: Double): String = String.format(CZECH, "%.1f", value)

    /**
     * "1 Pokéball", "3 Pokébally", "5 Pokéballů". Android's <plurals> would follow the
     * phone language (English has no "few"), so the Czech rule is picked here.
     */
    fun pokeballs(context: Context, count: Int): String {
        val form = when (PluralRules.forLocale(CZECH).select(count.toDouble())) {
            "one" -> R.string.pokeballs_one
            "few" -> R.string.pokeballs_few
            "many" -> R.string.pokeballs_many
            else -> R.string.pokeballs_other
        }
        return context.getString(form, count)
    }
}
