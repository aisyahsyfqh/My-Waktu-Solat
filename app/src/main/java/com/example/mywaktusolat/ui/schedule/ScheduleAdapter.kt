package com.example.mywaktusolat.ui.schedule

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mywaktusolat.data.db.PrayerEntity
import com.example.mywaktusolat.databinding.ItemScheduleBinding
import com.example.mywaktusolat.utils.TimeUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class ScheduleAdapter :
    RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder>() {

    private var prayerList = listOf<PrayerEntity>()

    // Column widths are supplied in pixels by ScheduleFragment.
    private var columnWidths = intArrayOf()

    fun setColumnWidths(widths: IntArray) {
        columnWidths = widths.copyOf()
        notifyDataSetChanged()
    }

    fun submitList(list: List<PrayerEntity>) {
        prayerList = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ScheduleViewHolder {

        val binding = ItemScheduleBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ScheduleViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ScheduleViewHolder,
        position: Int
    ) {
        holder.bind(
            prayerList[position],
            columnWidths
        )
    }

    override fun getItemCount(): Int = prayerList.size

    class ScheduleViewHolder(
        private val binding: ItemScheduleBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            prayer: PrayerEntity,
            widths: IntArray
        ) {
            val date = LocalDate.of(
                prayer.year,
                prayer.monthNumber,
                prayer.day
            )

            binding.tvDate.text =
                date.format(DateTimeFormatter.ofPattern("dd MMM"))

            binding.tvImsak.text = TimeUtils.formatTime(prayer.imsak)
            binding.tvFajr.text = TimeUtils.formatTime(prayer.fajr)
            binding.tvSyuruk.text = TimeUtils.formatTime(prayer.syuruk)
            binding.tvDhuha.text = TimeUtils.formatTime(prayer.dhuha)
            binding.tvDhuhr.text = TimeUtils.formatTime(prayer.dhuhr)
            binding.tvAsr.text = TimeUtils.formatTime(prayer.asr)
            binding.tvMaghrib.text = TimeUtils.formatTime(prayer.maghrib)
            binding.tvIsha.text = TimeUtils.formatTime(prayer.isha)

            // Apply the same column widths to every row.
            if (widths.size == 9) {
                val row = binding.root

                for (i in 0 until 9) {
                    val column = row.getChildAt(i)
                    val params = column.layoutParams

                    params.width = widths[i]
                    column.layoutParams = params
                }
            }
        }
    }
}
