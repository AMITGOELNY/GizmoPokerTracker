package com.ghn.poker.feature.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghn.poker.core.ui.preview.PHONE_HEIGHT
import com.ghn.poker.core.ui.preview.PHONE_WIDTH
import com.ghn.poker.core.ui.preview.PreviewDevices
import com.ghn.poker.feature.auth.presentation.LoginAction
import com.ghn.poker.feature.auth.presentation.LoginViewModel
import gizmopoker.feature.feature_auth.generated.resources.Res
import gizmopoker.feature.feature_auth.generated.resources.already_member
import gizmopoker.feature.feature_auth.generated.resources.create_account
import gizmopoker.feature.feature_auth.generated.resources.hide_password
import gizmopoker.feature.feature_auth.generated.resources.login_failed
import gizmopoker.feature.feature_auth.generated.resources.missing_details
import gizmopoker.feature.feature_auth.generated.resources.new_to_gizmo
import gizmopoker.feature.feature_auth.generated.resources.password
import gizmopoker.feature.feature_auth.generated.resources.session_tracker
import gizmopoker.feature.feature_auth.generated.resources.show_password
import gizmopoker.feature.feature_auth.generated.resources.sign_in
import gizmopoker.feature.feature_auth.generated.resources.signup_failed
import gizmopoker.feature.feature_auth.generated.resources.username
import gizmopoker.feature.feature_auth.generated.resources.welcome_back
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

private val Ivory = Color(0xFFFCF4E4)
private val Hint = Color(0xFFB2C3BB)
private val Ink = Color(0xFF241E14)
private val FieldShape = RoundedCornerShape(15.dp)
private val GoldFill = Brush.horizontalGradient(
    listOf(Color(0xFFD4A860), Color(0xFFF9DB9D), Color(0xFFE6B979))
)

@Composable
fun LoginScreen(
    launching: Boolean,
    onSplashScreenFinished: () -> Unit,
    onCreateAccountClick: () -> Unit,
    viewModel: LoginViewModel = koinInject()
) {
    val time = rememberLaunchTime(launching, onSplashScreenFinished)
    val state by viewModel.state.collectAsState()
    VelvetScreen(time) { ready ->
        CredentialsForm(
            creating = false,
            ready = ready,
            time = time,
            username = state.username,
            password = state.password,
            loading = state.authenticating,
            failed = state.failed,
            onUsernameChange = { viewModel.onDispatch(LoginAction.OnUsernameChange(it)) },
            onPasswordChange = { viewModel.onDispatch(LoginAction.OnPasswordChange(it)) },
            onSubmit = { viewModel.onDispatch(LoginAction.OnSubmit) },
            onSwitch = onCreateAccountClick
        )
    }
}

