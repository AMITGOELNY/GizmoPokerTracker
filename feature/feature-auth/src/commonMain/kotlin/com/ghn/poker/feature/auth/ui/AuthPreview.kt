package com.ghn.poker.feature.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import com.ghn.poker.core.ui.preview.SurfacePreview

internal enum class FormPreviewState { EMPTY, LOADING, MISSING_PASSWORD, ERROR }

// Freeze the real launch timeline so Studio can show the handoff without running a clock.
@Composable
internal fun AuthPreview(
    frame: Float = LAUNCH_END,
    creating: Boolean = false,
    form: FormPreviewState = FormPreviewState.EMPTY
) = SurfacePreview {
    val time = rememberUpdatedState(frame)
    VelvetScreen(time) { ready ->
        CredentialsForm(
            creating = creating,
            ready = ready,
            time = time,
            username = if (form == FormPreviewState.EMPTY) "" else "riverfox",
            password = if (form == FormPreviewState.LOADING || form == FormPreviewState.ERROR) "example" else "",
            loading = form == FormPreviewState.LOADING,
            failed = form == FormPreviewState.ERROR,
            initialMissing = form == FormPreviewState.MISSING_PASSWORD,
            onUsernameChange = {},
            onPasswordChange = {},
            onSubmit = {},
            onSwitch = {}
        )
    }
}
