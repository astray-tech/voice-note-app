package com.anoweb.voice2notes.domain.repository

import com.anoweb.voice2notes.data.local.dao.TemplateDao
import com.anoweb.voice2notes.data.local.entity.Template
import com.anoweb.voice2notes.data.model.TemplateType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject


/**
 * Author: Mahmood Ahmad
 */


class TemplateRepository
@Inject constructor
    (private val templateDao: TemplateDao)
{

    fun getAllTemplates(): Flow<List<Template>> = templateDao.getAllTemplates()

    fun getTemplatesByType(type: TemplateType): Flow<List<Template>> =
        templateDao.getTemplatesByType(type)

    fun getTemplateById(id: Long): Flow<Template?> = templateDao.getTemplateById(id)

    suspend fun insertTemplate(template: Template) = templateDao.insertTemplate(template)

    suspend fun updateTemplate(template: Template) = templateDao.updateTemplate(template)

    suspend fun deleteTemplate(template: Template) = templateDao.deleteTemplate(template)

    fun searchTemplates(query: String): Flow<List<Template>> = templateDao.searchTemplates(query)

    // Helper methods to create specific template types
    fun createMeetingTemplate(
        title: String,
        dateTime: String,
        participants: String,
        agenda: String,
        discussionPoints: String,
        summary: String,
        nextMeeting: String,
        additionalData: String? = null
    ) = Template(
        templateType = TemplateType.MEETING,
        title = title,
        dateTime = dateTime,
        participants = participants,
        agenda = agenda,
        discussionPoints = discussionPoints,
        summary = summary,
        nextMeeting = nextMeeting,
        additionalData = additionalData
    )

    fun createLectureTemplate(
        title: String,
        dateTime: String,
        subject: String,
        keyTopics: String,
        referenceUrl: String,
        diagrams: String,
        summary: String,
        additionalData: String? = null
    ) = Template(
        templateType = TemplateType.LECTURE,
        title = title,
        dateTime = dateTime,
        subject = subject,
        keyTopics = keyTopics,
        referenceUrl = referenceUrl,
        diagrams = diagrams,
        summary = summary,
        additionalData = additionalData
    )

    fun createJournalTemplate(
        title: String,
        dateTime: String,
        mood: Int,
        gratitude: String,
        keyEvents: String,
        reflection: String,
        additionalData: String? = null
    ) = Template(
        templateType = TemplateType.JOURNAL,
        title = title,
        dateTime = dateTime,
        mood = mood,
        gratitude = gratitude,
        keyEvents = keyEvents,
        reflection = reflection,
        additionalData = additionalData
    )

    fun createTaskTemplate(
        taskName: String,
        dateTime: String,
        priority: Int,
        notes: String,
        additionalData: String? = null
    ) = Template(
        templateType = TemplateType.TASK,
        title = taskName,
        taskName = taskName,
        dateTime = dateTime,
        priority = priority,
        notes = notes,
        additionalData = additionalData
    )

    fun createIdeaTemplate(
        title: String,
        dateTime: String,
        problemStatement: String,
        proposedSolution: String,
        potentialBenefits: String,
        challenges: String,
        notes: String,
        additionalData: String? = null
    ) = Template(
        templateType = TemplateType.IDEA,
        title = title,
        dateTime = dateTime,
        problemStatement = problemStatement,
        proposedSolution = proposedSolution,
        potentialBenefits = potentialBenefits,
        challenges = challenges,
        notes = notes,
        additionalData = additionalData
    )
}
