package com.jaafarlock.app.ui.components

import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaafarlock.app.ui.theme.LocalJaafarColors

private object AppIconCache {
    val cache = LruCache<String, ImageBitmap>(120)

    fun load(pm: PackageManager, pkg: String): ImageBitmap? {
        cache.get(pkg)?.let { return it }
        return runCatching {
            val drawable = pm.getApplicationIcon(pkg)
            val bmp = drawableToBitmap(drawable, 128)
            val img = bmp.asImageBitmap()
            cache.put(pkg, img)
            img
        }.getOrNull()
    }

    private fun drawableToBitmap(drawable: Drawable, size: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, size, size, true)
        }
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, size, size)
        drawable.draw(canvas)
        return bitmap
    }
}

/**
 * Renders the genuine installed app icon inside a crisp Apple-style squircle frame
 * with a subtle top glass specular edge.
 */
@Composable
fun RealAppIcon(
    packageName: String,
    appName: String,
    size: Dp = 46.dp,
    cornerRadius: Dp = 13.dp
) {
    val ctx = LocalContext.current
    val c = LocalJaafarColors.current
    val bitmap = remember(packageName) { AppIconCache.load(ctx.packageManager, packageName) }
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(listOf(c.accent.copy(alpha = 0.38f), c.accent2.copy(alpha = 0.28f)))
            )
            .border(0.8.dp, Color.White.copy(alpha = if (c.isDark) 0.18f else 0.65f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = appName,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = appName.take(2).uppercase(),
                color = c.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
