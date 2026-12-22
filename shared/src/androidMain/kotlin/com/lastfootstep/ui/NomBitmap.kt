package com.lastfootstep.ui

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.lastfootstep.data.storeGet
import com.lastfootstep.ui.character.Hat
import com.lastfootstep.ui.character.Mood
import com.lastfootstep.ui.character.NomPose
import com.lastfootstep.ui.character.drawNom

/** Nom in the chosen hat as a bitmap, for the home screen widget: happy when [fed], waiting with an open mouth otherwise. */
fun nomBitmap(sizePx: Int, fed: Boolean): Bitmap {
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val side = sizePx.toFloat()
    val hat = Hat.entries.getOrElse(storeGet("lf.hat")?.toIntOrNull() ?: 0) { Hat.None }
    val pose = if (fed) NomPose(mood = Mood.Happy, belly = 1f, hat = hat) else NomPose(mood = Mood.Worried, mouth = 0.6f, hat = hat)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bitmap.asImageBitmap()), Size(side, side)) {
        drawNom(Offset(side / 2, side * 0.56f), side * 1.2f, pose)
    }
    return bitmap
}
