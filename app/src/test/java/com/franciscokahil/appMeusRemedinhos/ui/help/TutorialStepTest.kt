package com.franciscokahil.appMeusRemedinhos.ui.help

import org.junit.Assert.assertEquals
import org.junit.Test

class TutorialStepTest {

    @Test
    fun tutorialPagesMatchesHelpTopicsInOrder() {
        val pages = tutorialPages()

        assertEquals(7, pages.size)
        assertEquals(HelpTopic.entries, pages.map { it.topic })
        assertEquals((0..6).toList(), pages.map { it.topic.pageIndex })
    }

    @Test
    fun coercePageIndexClampsOutOfRangeValues() {
        assertEquals(0, HelpTopic.coercePageIndex(-10))
        assertEquals(0, HelpTopic.coercePageIndex(-1))
        assertEquals(0, HelpTopic.coercePageIndex(0))
        assertEquals(4, HelpTopic.coercePageIndex(4))
        assertEquals(6, HelpTopic.coercePageIndex(6))
        assertEquals(6, HelpTopic.coercePageIndex(7))
        assertEquals(6, HelpTopic.coercePageIndex(99))
    }

    @Test
    fun tutorialPagesUseDistinctStringResources() {
        val pages = tutorialPages()

        assertEquals(pages.size, pages.map { it.tabLabelRes }.distinct().size)
        assertEquals(pages.size, pages.map { it.previewIntroRes }.distinct().size)
        assertEquals(pages.size, pages.map { it.titleRes }.distinct().size)
        assertEquals(pages.size, pages.map { it.descriptionRes }.distinct().size)

        val tips = pages.mapNotNull { it.tipRes }
        assertEquals(tips.size, tips.distinct().size)

        val allBullets = pages.flatMap { it.bullets }
        assertEquals(allBullets.size, allBullets.distinct().size)
    }
}
