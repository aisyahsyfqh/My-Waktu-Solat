package com.example.mywaktusolat.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.mywaktusolat.MyWaktuSolatApp
import com.example.mywaktusolat.data.db.PrayerEntity
import com.example.mywaktusolat.data.model.PrayerDisplayItem
import com.example.mywaktusolat.data.repository.Resource
import com.example.mywaktusolat.utils.NextPrayerInfo
import com.example.mywaktusolat.utils.PrayerCountdownHelper
import com.example.mywaktusolat.utils.TimeUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * MainViewModel handles business logic and UI state management.
 * Manages Home screen and Monthly Schedule data.
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    // References to App singletons
    private val app = application as MyWaktuSolatApp
    private val repository = app.repository
    private val pref = app.preferencesManager

    // LiveData for zone information
    private val _zoneCode = MutableLiveData<String>()
    val zoneCode: LiveData<String> = _zoneCode

    private val _zoneName = MutableLiveData<String>()
    val zoneName: LiveData<String> = _zoneName

    private val _zoneState = MutableLiveData<String>()
    val zoneState: LiveData<String> = _zoneState

    // LiveData holding formatted list of prayer display items
    private val _prayerList = MutableLiveData<List<PrayerDisplayItem>>()
    val prayerList: LiveData<List<PrayerDisplayItem>> = _prayerList

    // LiveData holding next prayer information
    private val _nextPrayerInfo = MutableLiveData<NextPrayerInfo?>()
    val nextPrayerInfo: LiveData<NextPrayerInfo?> = _nextPrayerInfo

    // Live countdown string
    private val _countdownText = MutableLiveData<String>()
    val countdownText: LiveData<String> = _countdownText

    // Hijri date
    private val _hijriDateText = MutableLiveData<String>()
    val hijriDateText: LiveData<String> = _hijriDateText

    // Gregorian date
    private val _gregorianDateText = MutableLiveData<String>()
    val gregorianDateText: LiveData<String> = _gregorianDateText

    // Home loading and offline indicators
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isOffline = MutableLiveData<Boolean>()
    val isOffline: LiveData<Boolean> = _isOffline

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // Monthly Schedule LiveData
    private val _monthlySchedule = MutableLiveData<List<PrayerEntity>>()
    val monthlySchedule: LiveData<List<PrayerEntity>> = _monthlySchedule

    private val _scheduleLoading = MutableLiveData<Boolean>()
    val scheduleLoading: LiveData<Boolean> = _scheduleLoading

    private val _scheduleOffline = MutableLiveData<Boolean>()
    val scheduleOffline: LiveData<Boolean> = _scheduleOffline

    private val _scheduleError = MutableLiveData<String?>()
    val scheduleError: LiveData<String?> = _scheduleError

    // Background countdown ticker
    private var tickerJob: Job? = null

    // Room SQLite cached entities for today and tomorrow
    private var todayPrayerEntity: PrayerEntity? = null
    private var tomorrowPrayerEntity: PrayerEntity? = null

    init {
        loadData()
    }

    /**
     * Loads prayer times for the current month.
     * Updates LiveData observed by HomeFragment.
     */
    fun loadData() {
        val currentZone = pref.selectedZoneCode

        _zoneCode.value = currentZone
        _zoneName.value = pref.selectedZoneName
        _zoneState.value = pref.selectedZoneState

        val now = LocalDate.now()
        val year = now.year
        val month = now.monthValue
        val day = now.dayOfMonth

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val resource = repository.getMonthlyPrayerTimes(
                currentZone,
                year,
                month
            )

            _isLoading.value = false

            when (resource) {
                is Resource.Success -> {
                    _isOffline.value = resource.isOffline

                    val monthPrayers = resource.data

                    todayPrayerEntity = monthPrayers.find {
                        it.day == day
                    }

                    tomorrowPrayerEntity = monthPrayers.find {
                        it.day == day + 1
                    }

                    todayPrayerEntity?.let { today ->
                        _hijriDateText.value = today.hijri
                        _gregorianDateText.value =
                            TimeUtils.formatDate(today.fajr)

                        updateNextPrayerAndList()
                        startCountdownTicker()
                    } ?: run {
                        _errorMessage.value =
                            "No prayer times available for today."
                    }
                }

                is Resource.Error -> {
                    _isOffline.value = true
                    _errorMessage.value = resource.message
                }

                is Resource.Loading -> {
                    _isLoading.value = true
                }
            }
        }
    }

    /**
     * Loads monthly prayer times for Schedule screen.
     * Supports online API data and offline Room cache.
     */
    fun loadMonthlySchedule(year: Int, monthNumber: Int) {

        val currentZone = pref.selectedZoneCode

        _zoneCode.value = currentZone
        _zoneName.value = pref.selectedZoneName
        _zoneState.value = pref.selectedZoneState

        _scheduleLoading.value = true
        _scheduleError.value = null

        viewModelScope.launch {

            val resource = repository.getMonthlyPrayerTimes(
                currentZone,
                year,
                monthNumber
            )

            _scheduleLoading.value = false

            when (resource) {

                is Resource.Success -> {
                    _monthlySchedule.value = resource.data
                    _scheduleOffline.value = resource.isOffline
                }

                is Resource.Error -> {
                    _monthlySchedule.value = emptyList()
                    _scheduleOffline.value = true
                    _scheduleError.value = resource.message
                }

                is Resource.Loading -> {
                    _scheduleLoading.value = true
                }
            }
        }
    }

    /**
     * Calculates the next upcoming prayer and builds display list.
     */
    private fun updateNextPrayerAndList() {
        val today = todayPrayerEntity ?: return

        val nowSeconds = System.currentTimeMillis() / 1000

        val nextInfo = PrayerCountdownHelper.getNextPrayer(
            today,
            tomorrowPrayerEntity,
            nowSeconds
        )

        _nextPrayerInfo.value = nextInfo

        _prayerList.value =
            PrayerCountdownHelper.getDisplayList(today, nextInfo)
    }

    /**
     * Starts a 1-second interval countdown ticker.
     */
    private fun startCountdownTicker() {
        tickerJob?.cancel()

        tickerJob = viewModelScope.launch {
            while (isActive) {

                val nextInfo = _nextPrayerInfo.value
                val nowSeconds = System.currentTimeMillis() / 1000

                if (nextInfo != null) {

                    val remainingSeconds =
                        nextInfo.targetTimestamp - nowSeconds

                    if (remainingSeconds <= 0) {
                        updateNextPrayerAndList()
                    } else {
                        _countdownText.value =
                            TimeUtils.formatCountdown(
                                remainingSeconds * 1000
                            )
                    }
                }

                delay(1000)
            }
        }
    }

    /**
     * Cancels the countdown ticker when ViewModel is destroyed.
     */
    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
    }
}
