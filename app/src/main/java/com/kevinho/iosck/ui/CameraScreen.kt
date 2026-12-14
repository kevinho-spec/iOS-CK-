package com.kevinho.iosck.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kevinho.iosck.camera.CameraPreview
import com.kevinho.iosck.permissions.CameraPermission
import com.kevinho.iosck.ui.model.CaptureMode

private val Accent = Color(0xFFE8D64F)
private val SoftWhite = Color(0xFFF5F4F0)
private val Muted = Color(0xFFA7A6A3)

@Composable
fun CameraScreen() {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(CameraPermission.isGranted(context)) }
    var permissionRejected by remember { mutableStateOf(false) }
    var settingsExpanded by remember { mutableStateOf(false) }
    var gridEnabled by remember { mutableStateOf(true) }
    var useFrontCamera by remember { mutableStateOf(false) }
    var selectedMode by remember { mutableStateOf(CaptureMode.PHOTO) }
    var zoom by remember { mutableStateOf("2×") }
    var cameraError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        permissionRejected = !granted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission && !permissionRejected) permissionLauncher.launch(CameraPermission.permission)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CameraTopBar(onUnsupported = { message -> context.showLater(message) })

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF101010)),
            ) {
                if (hasPermission) {
                    CameraPreview(
                        modifier = Modifier.fillMaxSize(),
                        hasPermission = true,
                        useFrontCamera = useFrontCamera,
                        onCameraError = { cameraError = it },
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color(0xFF222222), Color(0xFF080808)))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Camera access", color = SoftWhite, fontSize = 19.sp, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Allow camera access to start the live viewfinder.",
                                color = Muted,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 38.dp),
                            )
                            Spacer(Modifier.height(18.dp))
                            Text(
                                "ALLOW CAMERA",
                                color = Accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(1.dp, Accent.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                                    .clickable { permissionLauncher.launch(CameraPermission.permission) }
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                            )
                        }
                    }
                }

                if (gridEnabled) CompositionGrid(Modifier.fillMaxSize())

                if (cameraError != null && hasPermission) {
                    Text(
                        text = cameraError.orEmpty(),
                        color = SoftWhite,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(18.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xAA101010))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }

                ZoomSelector(
                    selected = zoom,
                    onSelect = { zoom = it },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp),
                    onUnsupported = { context.showLater("Zoom control will be connected to Camera2 in a later phase.") },
                )
            }

            CameraControls(
                selectedMode = selectedMode,
                onModeSelected = { selectedMode = it },
                onShutter = { context.showLater("Photo and video capture are planned for the next development phase.") },
                onGallery = { context.showLater("Gallery is not part of this foundation build yet.") },
                onEffects = { context.showLater("Image styles are not implemented yet.") },
                onSettings = { settingsExpanded = !settingsExpanded },
                onSwitchCamera = { useFrontCamera = !useFrontCamera },
            )
        }

        if (settingsExpanded) {
            SettingsPanel(
                gridEnabled = gridEnabled,
                onGridToggle = { gridEnabled = !gridEnabled },
                onDismiss = { settingsExpanded = false },
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxHeight(0.66f),
                onUnsupported = { context.showLater("This camera control is prepared in the interface but not wired to Camera2 yet.") },
            )
        }
    }
}

@Composable
private fun CameraTopBar(onUnsupported: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(136.dp)
            .background(Color.Black)
            .padding(horizontal = 28.dp)
            .padding(top = 54.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onUnsupported("HEIF output is not wired up yet.") }) {
            Text("HEIF", color = SoftWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("24", color = Muted, fontSize = 10.sp)
        }
        Spacer(Modifier.width(18.dp))
        TopGlyph(CameraGlyphName.FLASH_AUTO, "Flash", onUnsupported)
        Spacer(Modifier.width(18.dp))
        TopGlyph(CameraGlyphName.LIVE_AUTO, "Live", onUnsupported)
        Spacer(Modifier.width(18.dp))
        TopGlyph(CameraGlyphName.NIGHT, "Night", onUnsupported)
    }
}

@Composable
private fun TopGlyph(glyph: CameraGlyphName, feature: String, onUnsupported: (String) -> Unit) {
    Box(
        modifier = Modifier.size(21.dp).clickable {
            onUnsupported("$feature controls are not implemented in this foundation build.")
        },
        contentAlignment = Alignment.Center,
    ) {
        CameraGlyph(glyph, SoftWhite, Modifier.fillMaxSize())
    }
}

@Composable
private fun CompositionGrid(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 1.dp.toPx()
        for (fraction in listOf(1f / 3f, 2f / 3f)) {
            drawLine(Color.White.copy(alpha = 0.23f), androidx.compose.ui.geometry.Offset(size.width * fraction, 0f), androidx.compose.ui.geometry.Offset(size.width * fraction, size.height), stroke)
            drawLine(Color.White.copy(alpha = 0.23f), androidx.compose.ui.geometry.Offset(0f, size.height * fraction), androidx.compose.ui.geometry.Offset(size.width, size.height * fraction), stroke)
        }
    }
}

