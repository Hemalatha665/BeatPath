package com.example.beatpath

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HomeFragment : Fragment(), SensorEventListener {

    private lateinit var stepTextView: TextView
    private lateinit var distanceTextView: TextView
    private lateinit var heartRateTextView: TextView
    private lateinit var motivationTextView: TextView
    private lateinit var startTrackingButton: Button

    private var sensorManager: SensorManager? = null
    private var stepSensor: Sensor? = null
    private var stepCount = 0
    private var isTracking = false
    private var initialStepCount: Int? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        // Initialize UI elements
        heartRateTextView = view.findViewById(R.id.text_heart_rate)
        stepTextView = view.findViewById(R.id.text_steps)
        distanceTextView = view.findViewById(R.id.text_distance)
        motivationTextView = view.findViewById(R.id.text_motivation)
        startTrackingButton = view.findViewById(R.id.btn_start_tracking)

        // Set up sensor manager
        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        // Check if step counter is supported
        if (stepSensor == null) {
            stepTextView.text = "Step Counter Not Supported"
        }

        // Request permission for step tracking
        requestActivityRecognitionPermission()

        // Start/Stop Tracking
        startTrackingButton.setOnClickListener {
            toggleTracking()
        }

        return view
    }

    private fun toggleTracking() {
        isTracking = !isTracking
        if (isTracking) {
            startTrackingButton.text = "Stop Tracking"
            motivationTextView.text = "Keep Moving! You're doing great!"
            startStepTracking()
            startHeartRateUpdates()
        } else {
            startTrackingButton.text = "Start Tracking"
            motivationTextView.text = "Take a break, but don't stop!"
            stopTracking()
        }
    }

    private fun startStepTracking() {
        stepCount = 0
        initialStepCount = null
        if (stepSensor != null) {
            sensorManager?.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            stepTextView.text = "Step Counter Not Supported"
            distanceTextView.text = "Distance: N/A"
        }
    }

    private fun stopTracking() {
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER && isTracking) {
            val totalSteps = event.values[0].toInt()

            if (initialStepCount == null) {
                initialStepCount = totalSteps
            }

            stepCount = totalSteps - (initialStepCount ?: totalSteps)

            // Update UI
            stepTextView.text = "Steps: $stepCount"

            // Distance calculation (Assuming 0.8m per step)
            val distance = stepCount * 0.0008
            distanceTextView.text = "Distance: %.2f km".format(distance)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroyView() {
        super.onDestroyView()
        stopTracking()
    }

    private fun startHeartRateUpdates() {
        lifecycleScope.launch {
            while (isTracking) {
                delay(2000)
                val heartRate = (60..100).random()
                heartRateTextView.text = "Heart Rate: $heartRate bpm"
            }
        }
    }

    private fun requestActivityRecognitionPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACTIVITY_RECOGNITION)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(),
                arrayOf(Manifest.permission.ACTIVITY_RECOGNITION), 1)
        }
    }
}
