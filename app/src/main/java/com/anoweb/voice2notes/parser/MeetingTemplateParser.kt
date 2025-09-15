package com.anoweb.voice2notes.parser


/**
 * Author: Mahmood Ahmad
 */


// Data class to hold parsed meeting information
data class MeetingInfo(
    val title: String = "",
    val dateTime: String = "",
    val participants: String = "",
    val agenda: String = "",
    val discussionPoints: String = "",
    val summary: String = "",
    val nextMeeting: String = ""
)

// Base interface for template parsers
interface TemplateParser {
    fun parseTranscription(transcription: String): Any
}

// Enhanced Meeting template parser with semantic analysis
class SmartMeetingTemplateParser : TemplateParser {

    companion object {
        // Structured patterns (original approach)
        private val TITLE_PATTERNS = listOf(
            Regex("(?:meeting\\s+(?:title|about|regarding|for)\\s*:?\\s*)([^.\\n]+)", RegexOption.IGNORE_CASE),
            Regex("(?:title\\s*:?\\s*)([^.\\n]+)", RegexOption.IGNORE_CASE),
            Regex("(?:this\\s+meeting\\s+is\\s+about\\s*)([^.\\n]+)", RegexOption.IGNORE_CASE),
            Regex("(?:subject\\s*:?\\s*)([^.\\n]+)", RegexOption.IGNORE_CASE)
        )

        private val DATE_TIME_PATTERNS = listOf(
            Regex("(?:date\\s*:?\\s*)([^.\\n]+)", RegexOption.IGNORE_CASE),
            Regex("(?:scheduled\\s+for\\s*)([^.\\n]+)", RegexOption.IGNORE_CASE),
            Regex("(?:time\\s*:?\\s*)([^.\\n]+)", RegexOption.IGNORE_CASE),
            Regex("(?:on\\s+)(\\w+day,?\\s+\\w+\\s+\\d+,?\\s+\\d+)", RegexOption.IGNORE_CASE),
            Regex("(\\d{1,2}[:/]\\d{1,2}(?:[:/]\\d{2,4})?(?:\\s*[ap]m)?)", RegexOption.IGNORE_CASE),
            // Enhanced patterns for natural language dates
            Regex("(?:today|tomorrow|yesterday|next\\s+\\w+day)", RegexOption.IGNORE_CASE),
            Regex("(?:at\\s+)(\\d{1,2}:\\d{2}(?:\\s*[ap]m)?)", RegexOption.IGNORE_CASE)
        )

        private val PARTICIPANTS_PATTERNS = listOf(
            Regex("(?:participants\\s*:?\\s*)([^.\\n]+)", RegexOption.IGNORE_CASE),
            Regex("(?:attendees\\s*:?\\s*)([^.\\n]+)", RegexOption.IGNORE_CASE),
            Regex("(?:members\\s+present\\s*:?\\s*)([^.\\n]+)", RegexOption.IGNORE_CASE),
            Regex("(?:with\\s+)([\\w\\s,]+?)(?:\\s+(?:will|discussed|talked))", RegexOption.IGNORE_CASE),
            Regex("(?:joined\\s+by\\s*)([^.\\n]+)", RegexOption.IGNORE_CASE),
            // Enhanced patterns for natural participant mentions
            Regex("(?:along\\s+with|together\\s+with|including)\\s+([^.\\n]+?)(?:\\s+(?:we|they|the team))", RegexOption.IGNORE_CASE),
            Regex("(?:team\\s+members?)\\s+([\\w\\s,]+?)(?:\\s+(?:were|participated|attended))", RegexOption.IGNORE_CASE)
        )

        // Semantic keyword groups for intelligent parsing
        private val DISCUSSION_KEYWORDS = setOf(
            "discussed", "talked about", "covered", "reviewed", "addressed",
            "examined", "analyzed", "went through", "looked at", "considered",
            "explored", "debated", "clarified", "explained", "mentioned",
            "brought up", "focused on", "touched on"
        )

        private val AGENDA_KEYWORDS = setOf(
            "agenda", "topics", "items", "plan", "schedule", "objectives",
            "goals", "focus", "priorities", "outline", "structure",
            "intended", "planned", "scheduled", "upcoming", "next"
        )

        private val ACTION_KEYWORDS = setOf(
            "action items", "next steps", "follow up", "to do", "tasks",
            "assignments", "responsibilities", "deliverables", "outcomes",
            "decisions", "commitments", "agreed", "assigned", "will do"
        )

        private val SUMMARY_KEYWORDS = setOf(
            "summary", "conclusion", "outcome", "result", "key points",
            "main points", "takeaways", "highlights", "in summary",
            "to summarize", "overall", "final", "wrap up"
        )

        private val PROJECT_KEYWORDS = setOf(
            "project", "work", "development", "implementation", "progress",
            "updates", "status", "phase", "milestone", "deliverable"
        )
    }

