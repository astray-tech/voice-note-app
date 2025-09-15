package com.anoweb.voice2notes.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.anoweb.voice2notes.data.model.TemplateType


/**
 * Author: Mahmood Ahmad
 */


@Entity(tableName = "templates")
data class Template(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Common fields
    val templateType: TemplateType,
    val title: String,
    val dateTime: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),

    // Meeting Template fields
    val participants: String? = null,
    val agenda: String? = null,
    val discussionPoints: String? = null,
    val nextMeeting: String? = null,

    // Lecture Template fields
    val subject: String? = null,
    val keyTopics: String? = null,
    val referenceUrl: String? = null,
    val diagrams: String? = null,
    val examples: String? = null,

    // Journal Template fields
    val mood: Int? = null,
    val gratitude: String? = null,
    val keyEvents: String? = null,
    val reflection: String? = null,
    val task1Checked: Boolean? = null,
    val task2Checked: Boolean? = null,

    // Task Template fields
    val taskName: String? = null,
    val priority: Int? = null,

    // Idea Template fields
    val problemStatement: String? = null,
    val proposedSolution: String? = null,
    val potentialBenefits: String? = null,
    val challenges: String? = null,

    // Common fields for multiple templates
    val summary: String? = null,
    val notes: String? = null,

    // Additional fields needed for Lecture template
    val uploadedFiles: String? = null, // Store as JSON string of file URIs

    // JSON field for flexible data storage (checklist items, etc.)
    val additionalData: String? = null // Store JSON for complex data like task lists
)
