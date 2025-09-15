package com.anoweb.voice2notes.domain.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


/**
 * Author: Mahmood Ahmad
 */


object DateTimeFormatter {
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("M/d/yyyy", Locale.getDefault())
    private val fullDateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

    fun formatTime(timestamp: Long): String {
        return timeFormat.format(Date(timestamp))
    }

    fun formatDate(timestamp: Long): String {
        return dateFormat.format(Date(timestamp))
    }

    fun formatFullDateTime(timestamp: Long): String {
        return fullDateFormat.format(Date(timestamp))
    }

    fun getCurrentTime(): String = formatTime(System.currentTimeMillis())
    fun getCurrentDate(): String = formatDate(System.currentTimeMillis())
    fun getCurrentTimestamp(): Long = System.currentTimeMillis()
}