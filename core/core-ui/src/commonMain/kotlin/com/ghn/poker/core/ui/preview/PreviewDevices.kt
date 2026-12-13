package com.ghn.poker.core.ui.preview

import androidx.compose.ui.tooling.preview.Preview

const val PHONE_WIDTH = 390
const val PHONE_HEIGHT = 740

/** Use the device set for a representative state and a single phone for additional states. */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.BINARY)
@Preview(name = "Compact", widthDp = 320, heightDp = 560)
@Preview(name = "Standard", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Preview(name = "Large text", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT, fontScale = 1.4f)
annotation class PreviewDevices
