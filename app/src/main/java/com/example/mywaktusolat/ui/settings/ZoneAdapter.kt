package com.example.mywaktusolat.ui.settings

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mywaktusolat.data.db.ZoneEntity
import com.example.mywaktusolat.databinding.ItemZoneBinding

class ZoneAdapter(
    private val onZoneSelected: (ZoneEntity) -> Unit
) : ListAdapter<ZoneEntity, ZoneAdapter.ZoneViewHolder>(DiffCallback) {

    private var selectedCode: String = ""

    fun setSelectedZoneCode(code: String) {
        selectedCode = code
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ZoneViewHolder {

        val binding = ItemZoneBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ZoneViewHolder(binding, onZoneSelected)
    }

    override fun onBindViewHolder(holder: ZoneViewHolder, position: Int) {
        holder.bind(getItem(position), selectedCode)
    }

    class ZoneViewHolder(
        private val binding: ItemZoneBinding,
        private val onZoneSelected: (ZoneEntity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(zone: ZoneEntity, selectedCode: String) {

            val isSelected = zone.jakimCode == selectedCode

            binding.tvJakimCode.text = zone.jakimCode
            binding.tvState.text = zone.negeri
            binding.tvAreas.text = zone.daerah

            binding.rbSelected.isChecked = isSelected

            if (isSelected) {
                binding.root.setCardBackgroundColor(
                    Color.parseColor("#E8F0EB")
                )
                binding.root.strokeColor =
                    Color.parseColor("#6F9189")
                binding.root.strokeWidth =
                    (2 * binding.root.resources.displayMetrics.density).toInt()
            } else {
                binding.root.setCardBackgroundColor(Color.WHITE)
                binding.root.strokeColor =
                    Color.parseColor("#E3E9E5")
                binding.root.strokeWidth =
                    (1 * binding.root.resources.displayMetrics.density).toInt()
            }

            binding.root.setOnClickListener {
                onZoneSelected(zone)
            }
        }
    }

    companion object {
        private val DiffCallback =
            object : DiffUtil.ItemCallback<ZoneEntity>() {

                override fun areItemsTheSame(
                    oldItem: ZoneEntity,
                    newItem: ZoneEntity
                ) = oldItem.jakimCode == newItem.jakimCode

                override fun areContentsTheSame(
                    oldItem: ZoneEntity,
                    newItem: ZoneEntity
                ) = oldItem == newItem
            }
    }
}
