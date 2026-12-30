package com.scrolless.app.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.scrolless.app.core.model.BlockableApp
import com.scrolless.app.designsystem.icon.ScrollessIcons

private data class ShortVideoTargetInfo(
    val target: BlockableApp,
    val title: String,
    val description: String,
)

private val shortVideoTargets = listOf(
    ShortVideoTargetInfo(
        BlockableApp.REELS,
        "Instagram Reels",
        "Block short videos in Instagram.",
    ),
    ShortVideoTargetInfo(
        BlockableApp.SHORTS,
        "YouTube Shorts",
        "Block Shorts in YouTube and supported variants.",
    ),
    ShortVideoTargetInfo(
        BlockableApp.TIKTOK,
        "TikTok",
        "Block videos in TikTok.",
    ),
    ShortVideoTargetInfo(
        BlockableApp.TIKTOK_LITE,
        "TikTok Lite",
        "Block videos in TikTok Lite.",
    ),
    ShortVideoTargetInfo(
        BlockableApp.FACEBOOK,
        "Facebook Reels",
        "Block Reels in Facebook.",
    ),
    ShortVideoTargetInfo(
        BlockableApp.FACEBOOK_LITE,
        "Facebook Lite",
        "Block videos in Facebook Lite.",
    ),
    ShortVideoTargetInfo(
        BlockableApp.SNAPCHAT,
        "Snapchat Spotlight",
        "Block Spotlight videos in Snapchat.",
    ),
)

@Composable
fun ShortVideosSelectionScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit,
    viewModel: ShortVideosSelectionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ShortVideosSelectionScreenContent(
        modifier = modifier,
        selectedTargets = uiState.selectedTargets,
        onTargetSelectionChange = viewModel::onTargetSelectionChange,
        onNavigateBack = onNavigateBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShortVideosSelectionScreenContent(
    modifier: Modifier = Modifier,
    selectedTargets: Set<BlockableApp>,
    onTargetSelectionChange: (BlockableApp, Boolean) -> Unit,
    onNavigateBack: () -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text("Short Videos Blocking")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            painter = painterResource(ScrollessIcons.ArrowBack),
                            contentDescription = "Back",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = "${selectedTargets.size} targets selected",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 12.dp),
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(
                    items = shortVideoTargets,
                    key = { it.target.name },
                ) { item ->
                    val selected = item.target in selectedTargets

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onTargetSelectionChange(
                                    item.target,
                                    !selected,
                                )
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyLarge,
                            )

                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Checkbox(
                            checked = selected,
                            onCheckedChange = { checked ->
                                onTargetSelectionChange(
                                    item.target,
                                    checked,
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}
