package com.anoweb.voice2notes.domain.usecase


/**
 * Author: Mahmood Ahmad
 */


// ExportRecordingUseCase.kt
import android.content.Context
import android.os.Environment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import android.graphics.pdf.PdfDocument
import android.graphics.Paint
import android.graphics.Color
import android.graphics.Typeface
import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository

class ExportRecordingUseCase @Inject constructor(
    private val context: Context,
    private val repository: AudioRecordingRepository
) {

    suspend fun exportAudio(recordingIds: List<Long>): Result<List<String>> {
        return withContext(Dispatchers.IO) {
            try {
                val exportedFiles = mutableListOf<String>()

                for (recordingId in recordingIds) {
                    val recording = repository.getRecordingById(recordingId)
                    if (recording != null) {
                        val sourceFile = File(recording.filePath)
                        if (sourceFile.exists()) {
                            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                            val exportFile = File(downloadsDir, "VoiceNote_${recording.title}_${System.currentTimeMillis()}.m4a")

                            sourceFile.copyTo(exportFile, overwrite = true)
                            exportedFiles.add(exportFile.absolutePath)
                        }
                    }
                }

                if (exportedFiles.isNotEmpty()) {
                    Result.success(exportedFiles)
                } else {
                    Result.failure(Exception("No audio files found to export"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun exportAsTxt(recordingIds: List<Long>): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val stringBuilder = StringBuilder()

                for (recordingId in recordingIds) {
                    val recording = repository.getRecordingById(recordingId)
                    if (recording != null) {
                        stringBuilder.append("Recording: ${recording.title}\n")
                        stringBuilder.append("Date: ${recording.recordingDate} ${recording.recordingTime}\n")
                        stringBuilder.append("Duration: ${formatDuration(recording.duration)}\n")
                        stringBuilder.append("Notes:\n")

                        val notes = recording.notes.ifBlank { "No notes available" }
                        stringBuilder.append(notes)
                        stringBuilder.append("\n")
                        stringBuilder.append("=".repeat(50))
                        stringBuilder.append("\n\n")
                    }
                }

                if (stringBuilder.isEmpty()) {
                    return@withContext Result.failure(Exception("No notes found to export"))
                }

                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val fileName = if (recordingIds.size == 1) {
                    val recording = repository.getRecordingById(recordingIds.first())
                    "VoiceNote_${recording?.title}_${System.currentTimeMillis()}.txt"
                } else {
                    "VoiceNotes_Export_${System.currentTimeMillis()}.txt"
                }

                val txtFile = File(downloadsDir, fileName)
                FileOutputStream(txtFile).use { output ->
                    output.write(stringBuilder.toString().toByteArray())
                }

                Result.success(txtFile.absolutePath)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun exportAsPdf(recordingIds: List<Long>): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val pdfDocument = PdfDocument()
                val paint = Paint().apply {
                    color = Color.BLACK
                    textSize = 14f
                    typeface = Typeface.DEFAULT
                }

                val titlePaint = Paint().apply {
                    color = Color.BLACK
                    textSize = 18f
                    typeface = Typeface.DEFAULT_BOLD
                }

                var pageNumber = 1
                var currentY = 50f
                val pageHeight = 842f // A4 page height in points
                val pageWidth = 595f // A4 page width in points
                val margin = 50f
                val lineHeight = 20f
                val maxWidth = pageWidth - (margin * 2)

                var pageInfo = PdfDocument.PageInfo.Builder(pageWidth.toInt(), pageHeight.toInt(), pageNumber).create()
                var page = pdfDocument.startPage(pageInfo)
                var canvas = page.canvas

                for (recordingId in recordingIds) {
                    val recording = repository.getRecordingById(recordingId)
                    if (recording != null) {
                        // Check if we need a new page
                        if (currentY > pageHeight - 100) {
                            pdfDocument.finishPage(page)
                            pageNumber++
                            pageInfo = PdfDocument.PageInfo.Builder(pageWidth.toInt(), pageHeight.toInt(), pageNumber).create()
                            page = pdfDocument.startPage(pageInfo)
                            canvas = page.canvas
                            currentY = 50f
                        }

                        // Title
                        canvas.drawText("Recording: ${recording.title}", margin, currentY, titlePaint)
                        currentY += lineHeight * 1.5f

                        // Date and duration
                        canvas.drawText("Date: ${recording.recordingDate} ${recording.recordingTime}", margin, currentY, paint)
                        currentY += lineHeight

                        canvas.drawText("Duration: ${formatDuration(recording.duration)}", margin, currentY, paint)
                        currentY += lineHeight * 1.5f

                        // Notes
                        canvas.drawText("Notes:", margin, currentY, titlePaint)
                        currentY += lineHeight

                        val notes = recording.notes.ifBlank { "No notes available" }
                        val words = notes.split(" ")
                        var line = ""

                        for (word in words) {
                            val testLine = if (line.isEmpty()) word else "$line $word"
                            val textWidth = paint.measureText(testLine)

                            if (textWidth > maxWidth && line.isNotEmpty()) {
                                canvas.drawText(line, margin, currentY, paint)
                                currentY += lineHeight
                                line = word

                                // Check if we need a new page
                                if (currentY > pageHeight - 50) {
                                    pdfDocument.finishPage(page)
                                    pageNumber++
                                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth.toInt(), pageHeight.toInt(), pageNumber).create()
                                    page = pdfDocument.startPage(pageInfo)
                                    canvas = page.canvas
                                    currentY = 50f
                                }
                            } else {
                                line = testLine
                            }
                        }

                        if (line.isNotEmpty()) {
                            canvas.drawText(line, margin, currentY, paint)
                            currentY += lineHeight
                        }

                        currentY += lineHeight * 2 // Add spacing between recordings
                    }
                }

                pdfDocument.finishPage(page)

                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val fileName = if (recordingIds.size == 1) {
                    val recording = repository.getRecordingById(recordingIds.first())
                    "VoiceNote_${recording?.title}_${System.currentTimeMillis()}.pdf"
                } else {
                    "VoiceNotes_Export_${System.currentTimeMillis()}.pdf"
                }

                val pdfFile = File(downloadsDir, fileName)
                FileOutputStream(pdfFile).use { output ->
                    pdfDocument.writeTo(output)
                }

                pdfDocument.close()
                Result.success(pdfFile.absolutePath)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    private fun formatDuration(duration: Long): String {
        val totalSeconds = duration / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
}

// Add these functions to AudioRecordingViewModel.kt

