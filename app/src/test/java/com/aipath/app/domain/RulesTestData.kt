package com.aipath.app.domain

import com.aipath.app.data.content.Catalog
import com.aipath.app.data.content.CatalogLesson
import com.aipath.app.data.content.CatalogPillar
import com.aipath.app.data.content.CatalogTrack

/** A small catalog for rule tests: earn has two tracks, study one. */
fun testCatalog(): Catalog {
    fun lessons(prefix: String, n: Int) = (1..n).map { CatalogLesson("$prefix.0$it", 5, "beginner") }
    return Catalog(
        version = 1,
        pillars = listOf(
            CatalogPillar("earn", 1, listOf("earn.basics", "earn.design")),
            CatalogPillar("study", 2, listOf("study.smart")),
        ),
        tracks = listOf(
            CatalogTrack("earn.basics", "earn", 1, true, listOf("freelance", "writing"), lessons("earn.basics", 3)),
            CatalogTrack("earn.design", "earn", 2, true, listOf("design"), lessons("earn.design", 2)),
            CatalogTrack("study.smart", "study", 1, true, listOf("study"), lessons("study.smart", 2)),
        ),
    )
}
