package com.livefast.eattrash.raccoonforlemmy.unit.about

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.livefast.eattrash.raccoonforlemmy.core.architecture.DefaultMviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.architecture.MviDelegate
import com.livefast.eattrash.raccoonforlemmy.core.utils.debug.AppInfoRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.launch

@ContributesIntoMap(
    scope = AppScope::class,
    binding = binding<@ViewModelKey ViewModel>(),
)
@Inject
class AboutDialogViewModel(appInfoRepository: AppInfoRepository) :
    ViewModel(),
    MviDelegate<AboutDialogMvi.Intent, AboutDialogMvi.UiState, AboutDialogMvi.Effect>
    by DefaultMviDelegate(initialState = AboutDialogMvi.UiState()),
    AboutDialogMvi {
    init {
        val appInfo = appInfoRepository.geInfo()
        viewModelScope.launch {
            updateState {
                it.copy(
                    version = appInfo.versionCode,
                )
            }
        }
    }
}
