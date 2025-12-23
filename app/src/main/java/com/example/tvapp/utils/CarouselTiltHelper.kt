package com.example.tvapp.utils

import android.view.View
import androidx.leanback.widget.HorizontalGridView
import androidx.recyclerview.widget.RecyclerView

/**
 * Premium edge-based carousel
 * 
 * - First 2: tilt only after scrolling past 4 items
 * - Last 2: tilt only if more items exist on right
 * - Middle images: flat + normal size
 */
object CarouselTiltHelper {

    private const val EDGE_TILT_ANGLE = 20f
    private const val EDGE_SCALE = 0.88f
    private const val MIDDLE_SCALE = 1.0f
    private const val CAMERA_DISTANCE_MULTIPLIER = 12f
    private const val SCROLL_THRESHOLD = 1
    // Start left tilt after scrolling past 4 items

    fun apply(gridView: HorizontalGridView) {
        gridView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                applyEdgeTransforms(gridView)
            }

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    applyEdgeTransforms(gridView)
                }
            }
        })

        gridView.post { applyEdgeTransforms(gridView) }

        gridView.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            gridView.post { applyEdgeTransforms(gridView) }
        }

        gridView.addOnChildAttachStateChangeListener(object : RecyclerView.OnChildAttachStateChangeListener {
            override fun onChildViewAttachedToWindow(view: View) {
                gridView.post { applyEdgeTransforms(gridView) }
            }
            override fun onChildViewDetachedFromWindow(view: View) {}
        })
    }

    private fun applyEdgeTransforms(gridView: HorizontalGridView) {
        val childCount = gridView.childCount
        if (childCount == 0) return

        // Get adapter positions
        val firstVisiblePosition = gridView.layoutManager?.let {
            (it as? RecyclerView.LayoutManager)?.getPosition(gridView.getChildAt(0) ?: return)
        } ?: 0
        
        val adapter = gridView.adapter
        val totalItems = adapter?.itemCount ?: 0

        val visibleIndices = mutableListOf<Int>()
        for (i in 0 until childCount) {
            val child = gridView.getChildAt(i) ?: continue
            if (isItemVisible(child, gridView)) {
                visibleIndices.add(i)
            }
        }

        if (visibleIndices.isEmpty()) return

        val firstTwo = visibleIndices.take(2).toSet()
        val lastTwo = visibleIndices.takeLast(2).toSet()
        
        // Check if we've scrolled past threshold for left tilt
        val applyLeftTilt = firstVisiblePosition >= SCROLL_THRESHOLD
        
        // Check if there are more items on the right for right tilt
        val lastVisiblePosition = firstVisiblePosition + visibleIndices.size - 1
        val applyRightTilt = lastVisiblePosition < totalItems - 1

        for (i in 0 until childCount) {
            val child = gridView.getChildAt(i) ?: continue
            setupPerspective(child)

            when {
                i in firstTwo && applyLeftTilt -> {
                    // First 2: tilt inward + smaller (only after scrolling)
                    child.rotationY = EDGE_TILT_ANGLE
                    child.scaleX = EDGE_SCALE
                    child.scaleY = EDGE_SCALE
                    child.alpha = 0.9f
                }
                i in lastTwo && applyRightTilt -> {
                    // Last 2: tilt inward + smaller (only if more items exist)
                    child.rotationY = -EDGE_TILT_ANGLE
                    child.scaleX = EDGE_SCALE
                    child.scaleY = EDGE_SCALE
                    child.alpha = 0.9f
                }
                else -> {
                    // Middle or edge without tilt: flat + full size
                    child.rotationY = 0f
                    child.scaleX = MIDDLE_SCALE
                    child.scaleY = MIDDLE_SCALE
                    child.alpha = 1.0f
                }
            }
        }
    }

    private fun isItemVisible(child: View, gridView: HorizontalGridView): Boolean {
        val itemLeft = child.left
        val itemRight = child.right
        val gridLeft = gridView.paddingLeft
        val gridRight = gridView.width - gridView.paddingRight
        return itemRight > gridLeft && itemLeft < gridRight
    }

    private fun setupPerspective(view: View) {
        val density = view.context.resources.displayMetrics.density
        view.cameraDistance = density * view.width.coerceAtLeast(1) * CAMERA_DISTANCE_MULTIPLIER
        view.pivotX = view.width / 2f
        view.pivotY = view.height / 2f
    }

    fun reset(gridView: HorizontalGridView) {
        for (i in 0 until gridView.childCount) {
            gridView.getChildAt(i)?.let { child ->
                child.rotationY = 0f
                child.scaleX = 1f
                child.scaleY = 1f
                child.alpha = 1f
            }
        }
    }
}
