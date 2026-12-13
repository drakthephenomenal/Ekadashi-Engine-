package com.example.japa

import android.app.Activity
import android.content.Context
import android.media.AudioAttributes
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    // Taps needed to complete one mala. Change to 108 for a full mala.
    private val malaSize = 5

    private var count = 0
    private var malas = 0

    private lateinit var countText: TextView
    private lateinit var malaText: TextView
    private lateinit var vibrator: Vibrator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        vibrator = if (Build.VERSION.SDK_INT >= 31) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        val prefs = getSharedPreferences("japa", MODE_PRIVATE)
        count = prefs.getInt("count", 0)
        malas = prefs.getInt("malas", 0)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#FFF8E1"))
            setPadding(48, 48, 48, 48)
        }

        malaText = TextView(this).apply {
            textSize = 22f
            setTextColor(Color.parseColor("#BF360C"))
            gravity = Gravity.CENTER
        }
        countText = TextView(this).apply {
            textSize = 72f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#E65100"))
            gravity = Gravity.CENTER
        }

        val tapButton = Button(this).apply {
            text = "TAP"
            textSize = 32f
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#FB8C00"))
            }
            setOnClickListener { onTap() }
        }
        val size = (resources.displayMetrics.widthPixels * 0.7).toInt()

        val resetButton = Button(this).apply {
            text = "Reset"
            setOnClickListener { reset() }
        }

        root.addView(malaText)
        root.addView(countText)
        root.addView(tapButton, LinearLayout.LayoutParams(size, size).apply {
            topMargin = 48
            bottomMargin = 48
        })
        root.addView(
            resetButton,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        setContentView(root)
        refresh()
    }

    private fun onTap() {
        count++
        if (count >= malaSize) {
            count = 0
            malas++
            // Mala complete: long vibration
            buzz(800)
        } else {
            // Normal tap: short vibration
            buzz(60)
        }
        save()
        refresh()
    }

    // Alarm usage so phones (Xiaomi/Redmi etc.) don't block it via touch-feedback settings
    private val vibAttrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    @Suppress("DEPRECATION")
    private fun buzz(ms: Long) {
        vibrator.vibrate(
            VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE),
            vibAttrs
        )
    }

    private fun reset() {
        count = 0
        malas = 0
        save()
        refresh()
    }

    private fun save() {
        getSharedPreferences("japa", MODE_PRIVATE).edit()
            .putInt("count", count)
            .putInt("malas", malas)
            .apply()
    }

    private fun refresh() {
        countText.text = "$count / $malaSize"
        malaText.text = "Malas completed: $malas"
    }
}
