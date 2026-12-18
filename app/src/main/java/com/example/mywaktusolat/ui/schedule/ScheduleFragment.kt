package com.example.mywaktusolat.ui.schedule

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mywaktusolat.databinding.FragmentScheduleBinding
import com.example.mywaktusolat.ui.main.MainViewModel
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

class ScheduleFragment : Fragment() {

    private var _binding: FragmentScheduleBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MainViewModel by activityViewModels()

    private lateinit var adapter: ScheduleAdapter

    private var selectedMonth: YearMonth = YearMonth.now()

    private val minimumColumnWidthsDp = intArrayOf(
        90, 76, 76, 76, 76, 76, 76, 76, 76
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentScheduleBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupResponsiveTable()
        setupMonthSelector()
        observeViewModel()

        updateMonthTitle()
        loadSchedule()
    }

    private fun setupRecyclerView() {
        adapter = ScheduleAdapter()

        binding.rvMonthlySchedule.layoutManager =
            LinearLayoutManager(requireContext())

        binding.rvMonthlySchedule.adapter = adapter
    }

    private fun setupResponsiveTable() {

        binding.scheduleHorizontalScroll.post {

            if (_binding == null) return@post

            val availableWidth =
                binding.scheduleHorizontalScroll.width -
                        binding.scheduleHorizontalScroll.paddingLeft -
                        binding.scheduleHorizontalScroll.paddingRight

            if (availableWidth <= 0) return@post

            val density = resources.displayMetrics.density

            val minimumWidths = minimumColumnWidthsDp.map {
                (it * density).toInt()
            }

            val minimumTotalWidth = minimumWidths.sum()

            val columnWidths = if (availableWidth > minimumTotalWidth) {

                // Expand columns to fill wider tablet screens.
                val extraWidth = availableWidth - minimumTotalWidth
                val extraPerColumn = extraWidth / minimumWidths.size
                val remainder = extraWidth % minimumWidths.size

                IntArray(minimumWidths.size) { index ->
                    minimumWidths[index] +
                            extraPerColumn +
                            if (index == 0) remainder else 0
                }

            } else {
                // Keep minimum width on phones.
                minimumWidths.toIntArray()
            }

            val headerColumns = listOf(
                binding.headerDate,
                binding.headerImsak,
                binding.headerFajr,
                binding.headerSyuruk,
                binding.headerDhuha,
                binding.headerDhuhr,
                binding.headerAsr,
                binding.headerMaghrib,
                binding.headerIsha
            )

            headerColumns.forEachIndexed { index, textView ->
                val params = textView.layoutParams
                params.width = columnWidths[index]
                textView.layoutParams = params
            }

            val tableWidth = columnWidths.sum()

            binding.scheduleTableHeader.layoutParams =
                binding.scheduleTableHeader.layoutParams.apply {
                    width = tableWidth
                }

            binding.scheduleTableContainer.layoutParams =
                binding.scheduleTableContainer.layoutParams.apply {
                    width = tableWidth
                }

            adapter.setColumnWidths(columnWidths)
        }
    }

    private fun setupMonthSelector() {

        binding.btnPreviousMonth.setOnClickListener {
            selectedMonth = selectedMonth.minusMonths(1)
            updateMonthTitle()
            loadSchedule()
        }

        binding.btnNextMonth.setOnClickListener {
            selectedMonth = selectedMonth.plusMonths(1)
            updateMonthTitle()
            loadSchedule()
        }
    }

    private fun updateMonthTitle() {
        val formatter = DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            Locale.ENGLISH
        )

        binding.tvSelectedMonth.text =
            selectedMonth.format(formatter)
    }

    private fun loadSchedule() {
        viewModel.loadMonthlySchedule(
            selectedMonth.year,
            selectedMonth.monthValue
        )
    }

    private fun observeViewModel() {

        viewModel.zoneCode.observe(viewLifecycleOwner) { code ->

            val zoneName = viewModel.zoneName.value ?: ""
            val zoneState = viewModel.zoneState.value ?: ""

            binding.tvScheduleZone.text =
                "$code - $zoneName, $zoneState"
        }

        viewModel.monthlySchedule.observe(viewLifecycleOwner) { prayers ->
            adapter.submitList(prayers)
        }

        viewModel.scheduleLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBarSchedule.visibility =
                if (loading) View.VISIBLE else View.GONE
        }

        viewModel.scheduleOffline.observe(viewLifecycleOwner) { offline ->
            binding.tvScheduleOffline.visibility =
                if (offline) View.VISIBLE else View.GONE
        }

        viewModel.scheduleError.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrEmpty()) {
                Toast.makeText(
                    requireContext(),
                    message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