    override fun parseTranscription(transcription: String): MeetingInfo {
        val cleanText = preprocessText(transcription)

        return MeetingInfo(
            title = extractTitle(cleanText),
            dateTime = extractDateTime(cleanText),
            participants = extractParticipants(cleanText),
            agenda = extractAgenda(cleanText),
            discussionPoints = extractDiscussionPoints(cleanText),
            summary = extractSummary(cleanText),
            nextMeeting = extractNextMeeting(cleanText)
        )
    }

    private fun preprocessText(text: String): String {
        return text
            .replace(Regex("\\s+"), " ")
            .replace(Regex("[\\r\\n]+"), ". ")
            .trim()
    }

    private fun extractTitle(text: String): String {
        // First try structured patterns
        val structuredTitle = extractField(text, TITLE_PATTERNS)
        if (structuredTitle.isNotEmpty()) return structuredTitle

        // Semantic approach - look for project/topic indicators
        val sentences = text.split(Regex("[.!?]+")).map { it.trim() }

        // Look for sentences with project keywords
        for (sentence in sentences) {
            if (PROJECT_KEYWORDS.any { keyword ->
                    sentence.lowercase().contains(keyword)
                }) {
                // Extract the main subject
                val words = sentence.split(" ").filter { it.isNotEmpty() }
                if (words.size >= 3) {
                    val title = words.take(6).joinToString(" ").take(100)
                    if (title.length > 10) return cleanExtractedText(title)
                }
            }
        }

        // Fallback: use first meaningful sentence
        val firstSentence = sentences.firstOrNull { it.length > 15 && it.split(" ").size >= 4 }
        return if (firstSentence != null) {
            val words = firstSentence.split(" ").take(8).joinToString(" ")
            cleanExtractedText(words)
        } else ""
    }

    private fun extractDateTime(text: String): String {
        // Use existing structured patterns first
        return extractField(text, DATE_TIME_PATTERNS)
    }

    private fun extractParticipants(text: String): String {
        // Try structured patterns first
        val structuredParticipants = extractField(text, PARTICIPANTS_PATTERNS)
        if (structuredParticipants.isNotEmpty()) return structuredParticipants

        // Semantic approach - look for proper nouns and team references
        val properNouns = Regex("\\b[A-Z][a-z]+(?:\\s+[A-Z][a-z]+)*\\b").findAll(text)
            .map { it.value }
            .filter { name ->
                name.length > 2 &&
                        !listOf("We", "They", "The", "This", "That", "Meeting", "Project").contains(name)
            }
            .distinct()
            .take(5)

        if (properNouns.any()) {
            return properNouns.joinToString(", ")
        }

        // Look for team references
        val teamPattern = Regex("(?:team|group|staff|members?)\\s+(?:of\\s+)?([^.]+)", RegexOption.IGNORE_CASE)
        val teamMatch = teamPattern.find(text)
        if (teamMatch != null) {
            return cleanExtractedText(teamMatch.groupValues[1])
        }

        return ""
    }

    private fun extractAgenda(text: String): String {
        // Try structured patterns first
        val sentences = text.split(Regex("[.!?]+")).map { it.trim() }

        // Look for sentences containing agenda-related keywords
        val agendaSentences = sentences.filter { sentence ->
            AGENDA_KEYWORDS.any { keyword ->
                sentence.lowercase().contains(keyword)
            }
        }

        if (agendaSentences.isNotEmpty()) {
            return agendaSentences.joinToString(". ").take(300)
        }

        // Look for sentences with future tense or planning words
        val planSentences = sentences.filter { sentence ->
            val lowerSentence = sentence.lowercase()
            lowerSentence.contains("will") ||
                    lowerSentence.contains("plan") ||
                    lowerSentence.contains("intend") ||
                    lowerSentence.contains("going to") ||
                    lowerSentence.contains("upcoming") ||
                    lowerSentence.contains("next")
        }

        if (planSentences.isNotEmpty()) {
            return planSentences.take(2).joinToString(". ").take(300)
        }

        return ""
    }

