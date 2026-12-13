package com.livefast.eattrash.raccoonforlemmy.unit.selectcommunity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.SearchField
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.CommunityItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.CommunityItemPlaceholder
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_close
import com.livefast.eattrash.raccoonforlemmy.core.resources.dialog_title_select_community
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_search_placeholder
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectCommunityDialog(
    onSelect: (CommunityModel?) -> Unit,
    modifier: Modifier = Modifier,
    model: SelectCommunityMviModel = metroViewModel<SelectCommunityViewModel>(),
) {
    val uiState by model.uiState.collectAsStateWithLifecycle()

    BasicAlertDialog(
        modifier = modifier,
        onDismissRequest = {
            model.reduce(SelectCommunityMviModel.Intent.SetSearch(""))
            onSelect(null)
        },
    ) {
        Column(
            modifier =
            Modifier
                .background(color = MaterialTheme.colorScheme.surface)
                .padding(vertical = Spacing.s),
            verticalArrangement = Arrangement.spacedBy(Spacing.s),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(CoreRes.string.dialog_title_select_community),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(Spacing.s))

            SearchField(
                modifier = Modifier.fillMaxWidth(),
                hint = stringResource(CoreRes.string.explore_search_placeholder),
                value = uiState.searchText,
                onValueChange = { value ->
                    model.reduce(SelectCommunityMviModel.Intent.SetSearch(value))
                },
                onClear = {
                    model.reduce(SelectCommunityMviModel.Intent.SetSearch(""))
                },
            )

            Box(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 500.dp, max = 500.dp)
                    .padding(horizontal = Spacing.xs),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
                ) {
                    if (uiState.communities.isEmpty() && uiState.initial) {
                        items(5) {
                            CommunityItemPlaceholder()
                        }
                    }
                    items(uiState.communities, { it.id }) { community ->
                        CommunityItem(
                            modifier =
                            Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background)
                                .onClick(
                                    onClick = {
                                        onSelect(community)
                                    },
                                ),
                            autoLoadImages = uiState.autoLoadImages,
                            preferNicknames = uiState.preferNicknames,
                            community = community,
                        )
                    }

                    item {
                        if (!uiState.initial && !uiState.loading && uiState.canFetchMore) {
                            model.reduce(SelectCommunityMviModel.Intent.LoadNextPage)
                        }
                        if (!uiState.initial && uiState.loading) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(Spacing.xs),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(25.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    model.reduce(SelectCommunityMviModel.Intent.SetSearch(""))
                    onSelect(null)
                },
            ) {
                Text(text = stringResource(CoreRes.string.button_close))
            }
        }
    }
}