@Composable
internal fun VelvetScreen(time: State<Float>, form: @Composable (Boolean) -> Unit) {
    val ready by remember(time) { derivedStateOf { time.value >= LAUNCH_END } }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        VelvetBackground()
        BoxWithConstraints(
            Modifier.systemBarsPadding().displayCutoutPadding().imePadding().widthIn(max = 470.dp).fillMaxSize()
        ) {
            val viewport = maxHeight
            val header = minOf(maxWidth * .92f, (viewport - 390.dp).coerceIn(120.dp, 380.dp))
            val topSpace = ((viewport - header - 390.dp) / 2).coerceAtLeast(0.dp)
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState(), enabled = ready),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(topSpace))
                VelvetHeader(time, viewport - topSpace * 2, Modifier.fillMaxWidth().height(header))
                // Build and measure the fields before the first animation frame. Inserting
                // Material text fields halfway through the lift blocks the UI thread.
                Box(if (ready) Modifier else Modifier.clearAndSetSemantics {}) { form(ready) }
            }
            if (!ready) {
                val offset = minOf(viewport * .25f, maxWidth * .49f, 225.dp)
                Text(
                    text = stringResource(Res.string.session_tracker),
                    modifier = Modifier.align(Alignment.Center).graphicsLayer {
                        val t = time.value
                        val enter = t.between(600, 960)
                        val exit = t.between(LIFT_START, LIFT_START + 240)
                        alpha = enter * (1 - exit)
                        translationY = offset.toPx() + (15 * (1 - enter.easeOut()) - 24 * exit).dp.toPx()
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 3.5.sp,
                    color = Color(0xFFE6D5AB),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun Modifier.reveal(time: State<Float>, index: Int) = graphicsLayer {
    val start = FORM_START + index * ROW_STAGGER
    val progress = time.value.between(start, start + ROW_DURATION).easeOut()
    alpha = progress
    translationY = 55.dp.toPx() * (1 - progress)
}

@Composable
internal fun CredentialsForm(
    creating: Boolean,
    ready: Boolean,
    time: State<Float>,
    username: String,
    password: String,
    loading: Boolean,
    failed: Boolean,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSwitch: () -> Unit,
    initialMissing: Boolean = false
) {
    val focus = LocalFocusManager.current
    val enabled = ready && !loading
    var visible by remember { mutableStateOf(false) }
    var missing by remember(username, password) { mutableStateOf(initialMissing) }
    fun submit() {
        if (!enabled) return
        missing = username.isBlank() || password.isEmpty()
        if (!missing) {
            visible = false
            focus.clearFocus()
            onSubmit()
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Ivory,
        unfocusedTextColor = Ivory,
        disabledTextColor = Hint,
        focusedBorderColor = Champagne,
        unfocusedBorderColor = Color(0x40E0DBBE),
        disabledBorderColor = Color(0x40E0DBBE),
        focusedContainerColor = Color(0x15FFFFFF),
        unfocusedContainerColor = Color(0x0CFFFFFF),
        disabledContainerColor = Color(0x0CFFFFFF),
        focusedPlaceholderColor = Hint,
        unfocusedPlaceholderColor = Hint,
        disabledPlaceholderColor = Hint,
        cursorColor = Champagne
    )
    val action = stringResource(if (creating) Res.string.create_account else Res.string.sign_in)
    Column(
        modifier = Modifier.padding(horizontal = 28.dp).padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(if (creating) Res.string.create_account else Res.string.welcome_back),
            modifier = Modifier.reveal(time, 0).semantics { heading() },
            fontFamily = FontFamily.Serif,
            fontSize = 35.sp,
            lineHeight = 46.sp,
            letterSpacing = (-1).sp,
            color = Ivory,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(26.dp))
        OutlinedTextField(
            value = username,
            onValueChange = onUsernameChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).reveal(time, 1),
            enabled = enabled,
            singleLine = true,
            placeholder = { Text(stringResource(Res.string.username)) },
            textStyle = LocalTextStyle.current.copy(fontSize = 17.sp),
            leadingIcon = { Icon(Icons.Outlined.Person, null, tint = Champagne) },
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
            colors = fieldColors,
            shape = FieldShape
        )
        Spacer(Modifier.height(15.dp))
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).reveal(time, 2),
            enabled = enabled,
            singleLine = true,
            placeholder = { Text(stringResource(Res.string.password)) },
            textStyle = LocalTextStyle.current.copy(fontSize = 17.sp),
            leadingIcon = { Icon(Icons.Outlined.Lock, null, tint = Champagne, modifier = Modifier.size(21.dp)) },
            trailingIcon = {
                IconButton(onClick = { visible = !visible }, enabled = enabled) {
                    Icon(
                        imageVector = if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = stringResource(if (visible) Res.string.hide_password else Res.string.show_password),
                        tint = Hint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            },
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { submit() }),
            colors = fieldColors,
            shape = FieldShape
        )
        Box(Modifier.heightIn(min = 31.dp), contentAlignment = Alignment.Center) {
            if (missing || failed) {
                val error = when {
                    missing -> Res.string.missing_details
                    creating -> Res.string.signup_failed
                    else -> Res.string.login_failed
                }
                Text(
                    stringResource(error),
                    modifier = Modifier.padding(vertical = 5.dp).semantics { liveRegion = LiveRegionMode.Polite },
                    fontSize = 14.sp,
                    color = Color(0xFFFFBCAB),
                    textAlign = TextAlign.Center
                )
            }
        }
        Box(
            modifier = Modifier.fillMaxWidth().reveal(time, 4).clip(FieldShape)
                .background(GoldFill)
                .clickable(enabled = enabled, role = Role.Button) { submit() }
                .heightIn(min = 60.dp).padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            if (loading) {
                CircularProgressIndicator(Modifier.size(24.dp), color = Ink, strokeWidth = 2.dp)
            } else {
                Text(
                    action,
                    modifier = Modifier.padding(horizontal = 28.dp),
                    textAlign = TextAlign.Center,
                    color = Ink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.align(Alignment.CenterEnd).size(21.dp), Ink)
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth().reveal(time, 5),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(if (creating) Res.string.already_member else Res.string.new_to_gizmo),
                color = Hint,
                fontSize = 15.sp
            )
            TextButton(onClick = onSwitch, enabled = enabled) {
                Text(
                    stringResource(if (creating) Res.string.sign_in else Res.string.create_account),
                    color = Champagne,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@PreviewDevices
@Composable
private fun LoginPreview() = AuthPreview()

@Preview(name = "Loading", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun LoginLoadingPreview() = AuthPreview(form = FormPreviewState.LOADING)

@Preview(name = "Missing password", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun LoginValidationPreview() = AuthPreview(form = FormPreviewState.MISSING_PASSWORD)

@Preview(name = "Error", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun LoginErrorPreview() = AuthPreview(form = FormPreviewState.ERROR)
