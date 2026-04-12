package com.vu.nit3213.dashboard.ui.recyclerview

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.vu.nit3213.R
import com.vu.nit3213.dashboard.data.Entity

class EntityAdapter(
    private val dataList: MutableList<Entity> = mutableListOf(),
    private val onItemClick: (Entity) -> Unit
) : RecyclerView.Adapter<EntityViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_entity, parent, false)
        return EntityViewHolder(view, onItemClick)
    }

    override fun onBindViewHolder(holder: EntityViewHolder, position: Int) {
        holder.bind(dataList[position])
    }

    override fun getItemCount(): Int = dataList.size

    fun setData(newList: List<Entity>) {
        dataList.clear()
        dataList.addAll(newList)
        notifyDataSetChanged()
    }
}