    private fun extractDiscussionPoints(text: String): String {
        val sentences = text.split(Regex("[.!?]+")).map { it.trim() }

        // Look for sentences with discussion keywords
        val discussionSentences = sentences.filter { sentence ->
            DISCUSSION_KEYWORDS.any { keyword ->
                sentence.lowercase().contains(keyword)
            }
        }

        if (discussionSentences.isNotEmpty()) {
            return discussionSentences.joinToString(". ").take(400)
        }

        // Look for sentences mentioning specific topics or items
        val topicSentences = sentences.filter { sentence ->
            val lowerSentence = sentence.lowercase()
            (lowerSentence.contains("about") ||
                    lowerSentence.contains("regarding") ||
                    lowerSentence.contains("concerning") ||
                    lowerSentence.contains("related to")) &&
                    sentence.length > 20
        }

        if (topicSentences.isNotEmpty()) {
            return topicSentences.take(3).joinToString(". ").take(400)
        }

        // Fallback: use middle sentences (likely to contain main content)
        val middleStart = sentences.size / 4
        val middleEnd = (sentences.size * 3) / 4
        val middleSentences = sentences.subList(middleStart, minOf(middleEnd, sentences.size))
            .filter { it.length > 15 }

        return middleSentences.take(3).joinToString(". ").take(400)
    }

    private fun extractSummary(text: String): String {
        val sentences = text.split(Regex("[.!?]+")).map { it.trim() }

        // Look for sentences with summary keywords
        val summarySentences = sentences.filter { sentence ->
            SUMMARY_KEYWORDS.any { keyword ->
                sentence.lowercase().contains(keyword)
            }
        }

        if (summarySentences.isNotEmpty()) {
            return summarySentences.joinToString(". ").take(400)
        }

        // Look for concluding sentences (often at the end)
        val lastSentences = sentences.takeLast(3).filter { it.length > 20 }
        if (lastSentences.isNotEmpty()) {
            return lastSentences.joinToString(". ").take(400)
        }

        // Generate summary from key points
        val keyPoints = sentences.filter { sentence ->
            val lowerSentence = sentence.lowercase()
            lowerSentence.contains("important") ||
                    lowerSentence.contains("key") ||
                    lowerSentence.contains("main") ||
                    lowerSentence.contains("significant") ||
                    lowerSentence.contains("crucial")
        }

        return keyPoints.take(2).joinToString(". ").take(400)
    }

    private fun extractNextMeeting(text: String): String {
        val sentences = text.split(Regex("[.!?]+")).map { it.trim() }

        // Look for sentences with action/next steps keywords
        val actionSentences = sentences.filter { sentence ->
            ACTION_KEYWORDS.any { keyword ->
                sentence.lowercase().contains(keyword)
            }
        }

        if (actionSentences.isNotEmpty()) {
            return actionSentences.joinToString(". ").take(300)
        }

        // Look for future-oriented sentences
        val futureSentences = sentences.filter { sentence ->
            val lowerSentence = sentence.lowercase()
            (lowerSentence.contains("next meeting") ||
                    lowerSentence.contains("follow up") ||
                    lowerSentence.contains("will meet") ||
                    lowerSentence.contains("schedule") ||
                    lowerSentence.contains("continue")) &&
                    sentence.length > 15
        }

        return futureSentences.take(2).joinToString(". ").take(300)
    }

    private fun extractField(text: String, patterns: List<Regex>): String {
        for (pattern in patterns) {
            val match = pattern.find(text)
            if (match != null && match.groupValues.size > 1) {
                val extracted = match.groupValues[1].trim()
                if (extracted.isNotBlank()) {
                    return cleanExtractedText(extracted)
                }
            }
        }
        return ""
    }

    private fun cleanExtractedText(text: String): String {
        return text
            .replace(Regex("\\s+"), " ")
            .replace(Regex("[,;]$"), "")
            .replace(Regex("^[^a-zA-Z0-9]*"), "") // Remove leading non-alphanumeric
            .replace(Regex("[^a-zA-Z0-9]*$"), "") // Remove trailing non-alphanumeric
            .trim()
            .take(500)
    }
}

// Factory class to handle different template types
class TemplateParserFactory {

    enum class TemplateType {
        MEETING,
        LECTURE,
        INTERVIEW,
        CONFERENCE,
        WORKSHOP
    }


    companion object {
        fun createParser(templateType: TemplateType): TemplateParser {
            return when (templateType) {
                TemplateType.MEETING -> SmartMeetingTemplateParser()
                // Add other parsers as needed
                TemplateType.LECTURE -> SmartMeetingTemplateParser() // Placeholder - can extend later
                TemplateType.INTERVIEW -> SmartMeetingTemplateParser() // Placeholder - can extend later
                TemplateType.CONFERENCE -> SmartMeetingTemplateParser() // Placeholder - can extend later
                TemplateType.WORKSHOP -> SmartMeetingTemplateParser() // Placeholder - can extend later
            }
        }
    }
}

// Utility extension function for ViewModels
fun String.parseAsMeeting(): MeetingInfo {
    return SmartMeetingTemplateParser().parseTranscription(this) as MeetingInfo
}