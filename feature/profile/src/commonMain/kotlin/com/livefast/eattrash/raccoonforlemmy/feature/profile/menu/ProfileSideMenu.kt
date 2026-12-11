package com.livefast.eattrash.raccoonforlemmy.feature.profile.menu

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_close
import com.livefast.eattrash.raccoonforlemmy.core.resources.close
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSideMenu(
    onManageAccounts: () -> Unit,
    onManageSubscriptions: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenDrafts: () -> Unit,
    onOpenVotes: () -> Unit,
    onModeratorZone: () -> Unit,
    onCreateCommunity: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val model: ProfileSideMenuMviModel = getViewModel<ProfileSideMenuViewModel>()
    val navigationCoordinator = rememberNavigationCoordinator()
    val uiState by model.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        contentColor = MaterialTheme.colorScheme.onBackground,
        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
        topBar = {
            TopAppBar(
                colors =
                TopAppBarDefaults.topAppBarColors().copy(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                ),
                title = {},
                actions = {
                    IconButton(
                        onClick = {
                            navigationCoordinator.closeSideMenu()
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.close),
                            contentDescription = stringResource(CoreRes.string.button_close),
                        )
                    }
                },
            )
        },
    ) { padding ->
        ProfileMenuContent(
            modifier =
            Modifier
                .fillMaxSize()
                .padding(
                    top = padding.calculateTopPadding(),
                    start = Spacing.m,
                    end = Spacing.m,
                ),
            isModerator = uiState.isModerator,
            canCreateCommunity = uiState.canCreateCommunity,
            isBookmarksVisible = uiState.isBookmarksVisible,
            onManageAccounts = onManageAccounts,
            onManageSubscriptions = onManageSubscriptions,
            onOpenBookmarks = onOpenBookmarks,
            onOpenDrafts = onOpenDrafts,
            onOpenVotes = onOpenVotes,
            onModeratorZone = onModeratorZone,
            onCreateCommunity = onCreateCommunity,
            onLogout = onLogout,
        )
    }
}
