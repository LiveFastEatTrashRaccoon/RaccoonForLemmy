package com.livefast.eattrash.raccoonforlemmy.unit.selectinstance

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.Option
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.OptionId
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.add_circle
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_add
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_cancel
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_confirm
import com.livefast.eattrash.raccoonforlemmy.core.resources.comment_action_delete
import com.livefast.eattrash.raccoonforlemmy.core.resources.dialog_title_change_instance
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_are_you_sure
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforlemmy.unit.selectinstance.components.SelectInstanceItem
import com.livefast.eattrash.raccoonforlemmy.unit.selectinstance.dialog.ChangeInstanceDialog
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectInstanceBottomSheet(
    modifier: Modifier = Modifier,
    sheetScope: CoroutineScope = rememberCoroutineScope(),
    state: SheetState = rememberModalBottomSheetState(),
    onSelect: ((String?) -> Unit)? = null,
    model: SelectInstanceMviModel = metroViewModel<SelectInstanceViewModel>(),
) {
    val uiState by model.uiState.collectAsStateWithLifecycle()
    var changeInstanceDialogOpen by remember {
        mutableStateOf(false)
    }

    val lazyListState = rememberLazyListState()
    val reorderableLazyColumnState =
        rememberReorderableLazyListState(lazyListState) { from, to ->
            model.reduce(
                SelectInstanceMviModel.Intent.SwapIntances(
                    from = from.index - 1,
                    to = to.index - 1,
                ),
            )
        }
    var instanceToDelete by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(model) {
        model.effects
            .onEach { evt ->
                when (evt) {
                    SelectInstanceMviModel.Effect.CloseDialog -> {
                        changeInstanceDialogOpen = false
                    }

                    is SelectInstanceMviModel.Effect.Confirm -> {
                        sheetScope
                            .launch {
                                state.hide()
                            }.invokeOnCompletion {
                                onSelect?.invoke(evt.instance)
                            }
                    }
                }
            }.launchIn(this)
    }

    ModalBottomSheet(
        modifier = modifier,
        contentWindowInsets = { WindowInsets.navigationBars },
        sheetState = state,
        onDismissRequest = {
            onSelect?.invoke(null)
        },
    ) {
        Column(
            modifier = Modifier.padding(bottom = Spacing.xs),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.s),
            ) {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    text = stringResource(CoreRes.string.dialog_title_change_instance),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                IconButton(
                    modifier = Modifier.align(Alignment.TopEnd),
                    onClick = {
                        changeInstanceDialogOpen = true
                    },
                ) {
                    Icon(
                        imageVector = vectorResource(CoreRes.drawable.add_circle),
                        contentDescription = stringResource(CoreRes.string.button_add),
                    )
                }
            }
            Spacer(modifier = Modifier.height(Spacing.xs))
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Spacing.xxs),
            ) {
                if (uiState.instances.isEmpty()) {
                    item {
                        Text(
                            modifier = Modifier.fillMaxWidth().padding(top = Spacing.xs),
                            textAlign = TextAlign.Center,
                            text = stringResource(CoreRes.string.message_empty_list),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                } else {
                    item {
                        // workaround for https://github.com/Calvin-LL/Reorderable/issues/4
                        ReorderableItem(
                            state = reorderableLazyColumnState,
                            key = "dummy",
                            enabled = false,
                            modifier = Modifier.fillMaxWidth().height(Dp.Hairline),
                        ) {}
                    }
                }
                items(
                    items = uiState.instances,
                    key = { it },
                ) { instance ->
                    ReorderableItem(
                        state = reorderableLazyColumnState,
                        key = instance,
                    ) { isDragging ->
                        val isActive = instance == uiState.currentInstance
                        val elevation by animateDpAsState(if (isDragging) 4.dp else 0.dp)
                        Surface(
                            color = Color.Transparent,
                            tonalElevation = 1.5.dp,
                            shadowElevation = elevation,
                        ) {
                            SelectInstanceItem(
                                instance = instance,
                                isActive = isActive,
                                onStartDrag = {
                                    model.reduce(SelectInstanceMviModel.Intent.HapticIndication)
                                },
                                onClick = {
                                    model.reduce(
                                        SelectInstanceMviModel.Intent.SelectInstance(instance),
                                    )
                                },
                                reorderableScope = this,
                                options =
                                buildList {
                                    if (!isActive) {
                                        this +=
                                            Option(
                                                OptionId.Delete,
                                                stringResource(CoreRes.string.comment_action_delete),
                                            )
                                    }
                                },
                                onSelectOption = { optionId ->
                                    when (optionId) {
                                        OptionId.Delete -> {
                                            instanceToDelete = instance
                                        }

                                        else -> Unit
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }

        if (changeInstanceDialogOpen) {
            ChangeInstanceDialog(
                instanceName = uiState.changeInstanceName,
                instanceNameError = uiState.changeInstanceNameError,
                loading = uiState.changeInstanceLoading,
                onClose = {
                    changeInstanceDialogOpen = false
                },
                onChangeInstanceName = { value ->
                    model.reduce(SelectInstanceMviModel.Intent.ChangeInstanceName(value))
                },
                onSubmit = {
                    model.reduce(SelectInstanceMviModel.Intent.SubmitChangeInstanceDialog)
                },
            )
        }

        instanceToDelete?.also { instance ->
            AlertDialog(
                onDismissRequest = {
                    instanceToDelete = null
                },
                dismissButton = {
                    Button(
                        onClick = {
                            instanceToDelete = null
                        },
                    ) {
                        Text(text = stringResource(CoreRes.string.button_cancel))
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            model.reduce(SelectInstanceMviModel.Intent.DeleteInstance(instance))
                            instanceToDelete = null
                        },
                    ) {
                        Text(text = stringResource(CoreRes.string.button_confirm))
                    }
                },
                text = {
                    Text(text = stringResource(CoreRes.string.message_are_you_sure))
                },
            )
        }
    }
}
