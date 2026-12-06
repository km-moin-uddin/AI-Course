package com.aipath.app.data.content

import org.junit.Assert.assertTrue
import org.junit.Test

class ContentValidatorTest {

    private val real = FileContentSource()

    /** The CI gate from BUILD_SPEC.md 6.5: bundled content must have no errors. */
    @Test
    fun bundledContentIsValid() {
        val report = ContentValidator(real).validate()
        report.warnings.forEach { println("content warning: $it") }
        assertTrue(
            "Content errors:\n" + report.errors.joinToString("\n"),
            report.isValid,
        )
    }

    @Test
    fun missingEnglishLessonIsAnError() {
        val source = MapContentSource(mapOf("en/lessons/earn.basics.01.json" to null), base = real)
        val report = ContentValidator(source).validate()
        assertTrue(report.errors.any { "en/lessons/earn.basics.01.json" in it })
    }

    @Test
    fun missingBanglaLessonIsOnlyAWarning() {
        val source = MapContentSource(mapOf("bn/lessons/earn.basics.01.json" to null), base = real)
        val report = ContentValidator(source).validate()
        assertTrue(report.errors.joinToString("\n"), report.isValid)
        assertTrue(report.warnings.any { "bn/lessons/earn.basics.01.json" in it })
    }

    @Test
    fun quizAnswerOutOfRangeIsAnError() {
        val report = validateWithLesson(lessonJson(quiz = """[{"q":"Q","options":["a","b"],"answer":2,"explain":"e"}]"""))
        assertTrue(report.errors.any { "answer 2 is out of range" in it })
    }

    @Test
    fun quizWithOneOptionIsAnError() {
        val report = validateWithLesson(lessonJson(quiz = """[{"q":"Q","options":["a"],"answer":0,"explain":"e"}]"""))
        assertTrue(report.errors.any { "fewer than 2 options" in it })
    }

    @Test
    fun promptStepOutOfRangeIsAnError() {
        val report = validateWithLesson(lessonJson(extra = """"promptStep": 3, "prompt": "p","""))
        assertTrue(report.errors.any { "promptStep 3 is out of range" in it })
    }

    @Test
    fun unparsableJsonIsAnError() {
        val report = validateWithLesson("{ not json")
        assertTrue(report.errors.any { "does not parse" in it })
    }

    @Test
    fun unknownFieldIsAnError() {
        val report = validateWithLesson(lessonJson(extra = """"titel": "typo","""))
        assertTrue(report.errors.any { "does not parse" in it })
    }

    @Test
    fun finishedLessonWithoutHonestyNotesIsAnError() {
        val report = validateWithLesson(lessonJson(isDraft = false))
        assertTrue(report.errors.any { "honesty" in it })
    }

    @Test
    fun unknownInterestInCatalogIsAnError() {
        val catalog = real.read("catalog.json")!!.replace("\"business\"", "\"cooking\"")
        val report = ContentValidator(MapContentSource(mapOf("catalog.json" to catalog), base = real)).validate()
        assertTrue(report.errors.any { "unknown interest 'cooking'" in it })
    }

    private fun validateWithLesson(json: String): ContentValidator.Report {
        val source = MapContentSource(mapOf("en/lessons/earn.basics.01.json" to json), base = real)
        return ContentValidator(source).validate()
    }

    private fun lessonJson(
        quiz: String = """[{"q":"Q","options":["a","b"],"answer":1,"explain":"e"}]""",
        extra: String = "",
        isDraft: Boolean = true,
    ) = """
        {
          "id": "earn.basics.01", "schema": 1, "title": "T", "goal": "G", $extra
          "steps": [ { "title": "s", "body": "b" } ],
          "quiz": $quiz,
          "isDraft": $isDraft
        }
    """.trimIndent()
}
