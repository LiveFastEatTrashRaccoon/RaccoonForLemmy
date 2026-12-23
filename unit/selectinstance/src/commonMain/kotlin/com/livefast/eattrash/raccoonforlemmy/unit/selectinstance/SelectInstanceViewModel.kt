package com.livefast.eattrash.raccoonforlemmy.unit.selectinstance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.InstanceSelectionRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.ValidationError
import com.livefast.eattrash.raccoonforlemmy.core.utils.vibrate.HapticFeedback
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.ApiConfigurationRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class SelectInstanceViewModel(
    private val instanceRepository: InstanceSelectionRepository,
    private val communityRepository: CommunityRepository,
    private val apiConfigurationRepository: ApiConfigurationRepository,
    private val hapticFeedback: HapticFeedback,
) : ViewModel(),
    MviDelegate<SelectInstanceMvi.Intent, SelectInstanceMvi.State, SelectInstanceMvi.Effect>
    by DefaultMviDelegate(initialState = SelectInstanceMvi.State()),
    SelectInstanceMvi {
    private val saveOperationChannel = Channel<List<String>>()

    init {
        viewModelScope.launch {
            apiConfigurationRepository.instance
                .onEach { instance ->
                    updateState { it.copy(currentInstance = instance) }
                }.launchIn(this)

            @OptIn(FlowPreview::class)
            saveOperationChannel
                .receiveAsFlow()
                .debounce(500)
                .onEach { newInstances ->
                    instanceRepository.updateAll(newInstances)
                }.launchIn(this)
        }

        if (uiState.value.instances.isEmpty()) {
            viewModelScope.launch {
                val instances = instanceRepository.getAll()
                updateState { it.copy(instances = instances) }
            }
        }
    }

    override fun reduce(intent: SelectInstanceMvi.Intent) {
        when (intent) {
            is SelectInstanceMvi.Intent.SelectInstance -> handleSelectInstance(intent.value)
            is SelectInstanceMvi.Intent.ChangeInstanceName -> handleChangeInstanceName(intent.value)
            is SelectInstanceMvi.Intent.SubmitChangeInstanceDialog -> handleSubmitChangeInstanceDialog()
            is SelectInstanceMvi.Intent.DeleteInstance -> handleDeleteInstance(intent.value)
            is SelectInstanceMvi.Intent.SwapIntances -> handleSwapInstances(intent.from, intent.to)
            SelectInstanceMvi.Intent.HapticIndication -> handleHapticIndication()
        }
    }

    private fun handleChangeInstanceName(value: String) {
        viewModelScope.launch {
            updateState { it.copy(changeInstanceName = value) }
        }
    }

    private fun handleHapticIndication() {
        hapticFeedback.vibrate()
    }

    private fun handleDeleteInstance(value: String) {
        viewModelScope.launch {
            instanceRepository.remove(value)
            val instances = instanceRepository.getAll()
            updateState { it.copy(instances = instances) }
        }
    }

    private fun handleSubmitChangeInstanceDialog() {
        viewModelScope.launch {
            updateState { it.copy(changeInstanceNameError = null) }
        }
        var valid = true
        val instanceName = uiState.value.changeInstanceName
        if (instanceName.isEmpty()) {
            viewModelScope.launch {
                updateState { it.copy(changeInstanceNameError = ValidationError.MissingField) }
            }
            valid = false
        }
        if (!valid) {
            return
        }

        viewModelScope.launch {
            updateState { it.copy(changeInstanceLoading = true) }
            val res =
                communityRepository.getList(
                    instance = instanceName,
                    page = 1,
                    limit = 1,
                )
            if (res.isEmpty()) {
                updateState {
                    it.copy(
                        changeInstanceNameError = ValidationError.InvalidField,
                        changeInstanceLoading = false,
                    )
                }
                return@launch
            }

            updateState {
                it.copy(
                    changeInstanceLoading = false,
                    changeInstanceName = "",
                )
            }
            instanceRepository.add(instanceName)

            emitEffect(SelectInstanceMvi.Effect.CloseDialog)
            val instances = instanceRepository.getAll()
            updateState { it.copy(instances = instances) }
            handleSelectInstance(instanceName)
        }
    }

    private fun handleSwapInstances(from: Int, to: Int) {
        val newInstances =
            uiState.value.instances.toMutableList().apply {
                val element = removeAt(from)
                add(to, element)
            }
        viewModelScope.launch {
            saveOperationChannel.send(newInstances)
            updateState {
                it.copy(instances = newInstances)
            }
        }
    }

    private fun handleSelectInstance(value: String) {
        apiConfigurationRepository.changeInstance(value)
        viewModelScope.launch {
            emitEffect(SelectInstanceMvi.Effect.Confirm(value))
        }
    }
}
