package com.franciscokahil.appMeusRemedinhos.ui.help

import androidx.annotation.StringRes
import com.franciscokahil.appMeusRemedinhos.R

enum class HelpTopic(val pageIndex: Int) {
    CHOOSE_SCHEDULE(0),
    READY_TO_SAVE(1),
    CHANGE_TIME(2),
    ADD_MEDICATIONS(3),
    STOCK_CONTROL(4),
    DAILY_USE(5),
    NOTIFICATIONS(6);

    companion object {
        fun coercePageIndex(index: Int): Int =
            index.coerceIn(0, entries.lastIndex)
    }
}

data class TutorialPageData(
    val topic: HelpTopic,
    @param:StringRes val tabLabelRes: Int,
    @param:StringRes val previewIntroRes: Int,
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
    val bullets: List<Int> = emptyList(),
    @param:StringRes val tipRes: Int? = null,
)

fun tutorialPages(): List<TutorialPageData> = listOf(
    TutorialPageData(
        topic = HelpTopic.CHOOSE_SCHEDULE,
        tabLabelRes = R.string.help_tab_choose_schedule,
        previewIntroRes = R.string.help_step_choose_intro,
        titleRes = R.string.help_step_choose_title,
        descriptionRes = R.string.help_step_choose_desc,
    ),
    TutorialPageData(
        topic = HelpTopic.READY_TO_SAVE,
        tabLabelRes = R.string.help_tab_ready_save,
        previewIntroRes = R.string.help_step_save_intro,
        titleRes = R.string.help_step_save_title,
        descriptionRes = R.string.help_step_save_desc,
        bullets = listOf(
            R.string.help_step_save_bullet_1,
            R.string.help_step_save_bullet_2,
            R.string.help_step_save_bullet_3,
        ),
    ),
    TutorialPageData(
        topic = HelpTopic.CHANGE_TIME,
        tabLabelRes = R.string.help_tab_change_time,
        previewIntroRes = R.string.help_step_time_intro,
        titleRes = R.string.help_step_time_title,
        descriptionRes = R.string.help_step_time_desc,
        tipRes = R.string.help_step_time_tip,
    ),
    TutorialPageData(
        topic = HelpTopic.ADD_MEDICATIONS,
        tabLabelRes = R.string.help_tab_add_meds,
        previewIntroRes = R.string.help_step_meds_intro,
        titleRes = R.string.help_step_meds_title,
        descriptionRes = R.string.help_step_meds_desc,
        bullets = listOf(
            R.string.help_step_meds_bullet_1,
            R.string.help_step_meds_bullet_2,
            R.string.help_step_meds_bullet_3,
            R.string.help_step_meds_bullet_4,
        ),
        tipRes = R.string.help_step_meds_tip,
    ),
    TutorialPageData(
        topic = HelpTopic.STOCK_CONTROL,
        tabLabelRes = R.string.help_tab_stock,
        previewIntroRes = R.string.help_step_stock_intro,
        titleRes = R.string.help_step_stock_title,
        descriptionRes = R.string.help_step_stock_desc,
        bullets = listOf(
            R.string.help_step_stock_bullet_1,
            R.string.help_step_stock_bullet_2,
        ),
        tipRes = R.string.help_step_stock_tip,
    ),
    TutorialPageData(
        topic = HelpTopic.DAILY_USE,
        tabLabelRes = R.string.help_tab_daily_use,
        previewIntroRes = R.string.help_step_daily_intro,
        titleRes = R.string.help_step_daily_title,
        descriptionRes = R.string.help_step_daily_desc,
        tipRes = R.string.help_step_daily_tip,
    ),
    TutorialPageData(
        topic = HelpTopic.NOTIFICATIONS,
        tabLabelRes = R.string.help_tab_notifications,
        previewIntroRes = R.string.help_step_notifications_intro,
        titleRes = R.string.help_step_notifications_title,
        descriptionRes = R.string.help_step_notifications_desc,
        tipRes = R.string.help_step_notifications_tip,
    ),
)
