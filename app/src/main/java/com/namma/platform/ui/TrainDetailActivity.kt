package com.namma.platform.ui

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.gson.Gson
import com.namma.platform.R
import com.namma.platform.data.model.Coach
import com.namma.platform.data.model.Train
import com.namma.platform.tts.KannadaTTS
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch


class TrainDetailActivity : AppCompatActivity() {

    private lateinit var tts: KannadaTTS
    private lateinit var train: Train

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_train_detail)

        // Parse train data from intent
        val trainJson = intent.getStringExtra("train_json") ?: return
        train = Gson().fromJson(trainJson, Train::class.java)

        tts = KannadaTTS(this)

        setupViews()
        buildCoachStrip()
        setupHelpButton()
    }

    private fun setupViews() {
        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<TextView>(R.id.tvDetailTrainKannada).text = train.trainNameKannada
        findViewById<TextView>(R.id.tvDetailTrainEnglish).text = "${train.trainName} · #${train.trainNumber}"
        findViewById<TextView>(R.id.tvDetailPlatform).text = train.platform.toString()
    }

    private fun buildCoachStrip() {
        val container = findViewById<LinearLayout>(R.id.llCoachContainer)
        container.removeAllViews()

        for (coach in train.coaches) {
            val coachCard = createCoachBlock(coach)
            container.addView(coachCard)

            // Add arrow between coaches
            val arrow = TextView(this).apply {
                text = "→"
                setTextColor(Color.WHITE)
                textSize = 16f
                gravity = Gravity.CENTER
                setPadding(4, 0, 4, 0)
            }
            container.addView(arrow)
        }
    }

    private fun createCoachBlock(coach: Coach): CardView {
        val dp = resources.displayMetrics.density

        val card = CardView(this).apply {
            radius = 8 * dp
            val params = LinearLayout.LayoutParams(
                (90 * dp).toInt(),
                (110 * dp).toInt()
            )
            params.setMargins(4, 0, 4, 0)
            layoutParams = params
            setCardBackgroundColor(getCoachColor(coach.type))
            cardElevation = 4 * dp
        }

        val inner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Coach label (English)
        val tvLabel = TextView(this).apply {
            text = coach.label
            setTextColor(getTextColorForCoach(coach.type))
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 0)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }

        // Coach Kannada label
        val tvKannada = TextView(this).apply {
            text = coach.labelKannada
            setTextColor(getTextColorForCoach(coach.type))
            textSize = 11f
            gravity = Gravity.CENTER
            setPadding(4, 0, 4, 0)
        }

        inner.addView(tvLabel)
        inner.addView(tvKannada)
        card.addView(inner)
        return card
    }

    private fun getCoachColor(type: String): Int {
        return when (type) {
            "ENGINE" -> resources.getColor(R.color.coach_engine, null)
            "GENERAL" -> resources.getColor(R.color.coach_general, null)
            "LADIES" -> resources.getColor(R.color.coach_ladies, null)
            "SLEEPER" -> resources.getColor(R.color.coach_sleeper, null)
            "AC" -> resources.getColor(R.color.coach_ac, null)
            else -> Color.GRAY
        }
    }

    private fun getTextColorForCoach(type: String): Int {
        return when (type) {
            "GENERAL" -> Color.BLACK   // Yellow background → black text
            "SLEEPER" -> Color.BLACK   // Grey background → black text
            else -> Color.WHITE        // Dark backgrounds → white text
        }
    }

    private fun setupHelpButton() {
        val generator = GeminiAnnouncementGenerator()

        findViewById<Button>(R.id.btnHelpMe).setOnClickListener {
            lifecycleScope.launch {
                val announcement = generator.generateAnnouncement(train)
                tts.speak(announcement)
            }
        }
    }

    override fun onDestroy() {
        tts.shutdown()
        super.onDestroy()
    }
}
