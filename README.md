# Client-Server Online MCQ Examination System

This project demonstrates a simple Client-Server online MCQ examination system built for a Computer Networks project.

## Technology Stack

- Android client: Kotlin, XML layouts, Activities, Retrofit, RecyclerView
- Server: Python FastAPI
- Data storage: `questions.json` (no database)

## Project Structure

- `backend/` - FastAPI server implementation
- `android-app/` - Android application implementation

## Setup Instructions

### Backend

1. Open a terminal in `backend/`.
2. Create a Python virtual environment (recommended):
   - Windows: `python -m venv venv`
   - macOS/Linux: `python3 -m venv venv`
3. Activate the environment:
   - Windows: `venv\\Scripts\\activate`
   - macOS/Linux: `source venv/bin/activate`
4. Install dependencies:
   - `pip install -r requirements.txt`
5. Run the server:
   - `uvicorn main:app --reload --host 0.0.0.0 --port 8000`

The API will be available at `http://127.0.0.1:8000`.

### Android App

1. Open Android Studio.
2. Select `Open` and choose the `android-app/` folder.
3. Sync Gradle.
4. Run the app on an emulator or physical device.

> If you are testing on the Android emulator, the backend URL in the app is set to `http://10.0.2.2:8000`.

### Running Backend and Android Together

The backend and Android app are separate components that communicate over HTTP.

1. Start the backend server first:
   - `cd backend`
   - `venv\Scripts\activate`
   - `uvicorn main:app --reload --host 0.0.0.0 --port 8000`
2. Keep the server running while you run the Android app.
3. If using an Android emulator, use `http://10.0.2.2:8000` in the app.
4. If using a real Android device, change `RetrofitClient.BASE_URL` to your PC's local IP, for example `http://192.168.1.100:8000`.
5. Run the app in Android Studio and it will fetch questions from the backend and submit answers.

The two parts remain separate; they are "merged" at runtime via the REST API.

### API Endpoints

- `GET /questions`
  - Returns a list of questions without correct answers.
- `POST /submit`
  - Accepts selected answers and returns the score.

---

## Notes

- No database is used. Questions are loaded from `backend/questions.json`.
- No authentication is used.
- The Android app uses one question per screen and sends final answers to the server.