@Composable
private fun ZoomSelector(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    onUnsupported: () -> Unit,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0x77202020))
            .padding(horizontal = 5.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        listOf("0.5×", "1×", "2×", "5×").forEach { item ->
            val active = item == selected
            Box(
                modifier = Modifier
                    .size(if (active) 38.dp else 32.dp)
                    .clip(CircleShape)
                    .background(if (active) Color(0xDD292820) else Color.Transparent)
                    .clickable {
                        onSelect(item)
                        onUnsupported()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(item, color = if (active) Accent else SoftWhite, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun CameraControls(
    selectedMode: CaptureMode,
    onModeSelected: (CaptureMode) -> Unit,
    onShutter: () -> Unit,
    onGallery: () -> Unit,
    onEffects: () -> Unit,
    onSettings: () -> Unit,
    onSwitchCamera: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(224.dp)
            .background(Color.Black)
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(120.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            RoundControl(glyph = CameraGlyphName.EFFECTS, onClick = onEffects)
            ShutterButton(onClick = onShutter)
            RoundControl(glyph = CameraGlyphName.MORE, onClick = onSettings)
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(78.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            GalleryPreview(onClick = onGallery)
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF171717))
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf(CaptureMode.VIDEO, CaptureMode.PHOTO, CaptureMode.SIRI).forEach { mode ->
                    val isSelected = mode == selectedMode
                    Text(
                        text = mode.label,
                        color = if (isSelected) Accent else Color(0xFFCBCBCB),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) Color(0xFF34332B) else Color.Transparent)
                            .clickable { onModeSelected(mode) }
                            .padding(horizontal = 13.dp, vertical = 13.dp),
                    )
                }
            }
            RoundControl(glyph = CameraGlyphName.FLIP, onClick = onSwitchCamera)
        }
    }
}

@Composable
private fun RoundControl(glyph: CameraGlyphName, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(54.dp).clip(CircleShape).background(Color(0xFF171717)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        CameraGlyph(glyph, SoftWhite, Modifier.size(24.dp))
    }
}

@Composable
private fun ShutterButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(82.dp)
            .clip(CircleShape)
            .border(3.dp, Color(0xFF66666A), CircleShape)
            .padding(5.dp)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClick = onClick),
    )
}

@Composable
private fun GalleryPreview(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color(0xFF92B2A6), Color(0xFF252F42), Color(0xFFDAC69D))))
            .border(2.dp, Color(0xFF555555), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        GalleryThumbnail(Modifier.fillMaxSize())
    }
}

private data class SettingItem(val title: String, val glyph: CameraGlyphName?)

private val settingRows = listOf(
    listOf(SettingItem("FLASH", CameraGlyphName.FLASH_AUTO), SettingItem("DEPTH", CameraGlyphName.DEPTH), SettingItem("LIVE", CameraGlyphName.LIVE_AUTO)),
    listOf(SettingItem("TIMER", CameraGlyphName.TIMER), SettingItem("EXPOSURE", CameraGlyphName.EXPOSURE), SettingItem("STYLES", CameraGlyphName.STYLES)),
    listOf(SettingItem("ASPECT", CameraGlyphName.ASPECT), SettingItem("NIGHT MODE", CameraGlyphName.NIGHT), SettingItem("GRID", CameraGlyphName.GRID)),
    listOf(SettingItem("LEVEL", CameraGlyphName.LEVEL), SettingItem("FORMAT", null)),
)

@Composable
private fun SettingsPanel(
    gridEnabled: Boolean,
    onGridToggle: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onUnsupported: (String) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
            .background(Color(0xB81D1D1F))
            .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        Box(
            Modifier.fillMaxWidth().height(20.dp).clickable(onClick = onDismiss),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(Modifier.width(38.dp).height(4.dp).clip(CircleShape).background(Color(0xFF69696A)))
        }
        settingRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                row.forEach { item ->
                    SettingButton(
                        item = item,
                        selected = (item.title == "GRID" && gridEnabled) || item.title == "LEVEL",
                        onClick = {
                            if (item.title == "GRID") onGridToggle()
                            else onUnsupported("${item.title.lowercase().replaceFirstChar { it.uppercase() }} is an interface placeholder and is not connected to camera controls yet.")
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (row.size < 3) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SettingButton(item: SettingItem, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clickable(onClick = onClick).padding(vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .background(Color(0xFF111112))
                .then(if (selected) Modifier.border(1.dp, Accent.copy(alpha = 0.7f), CircleShape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            if (item.title == "FORMAT") {
                Text(
                    text = "HEIF\n24",
                    color = SoftWhite,
                    fontSize = 13.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            } else {
                CameraGlyph(
                    name = requireNotNull(item.glyph),
                    tint = if (selected) Accent else SoftWhite,
                    modifier = Modifier.size(if (item.title == "LEVEL") 38.dp else 32.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            item.title,
            color = if (selected) Accent else SoftWhite,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.5.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

private fun android.content.Context.showLater(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
