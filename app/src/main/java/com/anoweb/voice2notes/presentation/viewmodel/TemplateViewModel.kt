package com.anoweb.voice2notes.presentation.viewmodel

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anoweb.voice2notes.data.local.entity.Template
import com.anoweb.voice2notes.data.model.TemplateType
import com.anoweb.voice2notes.domain.repository.TemplateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import android.content.Intent
import android.os.Build
import androidx.core.content.FileProvider
import com.anoweb.voice2notes.domain.utils.FileStorageHelper
import java.io.File

/**
 * Author: Mahmood Ahmad
 */


@HiltViewModel
class TemplateViewModel @Inject constructor(
    val repository: TemplateRepository,
    private val fileStorageHelper: FileStorageHelper
) : ViewModel()
{

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Start with all templates
    val templates: StateFlow<List<Template>> = repository.getAllTemplates()
        .onStart { _isLoading.value = true }
        .onEach { _isLoading.value = false }
        .catch { e ->
            _isLoading.value = false
            // handle error (log or expose error state)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun loadTemplatesByType(type: TemplateType): StateFlow<List<Template>> {
        return repository.getTemplatesByType(type)
            .onStart { _isLoading.value = true }
            .onEach { _isLoading.value = false }
            .catch { e ->
                _isLoading.value = false
                // handle error
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun saveTemplate(template: Template) {
        viewModelScope.launch {
            if (template.id == 0L) {
                repository.insertTemplate(template)
            } else {
                repository.updateTemplate(template.copy(updatedAt = System.currentTimeMillis()))
            }
        }
    }

    fun getTemplateById(id: Long): Flow<Template?> {
        return repository.getTemplateById(id)
    }

    fun renameTemplate(templateId: Long, newTitle: String) {
        viewModelScope.launch {
            try {
                // Get the current template
                val currentTemplate = repository.getTemplateById(templateId).first()
                currentTemplate?.let { template ->
                    // Update only the title and updatedAt timestamp
                    val updatedTemplate = template.copy(
                        title = newTitle.trim(),
                        updatedAt = System.currentTimeMillis()
                    )
                    repository.updateTemplate(updatedTemplate)
                }
            } catch (e: Exception) {
                // Handle error (log or expose error state)
                Log.e("TemplateViewModel", "Error renaming template", e)
            }
        }
    }

    // Share templates functionality
    fun shareTemplates(templateIds: List<Long>, context: Context) {
        viewModelScope.launch {
            try {
                val templates = templateIds.mapNotNull { id ->
                    repository.getTemplateById(id).first()
                }

                if (templates.isNotEmpty()) {
                    shareTemplatesAsText(templates, context)
                }
            } catch (e: Exception) {
                Log.e("TemplateViewModel", "Error sharing templates", e)
            }
        }
    }

    private suspend fun shareTemplatesAsText(templates: List<Template>, context: Context) {
        withContext(Dispatchers.IO) {
            try {
                // Create content for sharing
                val content = if (templates.size == 1) {
                    formatTemplateContent(templates.first())
                } else {
                    formatMultipleTemplatesContent(templates)
                }

                // Create a temporary file
                val fileName = if (templates.size == 1) {
                    "${templates.first().title.replace(" ", "_")}_${System.currentTimeMillis()}.txt"
                } else {
                    "Templates_${System.currentTimeMillis()}.txt"
                }

                val tempFile = createTempFile(fileName, content, context)

                // Share the file
                withContext(Dispatchers.Main) {
                    shareFile(tempFile, context)
                }
            } catch (e: Exception) {
                Log.e("TemplateViewModel", "Error creating share content", e)
            }
        }
    }

    private fun createTempFile(fileName: String, content: String, context: Context): File {
        // Create temp file in cache directory (works for all Android versions)
        val tempDir = File(context.cacheDir, "shared_templates")
        if (!tempDir.exists()) {
            tempDir.mkdirs()
        }

        val tempFile = File(tempDir, fileName)
        tempFile.writeText(content)
        return tempFile
    }

    private fun shareFile(file: File, context: Context) {
        try {
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                // Use FileProvider for Android 7.0 and above
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
            } else {
                // Use file URI for older versions
                Uri.fromFile(file)
            }

            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Template Notes")
                putExtra(Intent.EXTRA_TEXT, "Sharing template notes")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Share Template")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            Log.e("TemplateViewModel", "Error sharing file", e)
            // Fallback: share as plain text
            shareAsPlainText(file.readText(), context)
        }
    }

    private fun shareAsPlainText(content: String, context: Context) {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, content)
            putExtra(Intent.EXTRA_SUBJECT, "Template Notes")
        }

        val chooser = Intent.createChooser(shareIntent, "Share Template")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    private fun formatMultipleTemplatesContent(templates: List<Template>): String {
        val content = StringBuilder()
        content.append("TEMPLATE NOTES\n")
        content.append("=".repeat(50)).append("\n\n")

        templates.forEachIndexed { index, template ->
            if (index > 0) {
                content.append("\n").append("-".repeat(50)).append("\n\n")
            }
            content.append(formatSingleTemplateContent(template))
        }

        content.append("\n").append("=".repeat(50)).append("\n")
        content.append("Shared on: ${formatTimestamp(System.currentTimeMillis())}\n")

        return content.toString()
    }

    private fun formatSingleTemplateContent(template: Template): String {
        val content = StringBuilder()

        content.append("${template.templateType.name} TEMPLATE\n")
        content.append("Title: ${template.title}\n")
        content.append("Date: ${template.dateTime}\n\n")

        when (template.templateType) {
            TemplateType.MEETING -> {
                template.participants?.let { content.append("Participants: $it\n\n") }
                template.agenda?.let { content.append("Agenda:\n$it\n\n") }
                template.discussionPoints?.let { content.append("Discussion Points:\n$it\n\n") }
                template.summary?.let { content.append("Summary:\n$it\n\n") }
                template.nextMeeting?.let { content.append("Next Meeting:\n$it\n\n") }
            }

            TemplateType.LECTURE -> {
                template.subject?.let { content.append("Subject: $it\n\n") }
                template.keyTopics?.let { content.append("Key Topics:\n$it\n\n") }
                template.referenceUrl?.let { content.append("Reference URL: $it\n\n") }
                template.diagrams?.let { content.append("Diagrams:\n$it\n\n") }
                template.summary?.let { content.append("Summary:\n$it\n\n") }
            }

            TemplateType.JOURNAL -> {
                template.mood?.let { content.append("Mood: ${getMoodText(it)}\n\n") }
                template.gratitude?.let { content.append("Gratitude:\n$it\n\n") }
                template.keyEvents?.let { content.append("Key Events:\n$it\n\n") }
                template.reflection?.let { content.append("Reflection:\n$it\n\n") }
            }

            TemplateType.TASK -> {
                template.taskName?.let { content.append("Task: $it\n\n") }
                template.priority?.let { content.append("Priority: ${getPriorityText(it)}\n\n") }
                template.notes?.let { content.append("Notes:\n$it\n\n") }
            }

            TemplateType.IDEA -> {
                template.problemStatement?.let { content.append("Problem Statement:\n$it\n\n") }
                template.proposedSolution?.let { content.append("Proposed Solution:\n$it\n\n") }
                template.potentialBenefits?.let { content.append("Potential Benefits:\n$it\n\n") }
                template.challenges?.let { content.append("Challenges:\n$it\n\n") }
                template.notes?.let { content.append("Notes:\n$it\n\n") }
            }
        }

        content.append("Created: ${formatTimestamp(template.createdAt)}\n")
        content.append("Updated: ${formatTimestamp(template.updatedAt)}\n")

        return content.toString()
    }

    // Helper function to create meeting template
    fun createMeetingTemplate(
        title: String,
        dateTime: String,
        participants: String,
        agenda: String,
        discussionPoints: String,
        summary: String,
        nextMeeting: String
    ): Template {
        return Template(
            templateType = TemplateType.MEETING,
            title = title.ifEmpty { "Untitled Meeting" },
            dateTime = dateTime.ifEmpty {
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
            },
            participants = participants.ifEmpty { null },
            agenda = agenda.ifEmpty { null },
            discussionPoints = discussionPoints.ifEmpty { null },
            summary = summary.ifEmpty { null },
            nextMeeting = nextMeeting.ifEmpty { null },
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
    }

    fun saveMeetingTemplate(
        title: String,
        dateTime: String,
        participants: String,
        agenda: String,
        discussionPoints: String,
        summary: String,
        nextMeeting: String,
        task1Checked: Boolean = false,
        task2Checked: Boolean = false
    ) {
        viewModelScope.launch {
            val meetingTemplate = Template(
                templateType = TemplateType.MEETING,
                title = title.ifEmpty { "Untitled Meeting" },
                dateTime = dateTime.ifEmpty {
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                },
                participants = participants.ifEmpty { null },
                agenda = agenda.ifEmpty { null },
                discussionPoints = discussionPoints.ifEmpty { null },
                summary = summary.ifEmpty { null },
                nextMeeting = nextMeeting.ifEmpty { null },
                task1Checked = task1Checked,
                task2Checked = task2Checked,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            repository.insertTemplate(meetingTemplate)
        }
    }

    fun saveJournalTemplate(
        gratitude: String,
        keyEvents: String,
        reflection: String,
        selectedMood: Int,
        task1Checked: Boolean,
        task2Checked: Boolean,
    ) {
        viewModelScope.launch {
            val journalTemplate = Template(
                templateType = TemplateType.JOURNAL, // Assuming you have this enum value
                title = gratitude,
                dateTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
                mood = selectedMood,
                gratitude = gratitude,
                keyEvents = keyEvents,
                reflection = reflection,
                task1Checked = task1Checked,
                task2Checked = task2Checked,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            repository.insertTemplate(journalTemplate)
        }
    }

    fun updateJournalTemplate(
        templateId: Long,
        gratitude: String,
        keyEvents: String,
        reflection: String,
        selectedMood: Int,
        task1Checked: Boolean,
        task2Checked: Boolean,
    ) {
        viewModelScope.launch {
            val journalTemplate = Template(
                id = templateId,  // 👈 set the ID here
                templateType = TemplateType.JOURNAL,
                title = gratitude,
                dateTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()),
                mood = selectedMood,
                gratitude = gratitude,
                keyEvents = keyEvents,
                reflection = reflection,
                task1Checked = task1Checked,
                task2Checked = task2Checked,
                updatedAt = System.currentTimeMillis()
            )

            repository.updateTemplate(journalTemplate)
        }
    }


    fun saveLectureTemplate(
        title: String,
        dateTime: String,
        subject: String,
        keyTopics: String,
        referenceUrl: String,
        diagrams: String,
        summary: String,
        uploadedFiles: List<Uri>,
        task1Checked: Boolean,
        task2Checked: Boolean
    ) {
        viewModelScope.launch {
            try {
                // Save files to internal storage and get file paths
                val filePaths = uploadedFiles.mapNotNull { uri ->
                    fileStorageHelper.saveImageToInternalStorage(uri)
                }

                val filesJson = fileStorageHelper.filePathsToJson(filePaths)

                val lectureTemplate = Template(
                    templateType = TemplateType.LECTURE,
                    title = title.ifEmpty { "Untitled Lecture" },
                    dateTime = dateTime.ifEmpty {
                        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                    },
                    subject = subject.ifEmpty { null },
                    keyTopics = keyTopics.ifEmpty { null },
                    referenceUrl = referenceUrl.ifEmpty { null },
                    diagrams = diagrams.ifEmpty { null },
                    summary = summary.ifEmpty { null },
                    uploadedFiles = filesJson,
                    task1Checked = task1Checked,
                    task2Checked = task2Checked,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                repository.insertTemplate(lectureTemplate)
            } catch (e: Exception) {
                Log.e("TemplateViewModel", "Error saving lecture template", e)
            }
        }
    }

    fun updateLectureTemplate(
        templateId: Long,
        title: String,
        dateTime: String,
        subject: String,
        keyTopics: String,
        referenceUrl: String,
        diagrams: String,
        summary: String,
        uploadedFiles: List<Uri>,
        task1Checked: Boolean,
        task2Checked: Boolean
    ) {
        viewModelScope.launch {
            try {
                // Get current template to check existing files
                val currentTemplate = repository.getTemplateById(templateId).first()

                // Delete old files if they exist
                currentTemplate?.uploadedFiles?.let { oldFilesJson ->
                    val oldFilePaths = fileStorageHelper.jsonToFilePaths(oldFilesJson)
                    oldFilePaths.forEach { filePath ->
                        fileStorageHelper.deleteImage(filePath)
                    }
                }

                // Save new files
                val filePaths = uploadedFiles.mapNotNull { uri ->
                    fileStorageHelper.saveImageToInternalStorage(uri)
                }

                val filesJson = fileStorageHelper.filePathsToJson(filePaths)

                val updatedTemplate = Template(
                    id = templateId,
                    templateType = TemplateType.LECTURE,
                    title = title.ifEmpty { "Untitled Lecture" },
                    dateTime = dateTime.ifEmpty {
                        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                    },
                    subject = subject.ifEmpty { null },
                    keyTopics = keyTopics.ifEmpty { null },
                    referenceUrl = referenceUrl.ifEmpty { null },
                    diagrams = diagrams.ifEmpty { null },
                    summary = summary.ifEmpty { null },
                    uploadedFiles = filesJson,
                    task1Checked = task1Checked,
                    task2Checked = task2Checked,
                    updatedAt = System.currentTimeMillis(),
                    createdAt = currentTemplate?.createdAt ?: System.currentTimeMillis()
                )

                repository.updateTemplate(updatedTemplate)
            } catch (e: Exception) {
                Log.e("TemplateViewModel", "Error updating lecture template", e)
            }
        }
    }


    fun saveIdeaTemplate(
        title: String,
        dateTime: String,
        problemStatement: String,
        proposedSolution: String,
        potentialBenefits: String,
        challenges: String,
        notes: String,
        task1Checked: Boolean,
        task2Checked: Boolean
    ) {
        viewModelScope.launch {
            val ideaTemplate = Template(
                templateType = TemplateType.IDEA, // Assuming you have this enum value
                title = title.ifEmpty { "Untitled Idea" },
                dateTime = dateTime.ifEmpty {
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                },
                problemStatement = problemStatement.ifEmpty { null },
                proposedSolution = proposedSolution.ifEmpty { null },
                potentialBenefits = potentialBenefits.ifEmpty { null },
                challenges = challenges.ifEmpty { null },
                notes = notes.ifEmpty { null },
                task1Checked = task1Checked,
                task2Checked = task2Checked,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            repository.insertTemplate(ideaTemplate)
        }
    }

    fun updateIdeaTemplate(
        templateId: Long,
        title: String,
        dateTime: String,
        problemStatement: String,
        proposedSolution: String,
        potentialBenefits: String,
        challenges: String,
        notes: String,
        task1Checked: Boolean,
        task2Checked: Boolean
    ) {
        viewModelScope.launch {
            val ideaTemplate = Template(
                templateType = TemplateType.IDEA, // Assuming you have this enum value
                title = title.ifEmpty { "Untitled Idea" },
                dateTime = dateTime.ifEmpty {
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                },
                problemStatement = problemStatement.ifEmpty { null },
                proposedSolution = proposedSolution.ifEmpty { null },
                potentialBenefits = potentialBenefits.ifEmpty { null },
                challenges = challenges.ifEmpty { null },
                notes = notes.ifEmpty { null },
                task1Checked = task1Checked,
                task2Checked = task2Checked,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                id = templateId
            )

            repository.updateTemplate(ideaTemplate)
        }
    }

    fun saveTaskTemplate(
        taskName: String,
        dateTime: String,
        selectedPriority: Int,
        notes: String,
        task1Checked: Boolean,
        task2Checked: Boolean
    ) {
        viewModelScope.launch {
            val taskTemplate = Template(
                templateType = TemplateType.TASK, // Assuming you have this enum value
                title = taskName.ifEmpty { "Untitled Task" },
                dateTime = dateTime.ifEmpty {
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                },
                taskName = taskName.ifEmpty { null },
                priority = selectedPriority,
                notes = notes.ifEmpty { null },
                task1Checked = task1Checked,
                task2Checked = task2Checked,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            repository.insertTemplate(taskTemplate)
        }
    }

    fun updateTaskTemplate(
        templateId: Long,
        taskName: String,
        dateTime: String,
        selectedPriority: Int,
        notes: String,
        task1Checked: Boolean,
        task2Checked: Boolean
    ) {
        viewModelScope.launch {
            val taskTemplate = Template(
                templateType = TemplateType.TASK, // Assuming you have this enum value
                title = taskName.ifEmpty { "Untitled Task" },
                dateTime = dateTime.ifEmpty {
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                },
                taskName = taskName.ifEmpty { null },
                priority = selectedPriority,
                notes = notes.ifEmpty { null },
                task1Checked = task1Checked,
                task2Checked = task2Checked,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                id = templateId
            )

            repository.updateTemplate(taskTemplate)
        }
    }

    fun updateMeetingTemplate(
        templateId: Long,
        title: String,
        dateTime: String,
        participants: String,
        agenda: String,
        discussionPoints: String,
        summary: String,
        nextMeeting: String,
        task1Checked: Boolean,
        task2Checked: Boolean
    ) {
        viewModelScope.launch {
            val updatedTemplate = Template(
                id = templateId,
                templateType = TemplateType.MEETING,
                title = title.ifEmpty { "Untitled Meeting" },
                dateTime = dateTime.ifEmpty {
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                },
                participants = participants.ifEmpty { null },
                agenda = agenda.ifEmpty { null },
                discussionPoints = discussionPoints.ifEmpty { null },
                summary = summary.ifEmpty { null },
                nextMeeting = nextMeeting.ifEmpty { null },
                task1Checked = task1Checked,
                task2Checked = task2Checked,
                updatedAt = System.currentTimeMillis()
            )

            repository.updateTemplate(updatedTemplate)
        }
    }



    fun deleteTemplate(template: Template) {
        viewModelScope.launch {
            repository.deleteTemplate(template)
        }
    }

    fun searchTemplates(query: String): StateFlow<List<Template>> {
        return repository.searchTemplates(query)
            .catch { e -> /* handle error */ }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun exportTemplate(template: Template, exportType: ExportType, context: Context) {
        viewModelScope.launch {
            try {
                when (exportType) {
                    ExportType.TXT -> exportToTxt(template, context)
                    ExportType.PDF -> exportToPdf(template, context)
                    else -> { /* Handle other types if needed */ }
                }
            } catch (e: Exception) {
                // Handle export error
                Log.e("TemplateExport", "Export failed", e)
            }
        }
    }

    private suspend fun exportToTxt(template: Template, context: Context) {
        withContext(Dispatchers.IO) {
            val content = formatTemplateContent(template)
            val fileName = "${template.title.replace(" ", "_")}_${System.currentTimeMillis()}.txt"

            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            uri?.let { fileUri ->
                resolver.openOutputStream(fileUri)?.use { outputStream ->
                    outputStream.write(content.toByteArray())
                }
            }
        }
    }

    private suspend fun exportToPdf(template: Template, context: Context) {
        withContext(Dispatchers.IO) {
            val fileName = "${template.title.replace(" ", "_")}_${System.currentTimeMillis()}.pdf"

            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            uri?.let { fileUri ->
                resolver.openOutputStream(fileUri)?.use { outputStream ->
                    createPdfDocument(template, outputStream)
                }
            }
        }
    }

    private fun formatTemplateContent(template: Template): String {
        val content = StringBuilder()

        content.append("${template.templateType.name} TEMPLATE\n")
        content.append("=".repeat(50)).append("\n\n")
        content.append("Title: ${template.title}\n")
        content.append("Date: ${template.dateTime}\n\n")

        when (template.templateType) {
            TemplateType.MEETING -> {
                template.participants?.let { content.append("Participants: $it\n\n") }
                template.agenda?.let { content.append("Agenda:\n$it\n\n") }
                template.discussionPoints?.let { content.append("Discussion Points:\n$it\n\n") }
                template.summary?.let { content.append("Summary:\n$it\n\n") }
                template.nextMeeting?.let { content.append("Next Meeting:\n$it\n\n") }
            }

            TemplateType.LECTURE -> {
                template.subject?.let { content.append("Subject: $it\n\n") }
                template.keyTopics?.let { content.append("Key Topics:\n$it\n\n") }
                template.referenceUrl?.let { content.append("Reference URL: $it\n\n") }
                template.diagrams?.let { content.append("Diagrams:\n$it\n\n") }
                template.summary?.let { content.append("Summary:\n$it\n\n") }
            }

            TemplateType.JOURNAL -> {
                template.mood?.let { content.append("Mood: ${getMoodText(it)}\n\n") }
                template.gratitude?.let { content.append("Gratitude:\n$it\n\n") }
                template.keyEvents?.let { content.append("Key Events:\n$it\n\n") }
                template.reflection?.let { content.append("Reflection:\n$it\n\n") }
            }

            TemplateType.TASK -> {
                template.taskName?.let { content.append("Task: $it\n\n") }
                template.priority?.let { content.append("Priority: ${getPriorityText(it)}\n\n") }
                template.notes?.let { content.append("Notes:\n$it\n\n") }
            }

            TemplateType.IDEA -> {
                template.problemStatement?.let { content.append("Problem Statement:\n$it\n\n") }
                template.proposedSolution?.let { content.append("Proposed Solution:\n$it\n\n") }
                template.potentialBenefits?.let { content.append("Potential Benefits:\n$it\n\n") }
                template.challenges?.let { content.append("Challenges:\n$it\n\n") }
                template.notes?.let { content.append("Notes:\n$it\n\n") }
            }
        }

        content.append("-".repeat(50)).append("\n")
        content.append("Created: ${formatTimestamp(template.createdAt)}\n")
        content.append("Updated: ${formatTimestamp(template.updatedAt)}\n")

        return content.toString()
    }

    private fun createPdfDocument(template: Template, outputStream: OutputStream) {
        // Using iText7 for PDF creation
        val pdfWriter = com.itextpdf.kernel.pdf.PdfWriter(outputStream)
        val pdfDocument = com.itextpdf.kernel.pdf.PdfDocument(pdfWriter)
        val document = com.itextpdf.layout.Document(pdfDocument)

        // Add title
        val titleFont = com.itextpdf.kernel.font.PdfFontFactory.createFont()
        val title = com.itextpdf.layout.element.Paragraph("${template.templateType.name} TEMPLATE")
            .setFont(titleFont)
            .setFontSize(20f)
        document.add(title)

        // Add content based on template type
        val content = formatTemplateContent(template)
        val paragraph = com.itextpdf.layout.element.Paragraph(content)
            .setFont(titleFont)
            .setFontSize(12f)
        document.add(paragraph)

        document.close()
    }

    private fun getMoodText(mood: Int): String {
        return when (mood) {
            1 -> "Very Sad"
            2 -> "Sad"
            3 -> "Neutral"
            4 -> "Happy"
            5 -> "Very Happy"
            else -> "Unknown"
        }
    }

    private fun getPriorityText(priority: Int): String {
        return when (priority) {
            1 -> "Low"
            2 -> "Medium"
            3 -> "High"
            else -> "Unknown"
        }
    }

    private fun formatTimestamp(timestamp: Long): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
    }

    fun searchTemplates(query: String, callback: (List<Template>) -> Unit) {
        viewModelScope.launch {
            try {
                repository.searchTemplates(query)
                    .catch { e ->
                        Log.e("TemplateViewModel", "Search error", e)
                        callback(emptyList())
                    }
                    .collect { templates ->
                        callback(templates)
                    }
            } catch (e: Exception) {
                Log.e("TemplateViewModel", "Search error", e)
                callback(emptyList())
            }
        }
    }

}