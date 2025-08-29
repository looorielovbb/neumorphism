package soup.neumorphism.internal.shape

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.PathShape
import soup.neumorphism.CornerFamily
import soup.neumorphism.NeumorphShapeDrawable.NeumorphShapeDrawableState
import soup.neumorphism.internal.util.onCanvas
import soup.neumorphism.internal.util.withTranslation
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * A shape that simulates a light source from the top of the Z-axis.
 *
 * This implementation correctly separates the expensive shadow bitmap generation (updateShadowBitmap)
 * from the lightweight dynamic positioning (draw), following the library's established pattern.
 * `translationZ` is only used during the `draw` phase for optimal performance.
 */
internal class TopLightShape(
    private var drawableState: NeumorphShapeDrawableState
) : Shape {

    private var shadowBitmap: Bitmap? = null

    override fun setDrawableState(newDrawableState: NeumorphShapeDrawableState) {
        this.drawableState = newDrawableState
    }

    /**
     * Draws the pre-rendered shadow bitmap at a dynamically calculated position.
     * The position is determined by both the static elevation and the dynamic translationZ.
     */
    override fun draw(canvas: Canvas, outlinePath: Path) {
        shadowBitmap?.let {
            val elevation = drawableState.shadowElevation
            val translationZ = drawableState.translationZ

            // The vertical offset is based on the total effective elevation.
            val dy = (elevation + translationZ) / 2f

            // The oversized bitmap's top-left needs to be at (-elevation, -elevation)
            // to align the blurred shape with the view's bounds. We then add our
            // dynamic downward offset (dy).
            val offsetX = -elevation
            val offsetY = -elevation + dy

            // Draw the bitmap at the final calculated position.
            canvas.drawBitmap(it, offsetX, offsetY, null)
        }
    }

    /**
     * Creates or updates the blurred shadow asset.
     * This method is expensive and should only run when static properties change.
     * It ONLY uses `shadowElevation` and is UNAWARE of `translationZ`.
     */
    override fun updateShadowBitmap(bounds: Rect) {
        // Use the static base elevation for generating the shadow asset.
        val elevation = drawableState.shadowElevation
        if (elevation <= 0f || bounds.width() <= 0 || bounds.height() <= 0) {
            shadowBitmap?.recycle()
            shadowBitmap = null
            return
        }

        val path = Path()
        val rectF = RectF(0f, 0f, bounds.width().toFloat(), bounds.height().toFloat())
        when (drawableState.shapeAppearanceModel.getCornerFamily()) {
            CornerFamily.OVAL -> path.addOval(rectF, Path.Direction.CW)
            CornerFamily.ROUNDED -> {
                val cornerRadii = drawableState.shapeAppearanceModel.getCornerRadii(
                    min(rectF.width() / 2f, rectF.height() / 2f)
                )
                path.addRoundRect(rectF, cornerRadii, Path.Direction.CW)
            }
        }

        val shapeDrawable = ShapeDrawable(
            PathShape(path, rectF.width(), rectF.height())
        ).apply {
            paint.color = Color.BLACK
            setBounds(0, 0, rectF.width().toInt(), rectF.height().toInt())
        }

        // Create an oversized bitmap based on the static elevation.
        val bitmapW = (bounds.width() + elevation * 2).roundToInt()
        val bitmapH = (bounds.height() + elevation * 2).roundToInt()

        // Create the unblurred bitmap with the shape drawn centered.
        val unblurredBitmap = Bitmap.createBitmap(bitmapW, bitmapH, Bitmap.Config.ARGB_8888)
            .onCanvas {
                // The shape is drawn centered in the oversized bitmap without any shadow offset.
                withTranslation(elevation, elevation) {
                    shapeDrawable.draw(this)
                }
            }

        shadowBitmap?.recycle()
        shadowBitmap = unblurredBitmap.blurred()
        unblurredBitmap.recycle()
    }

    private fun Bitmap.blurred(): Bitmap? {
        if (drawableState.inEditMode) {
            return this
        }
        return drawableState.blurProvider.blur(this)
    }
}