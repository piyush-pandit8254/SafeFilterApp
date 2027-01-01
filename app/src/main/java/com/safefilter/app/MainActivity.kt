package com.safefilter.app

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var isFilterOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            setBackgroundColor(Color.WHITE)
        }

        val statusText = TextView(this).apply {
            text = "SafeFilter: बंद है"
            textSize = 24f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
        }

        val toggleButton = Button(this).apply {
            text = "चालू करें"
            textSize = 18f
            setOnClickListener {
                isFilterOn = !isFilterOn
                if (isFilterOn) {
                    statusText.text = "SafeFilter: चालू है"
                    text = "बंद करें"
                } else {
                    statusText.text = "SafeFilter: बंद है"
                    text = "चालू करें"
                }
            }
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = 40
        }

        layout.addView(statusText)
        layout.addView(toggleButton, params)
        setContentView(layout)
    }
}
