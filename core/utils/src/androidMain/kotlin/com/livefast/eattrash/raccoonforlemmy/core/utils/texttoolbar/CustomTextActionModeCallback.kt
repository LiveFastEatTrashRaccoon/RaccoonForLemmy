package com.livefast.eattrash.raccoonforlemmy.core.utils.texttoolbar

import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.compose.ui.geometry.Rect

private const val ACTION_ID_COPY = 0
private const val ACTION_ID_SEARCH = 1
private const val ACTION_ID_QUOTE = 2
private const val ACTION_ID_CANCEL = 3
private const val GROUP_ID = 0
private const val ORDER_QUOTE = 0
private const val ORDER_COPY = 1
private const val ORDER_SHARE = 2
private const val ORDER_CANCEL = 3

internal class CustomTextActionModeCallback(
    private val rect: Rect,
    private val actions: CustomTextToolbarActions,
    private val onCopyRequested: (() -> Unit)?,
) : ActionMode.Callback2() {
    override fun onCreateActionMode(
        mode: ActionMode?,
        menu: Menu?,
    ): Boolean {
        menu?.apply {
            if (actions.quoteActionLabel != null) {
                add(
                    GROUP_ID,
                    ACTION_ID_QUOTE,
                    ORDER_QUOTE,
                    actions.quoteActionLabel,
                ).setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
            }
            add(
                GROUP_ID,
                ACTION_ID_COPY,
                ORDER_COPY,
                android.R.string.copy,
            ).setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
            add(
                GROUP_ID,
                ACTION_ID_SEARCH,
                ORDER_SHARE,
                actions.shareActionLabel,
            ).setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
            add(
                GROUP_ID,
                ACTION_ID_CANCEL,
                ORDER_CANCEL,
                actions.cancelActionLabel,
            ).setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
        }
        return true
    }

    override fun onPrepareActionMode(
        mode: ActionMode?,
        menu: Menu?,
    ): Boolean = false

    override fun onActionItemClicked(
        mode: ActionMode?,
        item: MenuItem?,
    ): Boolean {
        val res =
            when (item?.itemId) {
                ACTION_ID_COPY -> {
                    onCopyRequested?.invoke()
                    true
                }

                ACTION_ID_SEARCH -> {
                    onCopyRequested?.invoke()
                    actions.onShare?.invoke()
                    true
                }

                ACTION_ID_QUOTE -> {
                    onCopyRequested?.invoke()
                    actions.onQuote?.invoke()
                    true
                }

                ACTION_ID_CANCEL -> {
                    actions.onCancel?.invoke()
                    true
                }

                else -> false
            }
        mode?.finish()
        return res
    }

    override fun onDestroyActionMode(mode: ActionMode?) {
        // no-op
    }

    override fun onGetContentRect(
        mode: ActionMode?,
        view: View?,
        outRect: android.graphics.Rect?,
    ) {
        rect.apply {
            outRect?.set(left.toInt(), top.toInt(), right.toInt(), bottom.toInt())
        }
    }
}
