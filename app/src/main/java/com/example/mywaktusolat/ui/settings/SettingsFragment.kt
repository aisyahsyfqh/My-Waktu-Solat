package com.example.mywaktusolat.ui.settings

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mywaktusolat.data.db.ZoneEntity
import com.example.mywaktusolat.databinding.FragmentSettingsBinding
import com.example.mywaktusolat.ui.main.MainViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val settingsViewModel: SettingsViewModel by activityViewModels()
    private val mainViewModel: MainViewModel by activityViewModels()

    private lateinit var adapter: ZoneAdapter

    private var pendingZone: ZoneEntity? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()
        setupListeners()
    }

    // Setup Zone RecyclerView
    private fun setupRecyclerView() {

        adapter = ZoneAdapter { zone ->
            pendingZone = zone
            adapter.setSelectedZoneCode(zone.jakimCode)
        }

        binding.rvZones.layoutManager =
            LinearLayoutManager(requireContext())

        binding.rvZones.adapter = adapter
    }

    // Observe Zone ViewModel
    private fun observeViewModel() {

        settingsViewModel.filteredZones.observe(viewLifecycleOwner) { zones ->

            adapter.submitList(zones)

            val activeCode =
                settingsViewModel.selectedZoneCode.value.orEmpty()

            if (pendingZone == null) {
                pendingZone = zones.firstOrNull {
                    it.jakimCode == activeCode
                }
            }

            val currentZone = zones.firstOrNull {
                it.jakimCode == activeCode
            }

            currentZone?.let {
                updateCurrentZone(it)
            }

            adapter.setSelectedZoneCode(
                pendingZone?.jakimCode ?: activeCode
            )
        }

        settingsViewModel.selectedZoneCode.observe(viewLifecycleOwner) { code ->

            val currentZone = adapter.currentList.firstOrNull {
                it.jakimCode == code
            }

            currentZone?.let {
                updateCurrentZone(it)
            }

            if (pendingZone == null) {
                adapter.setSelectedZoneCode(code)
            }
        }

        // Observe loading indicator
        settingsViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->

            binding.progressBarZones.visibility =
                if (isLoading) View.VISIBLE else View.GONE
        }

        // Observe error messages
        settingsViewModel.errorMessage.observe(viewLifecycleOwner) { msg ->

            if (!msg.isNullOrEmpty()) {
                Toast.makeText(
                    requireContext(),
                    msg,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Update Current Zone card
    private fun updateCurrentZone(zone: ZoneEntity) {

        binding.tvCurrentZoneCode.text =
            "${zone.jakimCode} - ${zone.negeri}"

        binding.tvCurrentZoneArea.text = zone.daerah
    }

    // Setup listeners
    private fun setupListeners() {

        // Search Zone
        binding.etSearchZone.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    settingsViewModel.filterZones(s?.toString() ?: "")
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )

        // Confirm Zone
        binding.btnConfirmZone.setOnClickListener {

            val zone = pendingZone

            if (zone == null) {
                Toast.makeText(
                    requireContext(),
                    "Please select a prayer zone first.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val currentCode =
                settingsViewModel.selectedZoneCode.value.orEmpty()

            if (zone.jakimCode == currentCode) {
                Toast.makeText(
                    requireContext(),
                    "This zone is already active.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            // Save selected zone
            settingsViewModel.selectZone(zone)

            // Reload prayer times
            mainViewModel.loadData()

            // Show confirmation dialog
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Zone Updated!")
                .setMessage(
                    "Prayer times will now be based on " +
                            "${zone.jakimCode} - ${zone.negeri}\n" +
                            "(${zone.daerah})."
                )
                .setPositiveButton("OK") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
