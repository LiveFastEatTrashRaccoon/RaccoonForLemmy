package com.livefast.eattrash.raccoonforlemmy.core.utils.compose

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.relocation.BringIntoViewModifierNode
import androidx.compose.ui.relocation.bringIntoView

fun Modifier.preventScrollOnSelection(): Modifier = this then PreventScrollOnSelectionElement

private data object PreventScrollOnSelectionElement :
    ModifierNodeElement<PreventScrollOnSelectionNode>() {
    override fun create() = PreventScrollOnSelectionNode()

    override fun update(node: PreventScrollOnSelectionNode) = Unit

    override fun InspectorInfo.inspectableProperties() {
        name = "preventScrollOnSelection"
    }
}

private class PreventScrollOnSelectionNode :
    Modifier.Node(),
    BringIntoViewModifierNode,
    CompositionLocalConsumerModifierNode {
    override suspend fun bringIntoView(
        childCoordinates: LayoutCoordinates,
        boundsProvider: () -> Rect?
    ) {
        val isTouch = currentValueOf(LocalInputModeManager).inputMode == InputMode.Touch
        if (isTouch) {
            return
        }
        // Pass the request on to the scrollable parents, in this node's coordinates
        bringIntoView {
            val bounds = boundsProvider() ?: return@bringIntoView null
            val topLeft = requireLayoutCoordinates().localPositionOf(
                sourceCoordinates = childCoordinates,
                relativeToSource = bounds.topLeft
            )
            Rect(
                offset = topLeft,
                size = bounds.size
            )
        }
    }
}
