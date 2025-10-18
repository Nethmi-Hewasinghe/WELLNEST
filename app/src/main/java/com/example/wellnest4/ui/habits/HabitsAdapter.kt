package com.example.wellnest4.ui.habits

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnest4.data.Habit
import com.example.wellnest4.databinding.ItemHabitBinding

class HabitsAdapter(
    private val items: MutableList<Habit>,
    private val onToggle: (Habit) -> Unit,
    private val onEdit: (Habit) -> Unit,
    private val onDelete: (Habit) -> Unit,
) : RecyclerView.Adapter<HabitsAdapter.VH>() {

    inner class VH(val binding: ItemHabitBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemHabitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.habitName.text = item.name
        holder.binding.checkboxCompleted.isChecked = item.isCompletedToday
        holder.binding.streak.text = "\uD83D\uDD25${item.streak}"
        holder.binding.checkboxCompleted.setOnCheckedChangeListener(null)
        holder.binding.checkboxCompleted.setOnCheckedChangeListener { _, isChecked ->
            item.isCompletedToday = isChecked
            onToggle(item)
        }
        holder.binding.btnEdit.setOnClickListener { onEdit(item) }
        holder.binding.btnDelete.setOnClickListener { onDelete(item) }
    }

    fun replaceAll(newItems: List<Habit>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}


