package com.example.beatpath

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.beatpath.views.HeartRateAdapter
import java.text.SimpleDateFormat
import java.util.*

class HistoryFragment : Fragment() {

    private lateinit var textHeartRate: TextView
    private lateinit var btnMeasureHeartRate: Button
    private lateinit var listViewHistory: ListView
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var adapter: HeartRateAdapter
    private val historyList = mutableListOf<String>()

    private var isTracking = false
    private val random = Random()
    private val handler = Handler(Looper.getMainLooper())

    private val heartRateUpdater = object : Runnable {
        override fun run() {
            if (isTracking) {
                val heartRate = 60 + random.nextInt(40) // Random heart rate 60-100 bpm
                textHeartRate.text = "Heart Rate: $heartRate bpm"

                // Save new reading
                saveHeartRate(heartRate)

                handler.postDelayed(this, 2000) // Update every 2 seconds
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_history, container, false)

        textHeartRate = view.findViewById(R.id.text_live_heart_rate)
        btnMeasureHeartRate = view.findViewById(R.id.btn_measure_heart_rate)
        listViewHistory = view.findViewById(R.id.list_heart_rate_history)

        sharedPreferences = requireActivity().getSharedPreferences(
            "HeartRateHistory", Context.MODE_PRIVATE
        )

        // Initialize custom adapter
        adapter = HeartRateAdapter(requireContext(), historyList)
        listViewHistory.adapter = adapter

        // Load previous history
        loadHistory()

        btnMeasureHeartRate.setOnClickListener {
            if (!isTracking) {
                startHeartRateTracking()
                btnMeasureHeartRate.text = "Stop Measuring"
            } else {
                stopHeartRateTracking()
                btnMeasureHeartRate.text = "Measure Heart Rate"
            }
        }

        return view
    }

    private fun startHeartRateTracking() {
        isTracking = true
        handler.post(heartRateUpdater)
    }

    private fun stopHeartRateTracking() {
        isTracking = false
        handler.removeCallbacks(heartRateUpdater)
        textHeartRate.text = "Heart Rate: -- bpm"
    }

    private fun saveHeartRate(heartRate: Int) {
        val dateFormat = SimpleDateFormat("EEE, MMM dd - HH:mm", Locale.getDefault())
        val formattedDate = dateFormat.format(Date())

        val history = sharedPreferences.getStringSet("history", mutableSetOf())!!.
        toMutableSet()
        history.add("Heart Rate: $heartRate bpm - $formattedDate")

        sharedPreferences.edit().putStringSet("history", history).apply()

        loadHistory() // Refresh UI
    }

    private fun loadHistory() {
        val history = sharedPreferences.getStringSet("history", setOf())!!.toList().
        sortedDescending()
        historyList.clear()
        historyList.addAll(history)
        adapter.notifyDataSetChanged()
    }
}
