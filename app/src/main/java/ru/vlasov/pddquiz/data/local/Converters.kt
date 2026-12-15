package ru.vlasov.pddquiz.data.local

import androidx.room.TypeConverter

/** Хранит список строк в одном столбце через служебный разделитель. */
class Converters {

    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString(SEPARATOR)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split(SEPARATOR)

    companion object {
        private const val SEPARATOR = "\u001F"
    }
}
