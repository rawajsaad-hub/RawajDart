package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.data.curriculum.DiplomaTrack
import java.util.concurrent.ConcurrentHashMap

/**
 * Central registry for all app images stored in the dedicated folder:
 * `app/src/main/assets/images/`
 *
 * Replacing any PNG file inside `assets/images/logo/` or `assets/images/tracks/`
 * automatically updates the image across every linked screen in the app.
 */
object AppImagePaths {
    const val IMAGES_ROOT = "images"

    // Brand Logos (`app/src/main/assets/images/logo/`)
    const val LOGO_MARK = "$IMAGES_ROOT/logo/rawaj_logo_mark.png"
    const val LOGO_FULL = "$IMAGES_ROOT/logo/rawaj_logo_full.png"

    // Track & Home Cabin Emblems (`app/src/main/assets/images/tracks/`)
    const val TRACK_DART = "$IMAGES_ROOT/tracks/dart.png"
    const val TRACK_FLUTTER = "$IMAGES_ROOT/tracks/flutter.png"
    const val TRACK_HTML = "$IMAGES_ROOT/tracks/html.png"
    const val TRACK_CSS = "$IMAGES_ROOT/tracks/css.png"
    const val TRACK_BOOTSTRAP = "$IMAGES_ROOT/tracks/bootstrap.png"
    const val TRACK_JAVASCRIPT = "$IMAGES_ROOT/tracks/javascript.png"
    const val TRACK_KOTLIN = "$IMAGES_ROOT/tracks/kotlin.png"
    const val TRACK_PYTHON = "$IMAGES_ROOT/tracks/python.png"
    const val TILE_STUDENT_PROJECTS = "$IMAGES_ROOT/tracks/student_projects.png"

    val allRequiredAssets: List<String> = listOf(
        LOGO_MARK,
        LOGO_FULL,
        TRACK_DART,
        TRACK_FLUTTER,
        TRACK_HTML,
        TRACK_CSS,
        TRACK_BOOTSTRAP,
        TRACK_JAVASCRIPT,
        TRACK_KOTLIN,
        TRACK_PYTHON,
        TILE_STUDENT_PROJECTS
    )
}

fun DiplomaTrack.assetImagePath(): String = when (this) {
    DiplomaTrack.DART -> AppImagePaths.TRACK_DART
    DiplomaTrack.FLUTTER -> AppImagePaths.TRACK_FLUTTER
    DiplomaTrack.HTML -> AppImagePaths.TRACK_HTML
    DiplomaTrack.CSS -> AppImagePaths.TRACK_CSS
    DiplomaTrack.BOOTSTRAP -> AppImagePaths.TRACK_BOOTSTRAP
    DiplomaTrack.JAVASCRIPT -> AppImagePaths.TRACK_JAVASCRIPT
    DiplomaTrack.KOTLIN -> AppImagePaths.TRACK_KOTLIN
    DiplomaTrack.PYTHON -> AppImagePaths.TRACK_PYTHON
}

object AppAssetBitmapLoader {
    private val imageCache = ConcurrentHashMap<String, ImageBitmap>()

    fun loadBitmap(context: Context, assetPath: String): Bitmap? = runCatching {
        context.assets.open(assetPath).use { stream ->
            BitmapFactory.decodeStream(stream)
        }
    }.getOrNull()

    fun loadImageBitmap(context: Context, assetPath: String): ImageBitmap? {
        imageCache[assetPath]?.let { return it }
        val decoded = loadBitmap(context, assetPath)?.asImageBitmap() ?: return null
        imageCache[assetPath] = decoded
        return decoded
    }
}

@Composable
fun AppAssetImage(
    assetPath: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    val context = LocalContext.current
    val bitmap = remember(assetPath) {
        AppAssetBitmapLoader.loadImageBitmap(context.applicationContext, assetPath)
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier)
    }
}
