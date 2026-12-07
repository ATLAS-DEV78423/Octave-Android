package com.maxrave.simpmusic.ui.octave

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Shapes used by the Octave kit; radii come from [OctaveRadius]. */
object OctaveShapes {
    val card: Shape = RoundedCornerShape(OctaveRadius.card)
    val largeCard: Shape = RoundedCornerShape(32.dp)
    val sheet: Shape = RoundedCornerShape(topStart = OctaveRadius.sheet, topEnd = OctaveRadius.sheet)
    val thumbnail: Shape = RoundedCornerShape(OctaveRadius.thumbnail)
    val row: Shape = RoundedCornerShape(OctaveRadius.row)
    val pill: Shape = CircleShape
    val circle: Shape = CircleShape
    val flat: Shape = RectangleShape
}
