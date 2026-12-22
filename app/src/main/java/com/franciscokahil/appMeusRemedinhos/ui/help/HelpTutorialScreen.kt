package com.franciscokahil.appMeusRemedinhos.ui.help

import android.content.res.Configuration
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.franciscokahil.appMeusRemedinhos.R
import com.franciscokahil.appMeusRemedinhos.ui.components.CombinedPreviews
import com.franciscokahil.appMeusRemedinhos.ui.theme.MeusRemedinhosTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpTutorialScreen(
    initialPage: Int = 0,
    onNavigateBack: () -> Unit,
) {
    val pages = remember { tutorialPages() }
    val safeInitialPage = remember(initialPage) { HelpTopic.coercePageIndex(initialPage) }
    val pagerState = rememberPagerState(initialPage = safeInitialPage) { pages.size }
    val coroutineScope = rememberCoroutineScope()
    val topicListState = rememberLazyListState()

    LaunchedEffect(pagerState.currentPage) {
        topicListState.animateScrollToItem(pagerState.currentPage)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.help_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("help_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("help_close_button"),
                    ) {
                        Text(stringResource(R.string.help_close))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            repeat(pages.size) { index ->
                                val isSelected = pagerState.currentPage == index
                                val width by animateDpAsState(
                                    targetValue = if (isSelected) 18.dp else 6.dp,
                                    label = "indicator_width",
                                )
                                val color by animateColorAsState(
                                    targetValue = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                    label = "indicator_color",
                                )
                                Box(
                                    modifier = Modifier
                                        .height(6.dp)
                                        .width(width)
                                        .clip(CircleShape)
                                        .background(color),
                                )
                            }
                        }

                        Text(
                            text = stringResource(
                                R.string.help_step_indicator,
                                pagerState.currentPage + 1,
                                pages.size,
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("help_step_indicator"),
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (pagerState.currentPage > 0) {
                            OutlinedButton(
                                onClick = {
                                    val prevPage = (pagerState.targetPage - 1).coerceAtLeast(0)
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(prevPage)
                                    }
                                },
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("help_prev_button"),
                            ) {
                                Text(stringResource(R.string.help_previous))
                            }
                        }

                        if (pagerState.currentPage < pages.lastIndex) {
                            Button(
                                onClick = {
                                    val nextPage = (pagerState.targetPage + 1).coerceAtMost(pages.lastIndex)
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(nextPage)
                                    }
                                },
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("help_next_button"),
                            ) {
                                Text(stringResource(R.string.help_next))
                            }
                        } else {
                            Button(
                                onClick = onNavigateBack,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("help_done_button"),
                            ) {
                                Text(stringResource(R.string.help_done))
                            }
                        }
                    }
                }
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            LazyRow(
                state = topicListState,
                modifier = Modifier.testTag("help_topic_row"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(pages, key = { _, page -> page.topic.name }) { index, page ->
                    FilterChip(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        label = { Text("${index + 1}. ${stringResource(page.tabLabelRes)}") },
                        modifier = Modifier.testTag("help_topic_chip_$index"),
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("help_pager"),
            ) { pageIndex ->
                TutorialPageContent(
                    page = pages[pageIndex],
                    isActive = pagerState.currentPage == pageIndex,
                )
            }
        }
    }
}

@Composable
private fun TutorialPageContent(
    page: TutorialPageData,
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(page.previewIntroRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("help_step_intro"),
            )

            Spacer(modifier = Modifier.height(8.dp))

            TutorialIllustration(
                topic = page.topic,
                isActive = isActive,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(page.titleRes),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.testTag("help_step_title"),
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(page.descriptionRes),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (page.bullets.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, start = 4.dp, end = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    page.bullets.forEach { bulletRes ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                            Text(
                                text = stringResource(bulletRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            page.tipRes?.let { tipRes ->
                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.help_tip_label),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = stringResource(tipRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@CombinedPreviews
@Composable
fun HelpTutorialPreview() {
    MeusRemedinhosTheme {
        HelpTutorialScreen(
            initialPage = HelpTopic.CHOOSE_SCHEDULE.pageIndex,
            onNavigateBack = {},
        )
    }
}

@CombinedPreviews
@Composable
fun HelpTutorialSavePreview() {
    MeusRemedinhosTheme {
        HelpTutorialScreen(
            initialPage = HelpTopic.READY_TO_SAVE.pageIndex,
            onNavigateBack = {},
        )
    }
}

@Preview(
    name = "PT-BR Time",
    locale = "pt-rBR",
    showBackground = true,
)
@Composable
fun HelpTutorialTimePreview() {
    MeusRemedinhosTheme {
        HelpTutorialScreen(
            initialPage = HelpTopic.CHANGE_TIME.pageIndex,
            onNavigateBack = {},
        )
    }
}

@Preview(
    name = "PT-BR Meds",
    locale = "pt-rBR",
    showBackground = true,
)
@Composable
fun HelpTutorialMedsPreview() {
    MeusRemedinhosTheme {
        HelpTutorialScreen(
            initialPage = HelpTopic.ADD_MEDICATIONS.pageIndex,
            onNavigateBack = {},
        )
    }
}

@CombinedPreviews
@Composable
fun HelpTutorialStockPreview() {
    MeusRemedinhosTheme {
        HelpTutorialScreen(
            initialPage = HelpTopic.STOCK_CONTROL.pageIndex,
            onNavigateBack = {},
        )
    }
}

@CombinedPreviews
@Composable
fun HelpTutorialLastPagePreview() {
    MeusRemedinhosTheme {
        HelpTutorialScreen(
            initialPage = HelpTopic.NOTIFICATIONS.pageIndex,
            onNavigateBack = {},
        )
    }
}

@Preview(
    name = "Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    locale = "pt-rBR",
    showBackground = true,
)
@Composable
fun HelpTutorialDarkPreview() {
    MeusRemedinhosTheme(darkTheme = true) {
        HelpTutorialScreen(
            initialPage = HelpTopic.DAILY_USE.pageIndex,
            onNavigateBack = {},
        )
    }
}
