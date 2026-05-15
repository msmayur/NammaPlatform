package com.namma.platform.ui

import com.google.ai.client.generativeai.GenerativeModel
import com.namma.platform.data.model.Train
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GeminiAnnouncementGenerator {

    private val generativeModel = GenerativeModel(
        modelName = "gemini-pro",
        apiKey = "AIzaSyB-MjZ5nHnBRJIWlrlmjrKn9zXbA7SPS4s"
    )

    suspend fun generateAnnouncement(train: Train): String = withContext(Dispatchers.IO) {
        val prompt = """
            Create a helpful railway station announcement in Kannada for the following train:
            Train Name: ${train.trainNameKannada}
            Platform: ${train.platform}
            Departure Time: ${train.departureTime}
            Coaches: ${train.coaches.joinToString { it.labelKannada }}
            
            The announcement should be polite and clear. 
            Only return the Kannada text for the announcement.
        """.trimIndent()

        try {
            val response = generativeModel.generateContent(prompt)
            response.text ?: "Announcement generation failed."
        } catch (e: Exception) {
            e.printStackTrace()
            "Error generating announcement."
        }
    }
}
