package com.example.tvapp.utils

import android.view.View

/**
 * Focus animation helper - minimal version
 * Position-based tilt is handled by CarouselTiltHelper
 * This only sets up perspective for smooth 3D rendering
 */
object TiltAnimationHelper {

    /**
     * Setup view for 3D rendering without any animation
     * Tilt is position-based via CarouselTiltHelper, not focus-based
     */
    fun applySubtleHover(view: View) {
        // Setup 3D perspective only
        val density = view.context.resources.displayMetrics.density
        view.cameraDistance = density * 1600f
        
        // Pivot at center
        view.pivotX = view.width / 2f
        view.pivotY = view.height / 2f
    }

    /**
     * Legacy method - no-op since we use position-based tilt
     */
    fun applyTiltOnFocus(view: View) {
        applySubtleHover(view)
    }
}
