package com.vu.nit3213.dashboard.ui.recyclerview

import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.vu.nit3213.R
import com.vu.nit3213.dashboard.data.Entity

class EntityViewHolder(
    view: View,
    private val onItemClick: (Entity) -> Unit
) : RecyclerView.ViewHolder(view) {

    private val titleText: TextView = view.findViewById(R.id.entityTitle)
    private val summaryText: TextView = view.findViewById(R.id.entitySummary)

    fun bind(entity: Entity) {
        // Show the first property as the title, rest as summary (excluding description)
        val entries = entity.properties.entries.toList()
        titleText.text = if (entries.isNotEmpty()) {
            "${entries[0].key.replaceFirstChar { it.uppercaseChar() }}: ${entries[0].value}"
        } else {
            "Entity"
        }

        summaryText.text = if (entries.size > 1) {
            entries.drop(1).joinToString("  •  ") { (k, v) ->
                "${k.replaceFirstChar { it.uppercaseChar() }}: $v"
            }
        } else {
            ""
        }

        itemView.setOnClickListener { onItemClick(entity) }
    }
}
