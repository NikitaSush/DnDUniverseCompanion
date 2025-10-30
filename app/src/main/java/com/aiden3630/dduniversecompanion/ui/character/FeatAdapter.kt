package com.aiden3630.dduniversecompanion.ui.character

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aiden3630.dduniversecompanion.data.model.feat.FeatEntity
import com.aiden3630.dduniversecompanion.databinding.ListItemFeatBinding

class FeatAdapter : ListAdapter<FeatEntity, FeatAdapter.FeatViewHolder>(FeatDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeatViewHolder {
        val binding = ListItemFeatBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FeatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FeatViewHolder, position: Int) {
        val feat = getItem(position)
        holder.bind(feat)
    }

    class FeatViewHolder(private val binding: ListItemFeatBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(feat: FeatEntity) {
            binding.featNameTextview.text = feat.name
            binding.featDescriptionTextview.text = feat.description
        }
    }

    class FeatDiffCallback : DiffUtil.ItemCallback<FeatEntity>() {
        override fun areItemsTheSame(oldItem: FeatEntity, newItem: FeatEntity): Boolean {
            return oldItem.index == newItem.index
        }

        override fun areContentsTheSame(oldItem: FeatEntity, newItem: FeatEntity): Boolean {
            return oldItem == newItem
        }
    }
}