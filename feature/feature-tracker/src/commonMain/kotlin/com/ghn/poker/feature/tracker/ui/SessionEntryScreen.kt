package com.ghn.poker.feature.tracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ghn.gizmodb.common.models.GameType
import com.ghn.gizmodb.common.models.Venue
import com.ghn.poker.core.ui.components.PrimaryButton
import com.ghn.poker.core.ui.preview.PHONE_HEIGHT
import com.ghn.poker.core.ui.preview.PHONE_WIDTH
import com.ghn.poker.core.ui.preview.PreviewDevices
import com.ghn.poker.core.ui.preview.SurfacePreview
import com.ghn.poker.core.ui.theme.Dimens
import com.ghn.poker.feature.tracker.presentation.SessionEntryAction
import com.ghn.poker.feature.tracker.presentation.SessionEntryEffect
import com.ghn.poker.feature.tracker.presentation.SessionEntryState
import com.ghn.poker.feature.tracker.presentation.SessionEntryViewModel
import gizmopoker.core.core_resources.generated.resources.confirm
import gizmopoker.feature.feature_tracker.generated.resources.Res
import gizmopoker.feature.feature_tracker.generated.resources.create_session
import gizmopoker.feature.feature_tracker.generated.resources.create_session_date
import gizmopoker.feature.feature_tracker.generated.resources.create_session_end_amount
import gizmopoker.feature.feature_tracker.generated.resources.create_session_enter_amount
import gizmopoker.feature.feature_tracker.generated.resources.create_session_game_type
import gizmopoker.feature.feature_tracker.generated.resources.create_session_location_type
import gizmopoker.feature.feature_tracker.generated.resources.create_session_save
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import kotlin.time.Clock
import kotlin.time.Instant
import gizmopoker.core.core_resources.generated.resources.Res as CoreRes

@Composable
fun SessionEntryScreen(
    onBackClick: () -> Unit,
    viewModel: SessionEntryViewModel = koinInject()
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                SessionEntryEffect.OnSessionCreated -> onBackClick()
            }
        }
    }
    SessionEntryContent(state, onBackClick, viewModel::onDispatch)
}

@Composable
private fun SessionEntryContent(
    state: SessionEntryState,
    onBackClick: () -> Unit,
    onAction: (SessionEntryAction) -> Unit
) {
    // Retain intermediate input like "12." while the ViewModel holds the parsed amount.
    var startAmount by remember { mutableStateOf(state.startAmount?.toString().orEmpty()) }
    var endAmount by remember { mutableStateOf(state.endAmount?.toString().orEmpty()) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        SimpleDateRangePickerInDatePickerDialog(
            onDismiss = { showDatePicker = false },
            onDateSelected = { onAction(SessionEntryAction.UpdateDate(it)) }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier.fillMaxWidth(),
                title = {
                    Text(
                        text = stringResource(Res.string.create_session),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = Dimens.grid_2_5)
                .padding(bottom = Dimens.grid_2_5)
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.grid_3)
        ) {
            InputRow(stringResource(Res.string.create_session_date)) {
                ReadonlyTextField(
                    value = TextFieldValue(state.dateFormatted),
                    onValueChange = { },
                    onClick = { showDatePicker = true },
                    label = {
                    },
                    modifier = Modifier.width(200.dp)
                )
            }

            InputRow(stringResource(Res.string.create_session_enter_amount)) {
                TextEntryField(startAmount) { amount ->
                    onAction(SessionEntryAction.UpdateStartAmount(amount.toDoubleOrNull()))
                    startAmount = amount
                }
            }

            InputRow(stringResource(Res.string.create_session_end_amount)) {
                TextEntryField(endAmount) { amount ->
                    onAction(SessionEntryAction.UpdateEndAmount(amount.toDoubleOrNull()))
                    endAmount = amount
                }
            }

            InputRow(stringResource(Res.string.create_session_game_type)) {
                ExpandedDropDown(GameType.entries, state = state.gameType) {
                    onAction(SessionEntryAction.UpdateGameType(it))
                }
            }

            InputRow(stringResource(Res.string.create_session_location_type)) {
                ExpandedDropDown(Venue.entries, state.venue) {
                    onAction(SessionEntryAction.UpdateVenue(it))
                }
            }

            Spacer(Modifier.weight(1f))
            PrimaryButton(
                buttonText = stringResource(Res.string.create_session_save),
                isEnabled = !state.isCreatingSession,
                showLoading = state.isCreatingSession,
                onClick = { onAction(SessionEntryAction.SaveSession) }
            )
        }
    }
}

