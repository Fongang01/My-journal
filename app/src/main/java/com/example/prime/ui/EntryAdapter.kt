package com.example.prime.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.prime.data.DiaryEntry
import com.example.prime.databinding.ItemDiaryEntryBinding
import java.text.SimpleDateFormat
import java.util.*

class EntryAdapter(private val onClick: (DiaryEntry) -> Unit) :
    ListAdapter<DiaryEntry, EntryAdapter.EntryViewHolder>(EntryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntryViewHolder {
        val binding = ItemDiaryEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EntryViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(holder: EntryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class EntryViewHolder(
        private val binding: ItemDiaryEntryBinding,
        private val onClick: (DiaryEntry) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(entry: DiaryEntry) {
            binding.tvTitle.text = entry.title
            binding.tvContent.text = entry.content
            binding.tvMood.text = entry.mood ?: ""
            val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            binding.tvDate.text = sdf.format(Date(entry.timestamp))
            binding.root.setOnClickListener { onClick(entry) }
        }
    }

    class EntryDiffCallback : DiffUtil.ItemCallback<DiaryEntry>() {
        override fun areItemsTheSame(oldItem: DiaryEntry, newItem: DiaryEntry): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: DiaryEntry, newItem: DiaryEntry): Boolean = oldItem == newItem
    }
}
