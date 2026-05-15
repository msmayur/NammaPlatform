# NammaPlatform

NammaPlatform is an Android application designed to enhance the railway travel experience for Kannada-speaking users. It provides real-time train information, coach layouts, and automated announcements using AI.

## Features

- **Gemini AI Announcements**: Generates polite and clear railway station announcements in Kannada using Google's Gemini Pro model.
- **Train Details**: Displays detailed information about trains, including train numbers, names (in English and Kannada), departure times, and platform numbers.
- **Coach Layouts**: Visualizes the arrangement of coaches for each train to help passengers locate their seats easily.
- **Interactive UI**: Includes a main dashboard, train detail views, and a chat interface for assistance.

## Technology Stack

- **Language**: Kotlin
- **UI Framework**: Android View System (XML-based layouts with `RecyclerView`, `CardView`, and `ConstraintLayout`)
- **Architecture Components**: ViewModel, LiveData, and View Binding (suggested by modern practices)
- **AI Integration**: Google Generative AI (Gemini) SDK
- **Dependencies**: 
  - `androidx.core:core-ktx`
  - `androidx.appcompat:appcompat`
  - `com.google.android.material:material`
  - `com.google.ai.client.generativeai:generativeai` (for Gemini AI)
  - `com.google.code.gson:gson` (for data parsing)

## Project Structure

- `com.namma.platform.ui`: Contains Activities and Adapters for the user interface.
- `com.namma.platform.data.model`: Defines data classes like `Train` and `Coach`.
- `com.namma.platform.ui.GeminiAnnouncementGenerator`: Handles the interaction with the Gemini AI model.

## Getting Started

1.  **Clone the repository**:
    ```bash
    git clone https://github.com/yourusername/NammaPlatform.git
    ```
2.  **Open in Android Studio**:
    Import the project into Android Studio (Hedgehog or newer recommended).
3.  **API Key Configuration**:
    The project uses Google's Gemini AI. Ensure you have a valid API key configured in `GeminiAnnouncementGenerator.kt` (or move it to a secure location like `local.properties`).
4.  **Build and Run**:
    Select the `:app` module and click "Run".

## Testing

The project includes local unit tests to ensure code quality.
- Run unit tests: `./gradlew test`

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
