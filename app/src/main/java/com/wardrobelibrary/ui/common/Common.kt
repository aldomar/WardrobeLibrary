package com.wardrobelibrary.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.wardrobelibrary.model.ColorPalette
import java.io.File

/**
 * An item or tag photo from the app's photos folder, or a plain "No photo" box when there is none.
 * [contentDescription] is what TalkBack reads ("Photo of Blue linen shirt"); pass null only when the same
 * words are already read out next to it (e.g. a closet card, which reads the item's name).
 */
@Composable
fun ItemPhoto(
    file: File?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    if (file == null) {
        // The visible words "No photo" are what TalkBack reads here.
        Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
            Text(
                "No photo",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )
        }
    } else {
        AsyncImage(
            model = file,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
        )
    }
}

/**
 * A small round swatch for a palette color. Always shown next to the color's name, never alone.
 * Colors the user typed in themselves have no swatch.
 */
@Composable
fun ColorSwatch(colorName: String, modifier: Modifier = Modifier, size: Dp = 18.dp) {
    val named = ColorPalette.find(colorName) ?: return
    val brush = named.argb?.let { Brush.linearGradient(listOf(Color(it), Color(it))) }
        ?: Brush.sweepGradient(listOf(Color.Red, Color.Yellow, Color.Green, Color.Blue, Color.Magenta, Color.Red))
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(brush)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
    )
}

/** One of the app's icons from `res/drawable`. [contentDescription] null = decorative (the words are shown beside it). */
@Composable
fun AppIcon(@DrawableRes id: Int, contentDescription: String?, modifier: Modifier = Modifier) {
    Icon(painterResource(id), contentDescription = contentDescription, modifier = modifier)
}
