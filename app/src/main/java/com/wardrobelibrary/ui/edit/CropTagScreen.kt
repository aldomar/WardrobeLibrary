package com.wardrobelibrary.ui.edit

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wardrobelibrary.R
import com.wardrobelibrary.photo.CropBox
import com.wardrobelibrary.photo.CropMath
import com.wardrobelibrary.ui.common.AppIcon
import kotlinx.coroutines.CancellationException
import java.io.File
import kotlin.math.max

/**
 * Crop the tag: a box to drag (or two corners to tap) around the tag, and turn buttons until its text reads left to
 * right. Opens by itself after every new tag photo; Read tag reads only what's in the box, enlarged.
 *
 * [onDone] gets the box and the quarter turns (right +1, left −1); "Use whole photo" sends [CropBox.WHOLE] with the
 * turns. [onCancel] (also Back) keeps the photo the form had. The box, turns and first tapped corner survive Android
 * closing the app.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CropTagScreen(
    source: File,
    what: String,
    loadPreview: suspend (File, Int) -> Bitmap,
    onDone: (CropBox, Int) -> Unit,
    onCancel: () -> Unit,
) {
    var box by rememberSaveable(source.path, stateSaver = BoxSaver) { mutableStateOf(CropMath.START) }
    var turns by rememberSaveable(source.path) { mutableIntStateOf(0) }
    var firstCorner by rememberSaveable(source.path) { mutableStateOf<List<Float>?>(null) }
    // Said by TalkBack and shown under the photo: what the last action did.
    var status by rememberSaveable(source.path) { mutableStateOf("") }

    // The photo, decoded at about half the screen's size (light on the phone), upright by its camera note.
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val longSide = with(density) { max(configuration.screenWidthDp, configuration.screenHeightDp).dp.roundToPx() } / 2
    val preview by produceState<PreviewState>(PreviewState.Loading, source) {
        value = try {
            PreviewState.Ready(loadPreview(source, longSide))
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            PreviewState.Failed
        }
    }

    fun turn(right: Boolean) {
        turns += if (right) 1 else -1
        box = if (right) CropMath.turnRight(box) else CropMath.turnLeft(box)
        firstCorner = null
        status = if (right) "Turned right" else "Turned left"
    }

    fun tap(x: Float, y: Float) {
        val first = firstCorner
        if (first == null) {
            firstCorner = listOf(x, y)
            status = "First corner set. Now tap the opposite corner of the tag."
        } else {
            box = CropMath.fromCorners(first[0], first[1], x, y)
            firstCorner = null
            status = CropMath.describe(box)
        }
    }

    Dialog(onDismissRequest = onCancel, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                // At large font sizes the words take more room: the page scrolls and the photo keeps a useful size.
                val photoHeight = max(maxHeight.value * 0.6f, 240f).dp
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    TopAppBar(
                        title = { Text("Crop the tag") },
                        navigationIcon = { IconButton(onClick = onCancel) { AppIcon(R.drawable.ic_close, "Cancel") } },
                    )
                    Text(
                        "Drag the corners of the box around the tag, or tap two opposite corners. " +
                            "Turn the photo until the text reads left to right.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    Box(
                        Modifier.fillMaxWidth().height(photoHeight).padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        when (val state = preview) {
                            PreviewState.Loading -> CircularProgressIndicator()
                            PreviewState.Failed -> Text(
                                "Couldn't open this photo. Tap Cancel and try again.",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            is PreviewState.Ready -> CropArea(
                                upright = state.bitmap,
                                turns = turns,
                                box = box,
                                firstCorner = firstCorner,
                                what = what,
                                onBox = { box = it },
                                onTap = ::tap,
                                onStatus = { status = it },
                            )
                        }
                    }
                    Text(
                        status,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        val ready = preview is PreviewState.Ready
                        OutlinedButton(onClick = { turn(right = false) }, enabled = ready) { Text("Turn left") }
                        OutlinedButton(onClick = { turn(right = true) }, enabled = ready) { Text("Turn right") }
                        TextButton(onClick = { onDone(CropBox.WHOLE, turns) }, enabled = ready) { Text("Use whole photo") }
                        Button(onClick = { onDone(box, turns) }, enabled = ready) { Text("Done") }
                    }
                }
            }
        }
    }
}

private sealed interface PreviewState {
    data object Loading : PreviewState
    data object Failed : PreviewState
    class Ready(val bitmap: Bitmap) : PreviewState
}

private val BoxSaver = Saver<CropBox, List<Float>>(
    save = { it.toList() },
    restore = { CropBox.fromList(it) },
)

/**
 * The photo, turned, with the box drawn on it: the rest of the photo dimmed, a black-and-white border (visible on
 * light and dark tags) and round handles at the corners. Touch: drag a corner (48 dp around it) to resize, drag
 * inside to move, tap to set a corner. TalkBack: the box is described in words and has move and size actions.
 */
