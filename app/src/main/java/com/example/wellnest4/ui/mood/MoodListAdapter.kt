package com.example.wellnest4.ui.mood

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnest4.data.MoodEntry
import com.example.wellnest4.databinding.ItemMoodBinding

class MoodListAdapter(private val items: MutableList<MoodEntry>) :
    RecyclerView.Adapter<MoodListAdapter.VH>() {

    inner class VH(val binding: ItemMoodBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemMoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.binding.emoji.text = item.emoji
        holder.binding.note.text = item.note ?: ""
        holder.binding.date.text = java.text.SimpleDateFormat("MMM d, h:mm a").format(item.timestampMillis)
    }

    fun replaceAll(newItems: List<MoodEntry>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}