@Composable
private inline fun <T : Enum<T>> ExpandedDropDown(
    items: List<T>,
    state: T,
    crossinline onSelected: (T) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = isExpanded,
        onExpandedChange = { newValue -> isExpanded = newValue },
        modifier = Modifier.width(200.dp)
    ) {
        TextField(
            value = state.name,
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded)
            },
            colors = ExposedDropdownMenuDefaults.textFieldColors(),
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )

        ExposedDropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false },
        ) {
            items.forEach { selectionOption ->
                DropdownMenuItem(
                    text = { Text(selectionOption.toString(), color = Color.White) },
                    onClick = {
                        onSelected(selectionOption)
                        isExpanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

@Composable
private fun InputRow(
    label: String,
    content: @Composable () -> Unit
) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(label, Modifier.padding(end = Dimens.grid_1_5), style = MaterialTheme.typography.titleMedium)
        content()
    }
}

@Composable
private fun TextEntryField(
    value: String,
    onValueChange: (String) -> Unit
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .width(200.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium)
                    .background(Color(0xffF6F6F6), MaterialTheme.shapes.medium)
                    .padding(vertical = Dimens.grid_1_5, horizontal = Dimens.grid_2),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box {
                    innerTextField()
                }
            }
        }
    )
}

@Composable
private fun SimpleDateRangePickerInDatePickerDialog(
    onDismiss: () -> Unit,
    onDateSelected: (kotlin.time.Instant) -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = Clock.System.now().toEpochMilliseconds()
    )
    DatePickerDialog(
        shape = RoundedCornerShape(6.dp),
        onDismissRequest = onDismiss,
        confirmButton = {
            PrimaryButton(
                buttonText = stringResource(CoreRes.string.confirm),
                fillMaxWidth = false,
                onClick = {
                    datePickerState.selectedDateMillis?.let {
                        onDateSelected(Instant.fromEpochMilliseconds(it))
                    }
                    onDismiss()
                }
            )
        },
        colors = DatePickerDefaults.colors(
            containerColor = Color(0xFF1F222A)
        )
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
fun ReadonlyTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    label: @Composable () -> Unit
) {
    Box(contentAlignment = Alignment.CenterStart) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            leadingIcon = { Icon(Icons.Rounded.DateRange, null) },
            shape = MaterialTheme.shapes.medium,
            textStyle = MaterialTheme.typography.titleMedium
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .alpha(0f)
                .clickable(onClick = onClick),
        )
    }
}

private fun newSessionPreviewState() = SessionEntryState(date = Instant.parse("2026-07-18T00:00:00Z"))

private fun sampleSessionEntry() = newSessionPreviewState().copy(
    startAmount = 300.0,
    endAmount = 517.25,
    gameType = GameType.NO_LIMIT,
    venue = Venue.MAGIC_CITY
)

@Composable
private fun SessionEntryPreview(state: SessionEntryState) = SurfacePreview {
    SessionEntryContent(state, onBackClick = {}, onAction = {})
}

@Preview(name = "New session", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun EmptySessionPreview() = SessionEntryPreview(newSessionPreviewState())

@PreviewDevices
@Composable
private fun FilledSessionPreview() = SessionEntryPreview(sampleSessionEntry())

@Preview(name = "Saving", widthDp = PHONE_WIDTH, heightDp = PHONE_HEIGHT)
@Composable
private fun SavingSessionPreview() = SessionEntryPreview(sampleSessionEntry().copy(isCreatingSession = true))
