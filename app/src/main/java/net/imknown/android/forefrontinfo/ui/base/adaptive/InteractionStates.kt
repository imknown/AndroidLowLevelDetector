package net.imknown.android.forefrontinfo.ui.base.adaptive

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.unit.dp

private val FOCUS_RING_WIDTH = 2.dp

/**
 * Shared interaction decoration for clickable surfaces (D8, R-10).
 *
 * Hover is already painted by Material 3's ripple: MaterialTheme installs `ripple()` as
 * LocalIndication, and Card(onClick), ListItem(onClick), selectable and toggleable all emit
 * HoverInteraction, so the ripple node draws its 8% hover state layer
 * (`StateTokens.HoverStateLayerOpacity = 0.08f`) with LocalContentColor, which is `onSurface` on
 * these surfaces. Drawing a second 8% layer here would stack to a double state layer, so hover is
 * left to the library and this modifier adds only the missing 2dp `primary` focus outline.
 *
 * Focus is observed from the component's own interaction source, shared with its
 * clickable/selectable/toggleable node, so no duplicate FocusInteraction is emitted. The ring is
 * drawn inside the component shape, leaving the 48dp touch target untouched.
 */
@Composable
internal fun Modifier.interactionStates(
    interactionSource: InteractionSource,
    shape: Shape,
): Modifier {
    val focusedState = interactionSource.collectIsFocusedAsState()
    val focusColor = MaterialTheme.colorScheme.primary
    return drawWithContent {
        drawContent()
        if (focusedState.value) {
            val outline = shape.createOutline(size, layoutDirection, this)
            val clip = when (outline) {
                is Outline.Rounded -> Path().apply { addRoundRect(outline.roundRect) }
                is Outline.Rectangle -> Path().apply { addRect(outline.rect) }
                is Outline.Generic -> Path().apply { addPath(outline.path) }
            }
            // The stroke is centered on the shape edge; clipping to the shape keeps only the
            // inner half, so a 4dp stroke leaves the visible 2dp ring inside the bounds.
            clipPath(clip) {
                drawOutline(
                    outline = outline,
                    color = focusColor,
                    style = Stroke(width = FOCUS_RING_WIDTH.toPx() * 2f),
                )
            }
        }
    }
}
