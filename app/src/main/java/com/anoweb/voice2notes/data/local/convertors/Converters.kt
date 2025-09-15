package com.anoweb.voice2notes.data.local.convertors

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.anoweb.voice2notes.data.model.TemplateType


/**
 * Author: Mahmood Ahmad
 */


class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return try {
            gson.fromJson(value, object : TypeToken<List<String>>() {}.type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    @TypeConverter
    fun fromTemplateType(type: TemplateType): String = type.name

    @TypeConverter
    fun toTemplateType(type: String): TemplateType = TemplateType.valueOf(type)
}