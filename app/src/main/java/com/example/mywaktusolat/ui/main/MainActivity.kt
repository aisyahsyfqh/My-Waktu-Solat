package com.example.mywaktusolat.ui.main

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.mywaktusolat.R
import com.example.mywaktusolat.databinding.ActivityMainBinding
import com.example.mywaktusolat.ui.about.AboutFragment
import com.example.mywaktusolat.ui.schedule.ScheduleFragment
import com.example.mywaktusolat.ui.settings.SettingsFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var activeFragment: Fragment? = null

    private val selectedColor = Color.parseColor("#FFFFFF")
    private val normalColor = Color.parseColor("#B7CEC5")

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (!isGranted) {
                Toast.makeText(
                    this,
                    R.string.permission_required,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge layout
        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSystemBars()
        setupBottomNavigation()
        setupWindowInsets()

        val savedTab = savedInstanceState?.getInt("selected_tab")
            ?: R.id.nav_home

        showTab(savedTab)

        checkNotificationPermission()
    }

    private fun setupSystemBars() {

        window.statusBarColor = Color.parseColor("#174F4B")
        window.navigationBarColor = Color.parseColor("#174F4B")

        WindowCompat.getInsetsController(
            window,
            binding.root
        ).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
    }

    private fun setupWindowInsets() {

        val bottomNav = binding.bottomNav

        val initialHeight = bottomNav.layoutParams.height
        val initialLeft = bottomNav.paddingLeft
        val initialTop = bottomNav.paddingTop
        val initialRight = bottomNav.paddingRight

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            // Keep content below the status bar
            view.setPadding(
                0,
                systemBars.top,
                0,
                0
            )

            // Extend navigation background behind gesture area
            val newHeight = initialHeight + systemBars.bottom

            val params = bottomNav.layoutParams
            params.height = newHeight
            bottomNav.layoutParams = params

            // Keep navigation icons inside the normal navigation area
            bottomNav.setPadding(
                initialLeft,
                initialTop,
                initialRight,
                systemBars.bottom
            )

            insets
        }

        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun setupBottomNavigation() {

        binding.navHome.setOnClickListener {
            showTab(R.id.nav_home)
        }

        binding.navSettings.setOnClickListener {
            showTab(R.id.nav_settings)
        }

        binding.navSchedule.setOnClickListener {
            showTab(R.id.nav_schedule)
        }

        binding.navAbout.setOnClickListener {
            showTab(R.id.nav_about)
        }

        // Center logo remains decorative.
    }

    private fun showTab(itemId: Int) {

        val tag = when (itemId) {
            R.id.nav_home -> "HOME"
            R.id.nav_settings -> "SETTINGS"
            R.id.nav_schedule -> "SCHEDULE"
            R.id.nav_about -> "ABOUT"
            else -> return
        }

        val fragment = supportFragmentManager.findFragmentByTag(tag)
            ?: createFragment(tag)

        val transaction = supportFragmentManager.beginTransaction()

        activeFragment?.let {
            if (it.isAdded) {
                transaction.hide(it)
            }
        }

        if (!fragment.isAdded) {
            transaction.add(
                R.id.fragmentContainer,
                fragment,
                tag
            )
        } else {
            transaction.show(fragment)
        }

        transaction.commit()

        activeFragment = fragment

        updateNavigationSelection(itemId)
    }

    private fun createFragment(tag: String): Fragment {
        return when (tag) {
            "HOME" -> HomeFragment()
            "SETTINGS" -> SettingsFragment()
            "SCHEDULE" -> ScheduleFragment()
            "ABOUT" -> AboutFragment()
            else -> HomeFragment()
        }
    }

    private fun updateNavigationSelection(selectedId: Int) {

        val items = listOf(
            Triple(
                R.id.nav_home,
                binding.iconPrayerTime,
                binding.textPrayerTime
            ),
            Triple(
                R.id.nav_settings,
                binding.iconZone,
                binding.textZone
            ),
            Triple(
                R.id.nav_schedule,
                binding.iconSchedule,
                binding.textSchedule
            ),
            Triple(
                R.id.nav_about,
                binding.iconAbout,
                binding.textAbout
            )
        )

        items.forEach { (id, icon, label) ->

            val color = if (id == selectedId) {
                selectedColor
            } else {
                normalColor
            }

            icon.setColorFilter(color)
            label.setTextColor(color)
        }
    }

    fun navigateToTab(itemId: Int) {
        showTab(itemId)
    }

    override fun onSaveInstanceState(outState: Bundle) {

        val currentTab = when (activeFragment?.tag) {
            "SETTINGS" -> R.id.nav_settings
            "SCHEDULE" -> R.id.nav_schedule
            "ABOUT" -> R.id.nav_about
            else -> R.id.nav_home
        }

        outState.putInt("selected_tab", currentTab)

        super.onSaveInstanceState(outState)
    }

    private fun checkNotificationPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (
                androidx.core.content.ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }
    }
}
