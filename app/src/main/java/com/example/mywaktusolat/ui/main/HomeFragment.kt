package com.example.mywaktusolat.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mywaktusolat.R
import com.example.mywaktusolat.databinding.FragmentHomeBinding
import com.example.mywaktusolat.ui.settings.SettingsViewModel
import com.example.mywaktusolat.utils.TimeUtils

class HomeFragment : Fragment() {

    // ViewBinding
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    // Shared ViewModels
    private val viewModel: MainViewModel by activityViewModels()
    private val settingsViewModel: SettingsViewModel by activityViewModels()

    // Prayer times adapter
    private lateinit var adapter: PrayerAdapter

    // Prevent observer updates from triggering the switch listener
    private var isUpdatingReminderSwitch = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()
        setupListeners()
    }

    // Initialize RecyclerView
    private fun setupRecyclerView() {
        adapter = PrayerAdapter()

        binding.rvPrayerTimes.layoutManager =
            LinearLayoutManager(requireContext())

        binding.rvPrayerTimes.adapter = adapter
    }

    // Observe ViewModel data
    private fun observeViewModel() {

        // Observe zone code, state, and area
        viewModel.zoneCode.observe(viewLifecycleOwner) { code ->

            val name = viewModel.zoneName.value ?: ""
            val state = viewModel.zoneState.value ?: ""

            binding.tvZoneCode.text = "$code - $state"
            binding.tvZoneArea.text = name
        }

        // Observe Gregorian date
        viewModel.gregorianDateText.observe(viewLifecycleOwner) { dateStr ->
            binding.tvGregorianDate.text = dateStr
        }

        // Observe Hijri date
        viewModel.hijriDateText.observe(viewLifecycleOwner) { hijriStr ->
            binding.tvHijriDate.text = hijriStr
        }

        // Observe next prayer information
        viewModel.nextPrayerInfo.observe(viewLifecycleOwner) { nextInfo ->

            if (nextInfo != null) {
                binding.tvNextPrayerName.text = nextInfo.nameMalay

                val timeStr =
                    TimeUtils.formatTime(nextInfo.targetTimestamp)

                binding.tvNextPrayerTime.text = "Target: $timeStr"
            }
        }

        // Observe countdown timer
        viewModel.countdownText.observe(viewLifecycleOwner) { countdownStr ->
            binding.tvCountdownTimer.text = countdownStr
        }

        // Observe prayer times list
        viewModel.prayerList.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
        }

        // Observe loading indicator
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility =
                if (isLoading) View.VISIBLE else View.GONE
        }

        // Observe offline cache banner
        // Keep the banner visible in both online and offline conditions
        viewModel.isOffline.observe(viewLifecycleOwner) { isOffline ->

            binding.cardOfflineBanner.visibility = View.VISIBLE

            binding.tvOfflineMessage.text = if (isOffline) {
                "Offline Mode: Showing cached prayer times."
            } else {
                "Prayer times are up to date."
            }
        }

        // Observe error messages
        viewModel.errorMessage.observe(viewLifecycleOwner) { errorMsg ->

            if (!errorMsg.isNullOrEmpty()) {
                Toast.makeText(
                    requireContext(),
                    errorMsg,
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        // Observe Daily Prayer Reminder setting
        settingsViewModel.reminderEnabled.observe(viewLifecycleOwner) { enabled ->

            isUpdatingReminderSwitch = true
            binding.switchReminder.isChecked = enabled
            isUpdatingReminderSwitch = false
        }
    }

    // Setup click listeners
    private fun setupListeners() {

        // Change Zone button
        binding.btnChangeZone.setOnClickListener {
            (activity as? MainActivity)?.navigateToTab(R.id.nav_settings)
        }

        // Retry button
        binding.btnRetry.setOnClickListener {
            viewModel.loadData()
        }

        // Share Prayer Times button
        binding.btnShareToday.setOnClickListener {
            sharePrayerTimes()
        }

        // Daily Prayer Reminder switch
        binding.switchReminder.setOnCheckedChangeListener { _, isChecked ->

            if (!isUpdatingReminderSwitch) {
                settingsViewModel.setReminderEnabled(isChecked)
            }
        }
    }

    // Share today's prayer timetable
    private fun sharePrayerTimes() {

        val zone = binding.tvZoneCode.text.toString()
        val date = binding.tvGregorianDate.text.toString()
        val prayers = viewModel.prayerList.value ?: emptyList()

        if (prayers.isEmpty()) return

        val sb = StringBuilder()

        sb.append("Waktu Solat Hari Ini ($date)\n")
        sb.append("Zon: $zone\n\n")

        for (item in prayers) {
            sb.append("${item.nameMalay}: ${item.formattedTime}\n")
        }

        sb.append("\nDapatkan waktu solat menerusi aplikasi My Waktu Solat.")

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Waktu Solat - $zone")
            putExtra(Intent.EXTRA_TEXT, sb.toString())
        }

        startActivity(
            Intent.createChooser(shareIntent, "Kongsi Waktu Solat")
        )
    }

    // Clear ViewBinding
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
