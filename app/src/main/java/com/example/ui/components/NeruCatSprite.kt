package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import com.example.R

/**
 * Renders the user's pixel-art cat mascot cleanly with nearest-neighbor scaling
 * so the retro pixel outlines stay razor sharp at every density.
 */
@Composable
fun NeruCatSprite(
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    val bitmap = ImageBitmap.imageResource(id = R.drawable.neru_cat)
    Image(
        bitmap = bitmap,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        filterQuality = FilterQuality.None,
        modifier = modifier,
    )
}
