package com.aaralink.ui.common

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class SpacingItemDecoration(
    private val spacing: Int,
    private val orientation: Int = RecyclerView.VERTICAL,
    private val includeEdge: Boolean = false
) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State
    ) {
        val position = parent.getChildAdapterPosition(view)
        if (orientation == RecyclerView.VERTICAL) {
            if (includeEdge && position == 0) {
                outRect.top = spacing
            }
            outRect.bottom = spacing
        } else {
            if (includeEdge && position == 0) {
                outRect.left = spacing
            }
            outRect.right = spacing
        }
    }
}
