package com.github.cargomake.parser

import org.junit.Assert.*
import org.junit.Test

class MakefileParserTest {
    private val parser = MakefileParser()

    @Test
    fun testParseTasksFromContent() {
        val content = """
            [tasks.build]
            description = "Build the project"
            command = "cargo"

            [tasks.test]
            description = "Run tests"

            [tasks._private]
            private = true

            [tasks.deploy]
            description = "Deploy"
        """.trimIndent()

        val tasks = parser.parseTasksFromContent(content)

        assertEquals(4, tasks.size)

        val build = tasks.find { it.name == "build" }
        assertNotNull(build)
        assertEquals("Build the project", build?.description)
        assertFalse(build?.isPrivate ?: true)

        val privateTask = tasks.find { it.name == "_private" }
        assertNotNull(privateTask)
        assertTrue(privateTask?.isPrivate ?: false)
    }
}
