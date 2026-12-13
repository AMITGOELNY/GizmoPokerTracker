package com.ghn.poker.feature.tracker.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ghn.gizmodb.common.models.Venue
import com.ghn.poker.core.ui.components.GizmoLoadingIndicator
import com.ghn.poker.core.ui.preview.SurfacePreview
import com.ghn.poker.feature.tracker.domain.model.SessionData
import com.ghn.poker.feature.tracker.presentation.LoadableDataState
import com.ghn.poker.feature.tracker.presentation.SessionListAction
import com.ghn.poker.feature.tracker.presentation.SessionListViewModel
import gizmopoker.core.core_resources.generated.resources.app_name
import gizmopoker.core.core_resources.generated.resources.connection_issue
import gizmopoker.core.core_resources.generated.resources.try_again
import gizmopoker.core.core_resources.generated.resources.velvet_felt
import gizmopoker.core.core_resources.generated.resources.velvet_wordmark
import gizmopoker.feature.feature_tracker.generated.resources.*
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import gizmopoker.core.core_resources.generated.resources.Res as CoreRes

internal val Gold = Color(0xFFF4D497)
internal val Ivory = Color(0xFFFFF5DF)
internal val Mist = Color(0xFFB2C7BF)
internal val Inkwell = Color(0xFF071B19)
internal val Hairline = Color(0x20F4D497)

@Composable
fun TrackerLandingPage(
    viewModel: SessionListViewModel = koinInject<SessionListViewModel>(),
    onCreateSessionClick: () -> Unit,
) {
    val state = viewModel.state.collectAsState().value
    TrackerLandingPageContent(
        sessionsState = state.sessions,
        onCreateSessionClick = onCreateSessionClick,
        onRetry = { viewModel.onDispatch(SessionListAction.Retry) }
    )
}

@Composable
internal fun TrackerLandingPageContent(
    sessionsState: LoadableDataState<List<SessionData>>,
    onCreateSessionClick: () -> Unit,
    onRetry: () -> Unit,
) {
    val sessions = sessionsState.dataOrNull.orEmpty()
    val firstVisit = sessions.isEmpty() && (sessionsState.isLoaded || sessionsState == LoadableDataState.Empty)
    val felt = imageResource(CoreRes.drawable.velvet_felt)
    Box(
        Modifier.fillMaxSize().drawWithCache {
            val glow = Brush.radialGradient(
                listOf(Color(0xFF10604C), Color(0xFF073E34), Color(0xFF032622), Color(0xFF021413)),
                center = Offset(size.width * .47f, if (firstVisit) size.height * .34f else 0f),
                radius = 580.dp.toPx()
            )
            val grain = ShaderBrush(ImageShader(felt, TileMode.Repeated, TileMode.Repeated))
            onDrawBehind {
                drawRect(glow)
                drawRect(grain, alpha = .048f)
            }
        },
        contentAlignment = Alignment.TopCenter
    ) {
        Column(Modifier.widthIn(max = 680.dp).fillMaxSize().statusBarsPadding().displayCutoutPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 12.dp),
                horizontalArrangement = if (firstVisit) Arrangement.Center else Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(CoreRes.drawable.velvet_wordmark),
                    stringResource(CoreRes.string.app_name),
                    Modifier.width(if (firstVisit) 132.dp else 100.dp).aspectRatio(2.54f)
                )
                if (!firstVisit) {
                    HomeButton(stringResource(Res.string.log_session), onCreateSessionClick)
                }
            }
            when {
                sessionsState.isLoading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    GizmoLoadingIndicator()
                }

                firstVisit || sessionsState == LoadableDataState.Error -> BoxWithConstraints {
                    WelcomeMessage(
                        isError = !firstVisit,
                        artModifier = Modifier.widthIn(max = (maxHeight * .58f).coerceIn(210.dp, 460.dp)),
                        onClick = if (firstVisit) onCreateSessionClick else onRetry
                    )
                }

                else -> SessionDashboard(sessions)
            }
        }
    }
}

@Composable
private fun WelcomeMessage(isError: Boolean, artModifier: Modifier, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 42.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OpeningHand(artModifier)
        Text(
            stringResource(if (isError) CoreRes.string.connection_issue else Res.string.take_a_seat),
            modifier = Modifier.padding(horizontal = 20.dp),
            fontFamily = FontFamily.Serif,
            fontSize = if (isError) 32.sp else 40.sp,
            lineHeight = 46.sp,
            color = Ivory,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(if (isError) Res.string.unable_load_sessions else Res.string.first_session_hint),
            modifier = Modifier.widthIn(max = 336.dp).padding(horizontal = 28.dp, vertical = 14.dp),
            fontSize = 17.sp,
            lineHeight = 24.sp,
            color = Mist,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        HomeButton(
            stringResource(if (isError) CoreRes.string.try_again else Res.string.log_first),
            onClick,
            Modifier.padding(horizontal = 32.dp).widthIn(max = 330.dp).fillMaxWidth().heightIn(min = 56.dp),
            addIcon = !isError
        )
    }
}

@Composable
private fun HomeButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, addIcon: Boolean = true) {
    val shape = RoundedCornerShape(16.dp)
    val fill = Brush.linearGradient(listOf(Color(0xFFE4B56E), Color(0xFFFFE4AD), Color(0xFFE6B979)))
    Button(
        onClick = onClick,
        shape = shape,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color(0xFF241E14)),
        modifier = modifier.background(fill, shape),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (addIcon) {
            Icon(Icons.Default.Add, null, Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold, autoSize = TextAutoSize.StepBased(11.sp, 16.sp), maxLines = 1)
    }
}

@Preview
@Composable
private fun DashboardPreview() = SurfacePreview {
    val today = Clock.System.now()
    val sessions = listOf(210, -90, 125, -175, 220, 80).mapIndexed { index, profit ->
        SessionData(today - index.days, "300", (300 + profit).toString(), Venue.MAGIC_CITY)
    }
    TrackerLandingPageContent(LoadableDataState.Loaded(sessions), {}, {})
}

@Preview
@Composable
private fun WelcomePreview() = SurfacePreview {
    TrackerLandingPageContent(LoadableDataState.Empty, {}, {})
}
