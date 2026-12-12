package com.example.pokewander

import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat

/** The red header at the top of every screen (layout/view_header.xml). */
class Header(root: View) {
    private val title: TextView = root.findViewById(R.id.textHeaderTitle)
    private val pill: TextView = root.findViewById(R.id.textHeaderPill)

    init {
        val icon = ContextCompat.getDrawable(root.context, R.drawable.ic_pokeball_color)
        val size = (20 * root.resources.displayMetrics.density).toInt()
        icon?.setBounds(0, 0, size, size)
        pill.setCompoundDrawablesRelative(icon, null, null, null)
    }

    fun setTitle(text: CharSequence) {
        title.text = text
    }

    fun setPill(text: CharSequence?) {
        pill.visibility = if (text == null) View.GONE else View.VISIBLE
        pill.text = text
    }
}
