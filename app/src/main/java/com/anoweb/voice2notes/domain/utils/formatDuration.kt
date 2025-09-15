package com.anoweb.voice2notes.domain.utils


/**
 * Author: Mahmood Ahmad
 */


fun formatDuration(durationMs: Long): String {
    val minutes = (durationMs / 1000) / 60
    val seconds = (durationMs / 1000) % 60
    return String.format("%02d:%02d", minutes, seconds)
}
