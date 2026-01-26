package com.github.cargomake.parser

import java.io.File

data class CargoMakeTask(
    val name: String,
    val description: String? = null,
    val isPrivate: Boolean = false
)

class MakefileParser {
    // Pattern to match [tasks.taskname] headers
    private val taskHeaderPattern = Regex("""^\s*\[tasks\.([a-zA-Z0-9_-]+)]""", RegexOption.MULTILINE)

    // Pattern to match description = "..." within a task section
    private val descriptionPattern = Regex("""^\s*description\s*=\s*"([^"]*)"""", RegexOption.MULTILINE)

    // Pattern to match private = true within a task section
    private val privatePattern = Regex("""^\s*private\s*=\s*true""", RegexOption.MULTILINE)

    fun parseTasks(makefilePath: String): List<CargoMakeTask> {
        val file = File(makefilePath)
        if (!file.exists() || !file.isFile) {
            return emptyList()
        }

        return try {
            val content = file.readText()
            parseTasksFromContent(content)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun parseTasksFromContent(content: String): List<CargoMakeTask> {
        val tasks = mutableListOf<CargoMakeTask>()

        // Find all task header positions
        val taskMatches = taskHeaderPattern.findAll(content).toList()

        for ((index, match) in taskMatches.withIndex()) {
            val taskName = match.groupValues[1]

            // Get the section content (from this header to next header or end)
            val sectionStart = match.range.last + 1
            val sectionEnd = if (index + 1 < taskMatches.size) {
                taskMatches[index + 1].range.first
            } else {
                content.length
            }

            val sectionContent = if (sectionStart < sectionEnd) {
                content.substring(sectionStart, sectionEnd)
            } else {
                ""
            }

            // Extract description
            val description = descriptionPattern.find(sectionContent)?.groupValues?.get(1)

            // Check if private
            val isExplicitlyPrivate = privatePattern.containsMatchIn(sectionContent)
            val isPrivate = isExplicitlyPrivate || taskName.startsWith("_")

            tasks.add(CargoMakeTask(
                name = taskName,
                description = description,
                isPrivate = isPrivate
            ))
        }

        return tasks.sortedBy { it.name }
    }
}
