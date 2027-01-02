
package com.safefilter.app

import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var isFilterOn = false
    private lateinit var statusText: TextView
    private lateinit var toggleButton: Button

    private val dark = Color.rgb(20, 35, 48)
    private val green = Color.rgb(25, 125, 85)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 25, 20, 20)
            setBackgroundColor(Color.rgb(245, 248, 250))
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val heading = TextView(this).apply {
            text = "🛡 SafeFilterApp"
            textSize = 28f
            setTextColor(dark)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        content.addView(heading)

        val subtitle = TextView(this).apply {
            text = "आपकी डिजिटल सुरक्षा, आपकी जिम्मेदारी"
            textSize = 15f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 20)
        }
        content.addView(subtitle)

        statusText = TextView(this).apply {
            text = "सुरक्षा नियंत्रण: बंद"
            textSize = 20f
            setTextColor(dark)
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setPadding(12, 20, 12, 20)
        }
        content.addView(statusText)

        toggleButton = Button(this).apply {
            text = "सुरक्षा चालू करें"
            setOnClickListener {
                isFilterOn = !isFilterOn
                updateStatus()
            }
        }
        content.addView(toggleButton)

        addSection(content, "🌐 वेबसाइट और कंटेंट सुरक्षा")
        addFeature(content, "Google Chrome", "अनुचित वेबसाइट फ़िल्टर")
        addFeature(content, "Google Search", "SafeSearch सुरक्षा")
        addFeature(content, "YouTube", "Restricted Mode सुरक्षा")
        addFeature(content, "Instagram", "उपलब्ध कंटेंट सुरक्षा विकल्प")
        addFeature(content, "Facebook", "उपलब्ध कंटेंट सुरक्षा विकल्प")

        addSection(content, "🔐 ऑनलाइन धोखाधड़ी सुरक्षा")
        addFeature(content, "संदिग्ध SMS", "फर्जी संदेशों की पहचान")
        addFeature(content, "खतरनाक लिंक", "फिशिंग और नकली वेबसाइट चेतावनी")
        addFeature(content, "डिजिटल पेमेंट", "UPI और पेमेंट धोखाधड़ी चेतावनी")
        addFeature(content, "वीडियो कॉल", "स्क्रीन शेयरिंग के जोखिम की चेतावनी")
        addFeature(content, "गोपनीयता", "मोबाइल की निजी जानकारी की सुरक्षा")

        addSection(content, "⚙ भविष्य की सुविधाएँ")
        addFeature(content, "कस्टम ब्लॉक लिस्ट", "अपनी वेबसाइट जोड़ें")
        addFeature(content, "पासवर्ड सुरक्षा", "सेटिंग्स को सुरक्षित रखें")
        addFeature(content, "रिपोर्ट और हिस्ट्री", "सुरक्षा गतिविधियों की जानकारी")
        addFeature(content, "ऑटो स्टार्ट", "फोन चालू होने पर सुरक्षा शुरू")
        addFeature(content, "कई भाषाएँ", "हिंदी, अंग्रेज़ी और अन्य भाषाएँ")

        val note = TextView(this).apply {
            text = "नोट: ये सुरक्षा सुविधाएँ अभी योजना में हैं। ON/OFF बटन फिलहाल केवल डेमो नियंत्रण है। वास्तविक फ़िल्टर अलग से बनाए जाएँगे।"
            textSize = 13f
            setTextColor(Color.DKGRAY)
            setPadding(12, 20, 12, 20)
        }
        content.addView(note)

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ))

        setContentView(root)
    }

    private fun addSection(parent: LinearLayout, title: String) {
        val view = TextView(this).apply {
            text = title
            textSize = 19f
            setTextColor(dark)
            setTypeface(null, Typeface.BOLD)
            setPadding(5, 24, 5, 12)
        }
        parent.addView(view)
    }

    private fun addFeature(
        parent: LinearLayout,
        name: String,
        description: String
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 14, 16, 14)
            setBackgroundColor(Color.WHITE)
        }

        val title = TextView(this).apply {
            text = name
            textSize = 17f
            setTextColor(dark)
            setTypeface(null, Typeface.BOLD)
        }

        val detail = TextView(this).apply {
            text = description + " • योजना में"
            textSize = 13f
            setTextColor(Color.DKGRAY)
            setPadding(0, 5, 0, 0)
        }

        card.addView(title)
        card.addView(detail)

        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 4, 0, 4)
        parent.addView(card, params)
    }

    private fun updateStatus() {
        if (isFilterOn) {
            statusText.text = "सुरक्षा नियंत्रण: चालू"
            toggleButton.text = "सुरक्षा बंद करें"
        } else {
            statusText.text = "सुरक्षा नियंत्रण: बंद"
            toggleButton.text = "सुरक्षा चालू करें"
        }
    }
}
