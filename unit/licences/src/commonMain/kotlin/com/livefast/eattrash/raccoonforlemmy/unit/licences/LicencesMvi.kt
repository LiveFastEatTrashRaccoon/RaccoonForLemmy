package com.livefast.eattrash.raccoonforlemmy.unit.licences

import com.livefast.eattrash.raccoonforlemmy.core.architecture.Mvi
import com.livefast.eattrash.raccoonforlemmy.unit.licences.models.LicenceItem

interface LicencesMvi : Mvi<LicencesMvi.Intent, LicencesMvi.State, LicencesMvi.Effect> {
    sealed interface Intent

    data class State(val items: List<LicenceItem> = emptyList())

    sealed interface Effect
}
