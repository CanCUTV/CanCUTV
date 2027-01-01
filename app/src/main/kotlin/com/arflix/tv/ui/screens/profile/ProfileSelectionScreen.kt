```kotlin
package com.arflix.tv.ui.screens.profile

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.arflix.tv.R
import com.arflix.tv.data.model.KidsAgeLevel
import com.arflix.tv.data.model.Profile
import com.arflix.tv.ui.components.CloudEmailPasswordModal
import com.arflix.tv.ui.components.CloudPairModal
import com.arflix.tv.ui.components.ProfileAvatarVisual
import com.arflix.tv.ui.components.ProfilePictures
import com.arflix.tv.ui.components.Toast
import com.arflix.tv.ui.theme.ErrorRed
import com.arflix.tv.ui.theme.InterHeadingFontFamily
import com.arflix.tv.ui.theme.Motion
import com.arflix.tv.util.LocalDeviceType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs

/** As many profiles as can be added. Merging two devices can leave an account with more. */
internal const val MAX_PROFILES = 5

@Composable
fun ProfileSelectionScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onProfileSelected: (String) -> Unit,
    isCloudConnected: Boolean = false
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val actions = remember(viewModel) {
        ProfileSelectionActions(
            openProfile = viewModel::openProfile,
            openingFailed = viewModel::openingFailed,
            preloadForProfile = viewModel::preloadForProfile,
            showAddDialog = viewModel::showAddDialog,
            showEditDialog = viewModel::showEditDialog,
            toggleManageMode = viewModel::toggleManageMode,
            dismissToast = viewModel::dismissToast,
            confirmPin = viewModel::confirmPin,
            setNewPin = viewModel::setNewPin,
            hidePinDialog = viewModel::hidePinDialog,
            startPinRecovery = viewModel::startPinRecovery,
            startCloudAuth = viewModel::startCloudAuth,
            openCloudEmailPasswordDialog = viewModel::openCloudEmailPasswordDialog,
            cancelCloudAuth = viewModel::cancelCloudAuth,
            closeCloudEmailPasswordDialog = viewModel::closeCloudEmailPasswordDialog,
            completeCloudAuthWithEmailPassword = viewModel::completeCloudAuthWithEmailPassword,
            retryCloudRestore = viewModel::retryCloudRestore,
            editor = ProfileEditorActions(
                back = viewModel::editorBack,
                done = viewModel::editorDone,
                openPage = viewModel::openEditorPage,
                setName = viewModel::setNewProfileName,
                setLetterColor = viewModel::setSelectedColorIndex,
                setPicture = viewModel::setSelectedAvatarId,
                setPhoto = viewModel::setSelectedAvatarImage,
                setKidsLevel = viewModel::setKidsLevel,
                setPin = viewModel::showPinSetupDialog,
                removePin = viewModel::removeProfilePin,
                changeParentPin = viewModel::changeParentPin,
                delete = viewModel::deleteEditedProfile
            )
        )
    }
    ProfileSelectionContent(uiState, actions, onProfileSelected, isCloudConnected || uiState.isCloudConnected)
}

internal data class ProfileSelectionActions(
    val openProfile: (Profile) -> Unit = { _ -> },
    val openingFailed: () -> Unit = { },
    val preloadForProfile: (Profile) -> Unit = { _ -> },
    val showAddDialog: () -> Unit = { },
    val showEditDialog: (Profile) -> Unit = { _ -> },
    val toggleManageMode: () -> Unit = { },
    val dismissToast: () -> Unit = { },
    val confirmPin: (String) -> Unit = { _ -> },
    val setNewPin: (String) -> Unit = { _ -> },
    val hidePinDialog: () -> Unit = { },
    val startPinRecovery: (Boolean) -> Unit = { _ -> },
    val startCloudAuth: () -> Unit = { },
    val openCloudEmailPasswordDialog: () -> Unit = { },
    val cancelCloudAuth: () -> Unit = { },
    val closeCloudEmailPasswordDialog: () -> Unit = { },
    val completeCloudAuthWithEmailPassword: (String, String, Boolean) -> Unit = { _, _, _ -> },
    val retryCloudRestore: () -> Unit = { },
    val editor: ProfileEditorActions = ProfileEditorActions()
)

@Composable
internal fun ProfileSelectionContent(
    uiState: ProfileUiState,
    actions: ProfileSelectionActions,
    onProfileSelected: (String) -> Unit,
    isCloudConnected: Boolean = false,
) {
    val touch = LocalDeviceType.current.isTouchDevice()
    val motionOff = profileMotionOff()
    val density = LocalDensity.current
    val tiles = remember { mutableMapOf<String, LayoutCoordinates>() }
    val opening = uiState.selectingProfile != null

    // The remote's OK from the previous screen must not open a profile here.
    var ready by remember { mutableStateOf(touch) }
    LaunchedEffect(uiState.showAddDialog, uiState.editingProfile == null, uiState.showPinDialog) {
        if (touch) return@LaunchedEffect
        ready = false
        delay(300)
        ready = true
    }
    // Back is Done while managing; without this it would close the app.
    BackHandler(enabled = uiState.isManageMode && !opening) { actions.toggleManageMode() }
    fun ifReady(action: () -> Unit) {
        if (ready && !opening && !uiState.isSwitchingProfile) action()
    }

    // Null until the animation runs: OK alone must not make anything disappear yet.
    var run by remember { mutableStateOf<ChooseRun?>(null) }
    OpenChosenProfile(uiState, onProfileSelected, onFailed = { run = null; actions.openingFailed() }) { profile ->
        ChooseRun(
            profile = profile,
            from = tiles[profile.id]?.takeIf { it.isAttached }?.boundsInWindow()?.takeUnless { it.isEmpty },
            fromCorner = with(density) { TILE_CORNER.toPx() },
            calm = motionOff
        ).also { run = it }
    }

    // The light follows the focus on a TV. A phone has none, so it stays with who watched last.
    var litProfileId by remember { mutableStateOf<String?>(null) }
    var litAt by remember { mutableFloatStateOf(0.5f) }
    val lit = uiState.profiles.firstOrNull { it.id == (litProfileId ?: uiState.lastProfileId) } ?: uiState.profiles.firstOrNull()

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        val screenWidth = maxWidth
        if (lit != null && run == null) {
            ProfileGlow(ProfilePictures.glowOf(lit), x = if (touch) 0.5f else litAt, y = if (touch) 0.2f else 0.48f)
        }
        val entrance = remember { Animatable(if (motionOff) ENTRANCE_MS else 0f) }
        LaunchedEffect(uiState.isLoading) {
            if (!uiState.isLoading) entrance.animateTo(ENTRANCE_MS, tween(ENTRANCE_MS.toInt(), easing = LinearEasing))
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .then(if (touch) Modifier.verticalScroll(rememberScrollState()).padding(vertical = 32.dp) else Modifier)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_cancutv_logo),
                contentDescription = "CanCU TV",
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(if (touch) 56.dp else 48.dp).fadesAway(run)
            )
            Spacer(Modifier.height(if (touch) 28.dp else 30.dp))
            ProfileHeading(
                text = stringResource(if (uiState.isManageMode) R.string.manage_profiles else R.string.whos_watching),
                large = true,
                align = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).fadesAway(run)
            )
            Spacer(Modifier.height(if (touch) 32.dp else 18.dp))

            if (uiState.isLoading) {
                ProfilesLoading()
            } else {
                ProfileTiles(
                    uiState = uiState,
                    run = run,
                    screenWidth = screenWidth,
                    entrance = { entrance.value },
                    onPositioned = { id, at -> tiles[id] = at },
                    onFocus = { profile ->
                        litProfileId = profile.id
                        tiles[profile.id]?.takeIf { it.isAttached }?.let { tile ->
                            litAt = tile.boundsInWindow().center.x / with(density) { screenWidth.toPx() }
                        }
                        actions.preloadForProfile(profile)
                    },
                    onOpen = { profile ->
                        ifReady { if (uiState.isManageMode) actions.showEditDialog(profile) else actions.openProfile(profile) }
                    },
                    onAdd = { ifReady(actions.showAddDialog) }
                )
            }

            Spacer(Modifier.height(if (touch) 36.dp else 16.dp))
            ProfileButton(
                text = stringResource(if (uiState.isManageMode) R.string.done else R.string.manage_profiles),
                onClick = { ifReady(actions.toggleManageMode) },
                modifier = Modifier.fadesAway(run)
            )
            CloudActions(uiState, isCloudConnected, Modifier.fadesAway(run), actions, ::ifReady)
        }

        ProfileDialogs(uiState, actions)

        Toast(
            message = uiState.toastMessage ?: "",
            // At the top: the buttons are at the bottom.
            alignment = Alignment.TopCenter,
            type = uiState.toastType,
            isVisible = uiState.showToast,
            onDismiss = actions.dismissToast
        )
    }
}

private val TILE_CORNER = 22.dp
private const val ENTRANCE_MS = 760f

/** Everything around the chosen picture leaves the stage. */
private fun Modifier.fadesAway(run: ChooseRun?): Modifier = if (run == null) this else graphicsLayer {
    alpha = 1f - easeOut(part(run.time.value, 40f, 220f))
}

/** Plays the choose animation for the profile that is being opened, then goes to Home. */
@Composable
private fun OpenChosenProfile(
    uiState: ProfileUiState,
    onProfileSelected: (String) -> Unit,
    onFailed: () -> Unit,
    createRun: (Profile) -> ChooseRun
) {
    val state by rememberUpdatedState(uiState)
    val open by rememberUpdatedState(onProfileSelected)
    val failed by rememberUpdatedState(onFailed)
    val profile = uiState.selectingProfile
    LaunchedEffect(profile?.id) {
        if (profile == null) return@LaunchedEffect
        val run = createRun(profile)
        ProfileChoose.start(run)
        delay(run.arriveMs.toLong())
        // The ring keeps turning while the profile's own data is loaded.
        val opened = withTimeoutOrNull(OPEN_TIMEOUT_MS) { snapshotFlow { state.canFinishSelection(profile.id) }.first { it } }
        if (opened == null) {
            ProfileChoose.cancel()
            failed()
        } else {
            run.entered = true
            open(profile.id)
        }
    }
}

private const val OPEN_TIMEOUT_MS = 15_000L

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ProfilesLoading() {
    Box(Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.loading_profile),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.72f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ProfileTiles(
    uiState: ProfileUiState,
    run: ChooseRun?,
    screenWidth: Dp,
    entrance: () -> Float,
    onPositioned: (String, LayoutCoordinates) -> Unit,
    onFocus: (Profile) -> Unit,
    onOpen: (Profile) -> Unit,
    onAdd: () -> Unit
) {
    val touch = LocalDeviceType.current.isTouchDevice()
    val profiles = uiState.profiles
    val slots = profiles.size + if (profiles.size < MAX_PROFILES) 1 else 0
    val chosen = profiles.indexOfFirst { it.id == uiState.selectingProfile?.id }

    // One per profile, however many there are.
    val requesters = remember { mutableMapOf<String, FocusRequester>() }
    var focusedId by remember { mutableStateOf<String?>(null) }
    fun requester(id: String) = requesters.getOrPut(id) { FocusRequester() }
    LaunchedEffect(profiles.map { it.id }, uiState.createdProfileId) {
        if (touch) return@LaunchedEffect
        val ids = profiles.map { it.id }
        val target = when {
            // A new profile, or the first moment: on the one that was used last.
            uiState.createdProfileId in ids && focusedId != uiState.createdProfileId -> uiState.createdProfileId
            focusedId in ids -> return@LaunchedEffect
            else -> listOf(uiState.lastProfileId, uiState.activeProfile?.id).firstOrNull { it in ids } ?: ids.firstOrNull()
        } ?: ADD_KEY
        repeat(3) {
            delay(60)
            if (runCatching { requester(target).requestFocus() }.isSuccess) return@LaunchedEffect
        }
    }

    // By profile, not by place: a new profile takes the place of the Add tile, but not its focus.
    @Composable
    fun tile(index: Int, size: Dp) = key(profiles.getOrNull(index)?.id ?: ADD_KEY) {
        val profile = profiles.getOrNull(index)
        ProfileTile(
            profile = profile,
            size = size,
            index = index,
            chosen = chosen,
            run = run,
            isManageMode = uiState.isManageMode,
            entrance = entrance,
            onPositioned = { if (profile != null) onPositioned(profile.id, it) },
            onFocus = {
                focusedId = profile?.id ?: ADD_KEY
                if (profile != null) onFocus(profile)
            },
            onClick = { if (profile != null) onOpen(profile) else onAdd() },
            focusRequester = requester(profile?.id ?: ADD_KEY)
        )
    }

    if (touch) {
        val landscape = LocalConfiguration.current.let { it.screenWidthDp > it.screenHeightDp }
        val columns = if (landscape) 5 else if (screenWidth >= 600.dp) 3 else 2
        val size = ((screenWidth - 64.dp - 24.dp * (columns - 1)) / columns).coerceIn(84.dp, 138.dp)
        Column(verticalArrangement = Arrangement.spacedBy(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            (0 until slots).chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) { row.forEach { tile(it, size) } }
            }
        }
    } else {
        val size = ((screenWidth - 96.dp - TV_GAP * 4) / 5).coerceAtMost(140.dp)
        // Scrolls by itself to the focused tile when there are more than fit. The padding leaves room
        // for the focused tile, which is larger and has a ring.
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 48.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(TV_GAP),
            verticalAlignment = Alignment.Top
        ) { repeat(slots) { tile(it, size) } }
    }
}

private const val ADD_KEY = "add"
private val TV_GAP = 28.dp

/** A profile, or with [profile] null the tile that adds one. */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ProfileTile(
    profile: Profile?,
    size: Dp,
    index: Int,
    chosen: Int,
    run: ChooseRun?,
    isManageMode: Boolean,
    entrance: () -> Float,
    onPositioned: (LayoutCoordinates) -> Unit,
    onFocus: () -> Unit,
    onClick: () -> Unit,
    focusRequester: FocusRequester
) {
    val touch = LocalDeviceType.current.isTouchDevice()
    val label = profile?.name ?: stringResource(R.string.add_profile)
    var hasFocus by remember { mutableStateOf(false) }
    val focused = hasFocus && !touch
    val focus = animateFloatAsState(if (focused) 1f else 0f, Motion.enter(Motion.STANDARD), label = "profile_tile")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(size)
            .graphicsLayer {
                val arrived = easeOut(part(entrance(), 100f + index * 55f, 380f))
                translationY = (1f - arrived) * 25.dp.toPx()
                alpha = arrived * if (touch) 1f else mix(0.66f, 1f, focus.value)
                if (chosen >= 0 && run != null) {
  
