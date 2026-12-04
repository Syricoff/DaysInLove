package com.syricoff.daysinlove.util

import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.HapticFeedbackConstants
import android.view.View

/**
 * Haptic Feedback Utility
 * Centralizes all haptic feedback calls for consistent user experience.
 */
object HapticUtil {
    // You can couple this with a DataStore preference later if needed
    var isAppHapticsEnabled = true

    /** standard UI Tap (Keyboard feel) */
    fun performUIHaptic(view: View) {
        if (!isAppHapticsEnabled) return
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    /** Light Tick (Clock/Selection feel) */
    fun performLightHaptic(view: View) {
        if (!isAppHapticsEnabled) return
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    /** Heavy/Virtual Key (Button press feel) */
    fun performHeavyHaptic(view: View) {
        if (!isAppHapticsEnabled) return
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
    }
    
    /** Micro Haptic (Extremely subtle tick) for drag gestures */
    fun performMicroHaptic(view: View) {
        if (!isAppHapticsEnabled) return
        // Simplistic fallback for micro-haptic. 
        // In real app, uses Vibrator primitive effects for finer control
        view.performHapticFeedback(HapticFeedbackConstants.TEXT_HANDLE_MOVE)
    }
}