@Composable
private fun CropArea(
    upright: Bitmap,
    turns: Int,
    box: CropBox,
    firstCorner: List<Float>?,
    what: String,
    onBox: (CropBox) -> Unit,
    onTap: (Float, Float) -> Unit,
    onStatus: (String) -> Unit,
) {
    val quarter = CropMath.quarterTurns(turns)
    val shown = remember(upright, quarter) { turned(upright, quarter * 90).asImageBitmap() }
    val density = LocalDensity.current
    val reach = with(density) { 24.dp.toPx() }
    val handle = with(density) { 10.dp.toPx() }
    // Read inside the gesture code, which keeps running while the box changes.
    val currentBox by rememberUpdatedState(box)

    BoxWithConstraints(contentAlignment = Alignment.Center) {
        val aspect = shown.width.toFloat() / shown.height
        val (width, height) = fit(maxWidth, maxHeight, aspect)

        fun act(label: String, change: (CropBox) -> CropBox) = CustomAccessibilityAction(label) {
            val next = change(currentBox)
            onBox(next)
            onStatus(CropMath.describe(next))
            true
        }

        Box(
            Modifier
                .size(width, height)
                .clearAndSetSemantics {
                    contentDescription = "Photo of the $what. ${CropMath.describe(box)}"
                    customActions = listOf(
                        act("Move box up") { CropMath.move(it, 0f, -CropMath.STEP) },
                        act("Move box down") { CropMath.move(it, 0f, CropMath.STEP) },
                        act("Move box left") { CropMath.move(it, -CropMath.STEP, 0f) },
                        act("Move box right") { CropMath.move(it, CropMath.STEP, 0f) },
                        act("Make box bigger") { CropMath.resize(it, CropMath.STEP) },
                        act("Make box smaller") { CropMath.resize(it, -CropMath.STEP) },
                    )
                }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val startBox = currentBox
                        val x = down.position.x / w
                        val y = down.position.y / h
                        val corner = CropMath.cornerAt(startBox, x, y, w, h, reach)
                        val grab = corner != null || CropMath.contains(startBox, x, y)
                        // Only a drag that grabs the box is taken here; others are left to scroll the page.
                        val dragStart = awaitTouchSlopOrCancellation(down.id) { change, _ -> if (grab) change.consume() }
                        if (dragStart == null) {
                            val up = currentEvent.changes.firstOrNull { it.id == down.id }
                            if (up != null && up.changedToUp() && !up.isConsumed) onTap(x.coerceIn(0f, 1f), y.coerceIn(0f, 1f))
                            return@awaitEachGesture
                        }
                        if (!grab) return@awaitEachGesture
                        var moving = startBox
                        drag(dragStart.id) { change ->
                            val delta = change.positionChange()
                            val dx = delta.x / w
                            val dy = delta.y / h
                            moving = if (corner != null) {
                                CropMath.moveCorner(moving, corner, dx, dy)
                            } else {
                                CropMath.move(moving, dx, dy)
                            }
                            onBox(moving)
                            change.consume()
                        }
                        onStatus(CropMath.describe(moving))
                    }
                },
        ) {
            Image(shown, contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
            Canvas(Modifier.fillMaxSize()) {
                drawBox(box, handle)
                firstCorner?.let { drawCornerMark(Offset(it[0] * size.width, it[1] * size.height), handle) }
            }
        }
    }
}

/** The largest [aspect]-shaped size that fits in [maxWidth] × [maxHeight]. */
private fun fit(maxWidth: Dp, maxHeight: Dp, aspect: Float): Pair<Dp, Dp> =
    if (maxWidth.value / maxHeight.value > aspect) {
        (maxHeight.value * aspect).dp to maxHeight
    } else {
        maxWidth to (maxWidth.value / aspect).dp
    }

private fun DrawScope.drawBox(box: CropBox, handle: Float) {
    val left = box.left * size.width
    val top = box.top * size.height
    val right = box.right * size.width
    val bottom = box.bottom * size.height
    val dim = Color.Black.copy(alpha = 0.55f)
    drawRect(dim, Offset.Zero, Size(size.width, top))
    drawRect(dim, Offset(0f, bottom), Size(size.width, size.height - bottom))
    drawRect(dim, Offset(0f, top), Size(left, bottom - top))
    drawRect(dim, Offset(right, top), Size(size.width - right, bottom - top))
    val line = 2.dp.toPx()
    drawRect(Color.Black, Offset(left, top), Size(right - left, bottom - top), style = Stroke(line * 2))
    drawRect(Color.White, Offset(left, top), Size(right - left, bottom - top), style = Stroke(line))
    for (corner in listOf(Offset(left, top), Offset(right, top), Offset(left, bottom), Offset(right, bottom))) {
        drawCircle(Color.Black, handle + line, corner)
        drawCircle(Color.White, handle, corner)
    }
}

/** The first of two tapped corners: a ring, so it doesn't look like a box handle. */
private fun DrawScope.drawCornerMark(at: Offset, handle: Float) {
    val line = 2.dp.toPx()
    drawCircle(Color.Black, handle + line, at, style = Stroke(line * 3))
    drawCircle(Color.White, handle + line, at, style = Stroke(line))
}

/** [bitmap] turned [degrees] clockwise (a new copy), or itself when not turned. */
private fun turned(bitmap: Bitmap, degrees: Int): Bitmap {
    if (degrees == 0) return bitmap
    val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}
