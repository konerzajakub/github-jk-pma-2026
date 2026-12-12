package com.example.pokewander

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatImageView
import coil3.load
import coil3.size.Size

// ImageView that shows pixel-art sprites sharp: original size, no smoothing when scaled up
class PixelImageView(context: Context, attrs: AttributeSet?) : AppCompatImageView(context, attrs) {

    private var pixelated = true

    // Coil calls this when the downloaded image is ready
    override fun setImageDrawable(drawable: Drawable?) {
        if (drawable != null) {
            drawable.isFilterBitmap = !pixelated
        }
        super.setImageDrawable(drawable)
    }

    fun loadSprite(url: String?) {
        pixelated = true
        load(url) {
            size(Size.ORIGINAL)
        }
    }

    // Official artwork is a painting, not pixel art, so it keeps normal smoothing
    fun loadArtwork(url: String?) {
        pixelated = false
        load(url)
    }
}
