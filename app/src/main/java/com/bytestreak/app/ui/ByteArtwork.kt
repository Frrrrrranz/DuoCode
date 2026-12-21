package com.bytestreak.app.ui

import androidx.annotation.DrawableRes
import com.bytestreak.app.R
import com.bytestreak.app.model.ByteState

@DrawableRes
fun ByteState.drawableResource(): Int = when (this) {
    ByteState.FRESH -> R.drawable.byte_fresh
    ByteState.WAITING -> R.drawable.byte_waiting
    ByteState.REMINDING -> R.drawable.byte_reminding
    ByteState.CONCERNED -> R.drawable.byte_concerned
    ByteState.URGENT -> R.drawable.byte_urgent
    ByteState.PANIC -> R.drawable.byte_panic
    ByteState.SUCCESS -> R.drawable.byte_success
    ByteState.PROUD -> R.drawable.byte_proud
    ByteState.MILESTONE -> R.drawable.byte_milestone
    ByteState.BROKEN_STREAK -> R.drawable.byte_broken_streak
    ByteState.CHECKING -> R.drawable.byte_checking
    ByteState.OFFLINE -> R.drawable.byte_offline
}

/**
 * Artwork framed specifically for the widget's shallow mascot band.
 *
 * The full square illustrations remain available to the app preview, while these
 * variants bias the centered crop upward so Byte's hair, horns, ears, and props
 * are never sliced off at the top of the widget.
 */
@DrawableRes
fun ByteState.widgetDrawableResource(): Int = when (this) {
    ByteState.FRESH -> R.drawable.byte_widget_fresh
    ByteState.WAITING -> R.drawable.byte_widget_waiting
    ByteState.REMINDING -> R.drawable.byte_widget_reminding
    ByteState.CONCERNED -> R.drawable.byte_widget_concerned
    ByteState.URGENT -> R.drawable.byte_widget_urgent
    ByteState.PANIC -> R.drawable.byte_widget_panic
    ByteState.SUCCESS -> R.drawable.byte_widget_success
    ByteState.PROUD -> R.drawable.byte_widget_proud
    ByteState.MILESTONE -> R.drawable.byte_widget_milestone
    ByteState.BROKEN_STREAK -> R.drawable.byte_widget_broken_streak
    ByteState.CHECKING -> R.drawable.byte_widget_checking
    ByteState.OFFLINE -> R.drawable.byte_widget_offline
}

@DrawableRes
fun ByteState.backgroundDrawableResource(): Int = when (this) {
    ByteState.FRESH -> R.drawable.widget_bg_fresh
    ByteState.WAITING -> R.drawable.widget_bg_waiting
    ByteState.REMINDING -> R.drawable.widget_bg_reminding
    ByteState.CONCERNED -> R.drawable.widget_bg_concerned
    ByteState.URGENT -> R.drawable.widget_bg_urgent
    ByteState.PANIC -> R.drawable.widget_bg_panic
    ByteState.SUCCESS -> R.drawable.widget_bg_success
    ByteState.PROUD -> R.drawable.widget_bg_proud
    ByteState.MILESTONE -> R.drawable.widget_bg_milestone
    ByteState.BROKEN_STREAK -> R.drawable.widget_bg_broken_streak
    ByteState.CHECKING -> R.drawable.widget_bg_checking
    ByteState.OFFLINE -> R.drawable.widget_bg_offline
}
