package com.example.pokewander

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView
import coil3.load
import coil3.size.Size

/** ImageView that shows pixel-art sprites sharp (original size, nearest-neighbour scaling). */
class PixelImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : AppCompatImageView(context, attrs) {

    private var pixelated = true

    override fun setImageDrawable(drawable: Drawable?) {
        drawable?.isFilterBitmap = !pixelated
        super.setImageDrawable(drawable)
    }

    fun loadSprite(url: String?) {
        pixelated = true
        load(url) { size(Size.ORIGINAL) }
    }

    /** Official artwork is a smooth painting, keep normal filtering for it. */
    fun loadArtwork(url: String?) {
        pixelated = false
        load(url)
    }
}
