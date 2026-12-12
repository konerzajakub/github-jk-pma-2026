package com.example.pokewander

import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.TypefaceSpan
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

/** About the app: author, stack, how the database and CRUD are used, credits. */
class InfoFragment : Fragment(R.layout.fragment_info) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val header = Header(view.findViewById(R.id.header))
        header.setTitle(getString(R.string.tab_info))
        header.setPill(null)

        val about = view.findViewById<LinearLayout>(R.id.containerAbout)
        val version = requireContext().packageManager
            .getPackageInfo(requireContext().packageName, 0).versionName.orEmpty()
        addRow(about, R.string.info_author, getString(R.string.info_author_value))
        addRow(about, R.string.info_course, getString(R.string.info_course_value))
        addRow(about, R.string.info_school, getString(R.string.info_school_value))
        addRow(about, R.string.info_version, version)

        val table = view.findViewById<TableLayout>(R.id.tableCrud)
        addCrudHeader(table)
        addCrudRow(table, "Create", R.string.info_crud_create_where, R.string.info_crud_create_table)
        addCrudRow(table, "Read", R.string.info_crud_read_where, R.string.info_crud_read_table)
        addCrudRow(table, "Update", R.string.info_crud_update_where, R.string.info_crud_update_table)
        addCrudRow(table, "Delete", R.string.info_crud_delete_where, R.string.info_crud_delete_table)
    }

    private fun addRow(container: LinearLayout, label: Int, value: String) {
        val row = LayoutInflater.from(requireContext()).inflate(R.layout.item_info_row, container, false)
        row.findViewById<TextView>(R.id.textLabel).setText(label)
        row.findViewById<TextView>(R.id.textValue).text = value
        container.addView(row)
    }

    private fun addCrudHeader(table: TableLayout) {
        val row = TableRow(requireContext())
        row.addView(cell(getString(R.string.info_crud_op), bold = true))
        row.addView(cell(getString(R.string.info_crud_where), bold = true))
        row.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.poke_red_light))
        table.addView(row)
    }

    /** Operation | where it happens, with the affected tables on a second line. */
    private fun addCrudRow(table: TableLayout, op: String, where: Int, tables: Int) {
        val row = TableRow(requireContext())
        row.addView(cell(op, bold = true))
        val whereText = getString(where)
        val text = SpannableString(whereText + "\n" + getString(tables)).apply {
            val start = whereText.length + 1
            setSpan(ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.text_secondary)), start, length, 0)
            setSpan(TypefaceSpan("monospace"), start, length, 0)
            setSpan(RelativeSizeSpan(0.9f), start, length, 0)
        }
        row.addView(cell(text, bold = false))
        table.addView(row)
    }

    private fun cell(text: CharSequence, bold: Boolean): TextView {
        val padding = (6 * resources.displayMetrics.density).toInt()
        return TextView(requireContext()).apply {
            this.text = text
            textSize = 14f
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(padding, padding, padding, padding)
        }
    }
}
