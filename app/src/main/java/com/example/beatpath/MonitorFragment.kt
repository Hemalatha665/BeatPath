package com.example.beatpath.views

import android.hardware.Camera
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.beatpath.R

class MonitorFragment : Fragment() {

    private lateinit var cameraPreview: SurfaceView
    private lateinit var progressBar: ProgressBar
    private lateinit var heartRateText: TextView
    private lateinit var startButton: Button
    private var camera: Camera? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_monitor, container, false)

        cameraPreview = view.findViewById(R.id.camera_preview)
        progressBar = view.findViewById(R.id.progressBar)
        heartRateText = view.findViewById(R.id.heart_rate_text)
        startButton = view.findViewById(R.id.btn_start_monitoring)

        startButton.setOnClickListener {
            startHeartRateMeasurement()
        }

        setupCameraPreview()

        return view
    }

    private fun setupCameraPreview() {
        val holder: SurfaceHolder = cameraPreview.holder
        holder.addCallback(object : SurfaceHolder.Callback {
            override fun surfaceCreated(holder: SurfaceHolder) {
                camera = Camera.open()
                camera?.setPreviewDisplay(holder)
                camera?.startPreview()
            }

            override fun surfaceChanged(holder: SurfaceHolder,
                                        format: Int, width: Int, height: Int) {}

            override fun surfaceDestroyed(holder: SurfaceHolder) {
                camera?.stopPreview()
                camera?.release()
                camera = null
            }
        })
    }

    private fun startHeartRateMeasurement() {
        var progress = 0
        startButton.isEnabled = false
        heartRateText.text = "Measuring... (0%)"
        progressBar.progress = 0

        val runnable = object : Runnable {
            override fun run() {
                if (progress <= 79) { // Simulating heart rate detection
                    progressBar.progress = progress
                    heartRateText.text = "Measuring... ($progress%)"
                    progress += 1
                    handler.postDelayed(this, 100) // Update every 100ms
                } else {
                    val heartRate = (60..100).random() // Simulate heart rate value
                    heartRateText.text = "Heart Rate: $heartRate BPM"
                    startButton.isEnabled = true
                }
            }
        }
        handler.post(runnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        camera?.stopPreview()
        camera?.release()
        camera = null
    }
}
