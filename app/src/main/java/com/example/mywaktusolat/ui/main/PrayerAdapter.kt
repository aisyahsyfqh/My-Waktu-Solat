package com.example.mywaktusolat.ui.main

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mywaktusolat.data.model.PrayerDisplayItem
import com.example.mywaktusolat.databinding.ItemPrayerTimeBinding

/**
 * RecyclerView Adapter displaying daily prayer times (Subuh to Isyak).
 * Highlights the next upcoming prayer with a soft green background
 * and NEXT badge.
 */
class PrayerAdapter :
    ListAdapter<PrayerDisplayItem, PrayerAdapter.PrayerViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PrayerViewHolder {

        val binding = ItemPrayerTimeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return PrayerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PrayerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class PrayerViewHolder(
        private val binding: ItemPrayerTimeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: PrayerDisplayItem) {

            // Display prayer information
            binding.tvPrayerName.text = item.nameMalay
            binding.tvPrayerTime.text = item.formattedTime

            // Eucalyptus & Cream colour palette
            val normalBackground = Color.parseColor("#E8F0EB")
            val normalBorder = Color.parseColor("#D5E3DB")

            val highlightBackground = Color.parseColor("#DCE9E2")
            val highlightBorder = Color.parseColor("#A9C0B7")

            // Highlight next upcoming prayer
            if (item.isNext) {

                binding.cardPrayerItem.setCardBackgroundColor(
                    highlightBackground
                )

                binding.cardPrayerItem.strokeColor = highlightBorder

                binding.cardPrayerItem.strokeWidth =
                    (2 * binding.root.resources.displayMetrics.density).toInt()

                binding.tvNextBadge.visibility = View.VISIBLE

            } else {

                binding.cardPrayerItem.setCardBackgroundColor(
                    normalBackground
                )

                binding.cardPrayerItem.strokeColor = normalBorder

                binding.cardPrayerItem.strokeWidth =
                    (1 * binding.root.resources.displayMetrics.density).toInt()

                binding.tvNextBadge.visibility = View.GONE
            }
        }
    }

    companion object {

        private val DiffCallback =
            object : DiffUtil.ItemCallback<PrayerDisplayItem>() {

                override fun areItemsTheSame(
                    oldItem: PrayerDisplayItem,
                    newItem: PrayerDisplayItem
                ): Boolean {
                    return oldItem.key == newItem.key
                }

                override fun areContentsTheSame(
                    oldItem: PrayerDisplayItem,
                    newItem: PrayerDisplayItem
                ): Boolean {
                    return oldItem == newItem
                }
            }
    }
}
