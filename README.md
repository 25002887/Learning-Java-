# CodeLoop — Smart Quiz & Study Tutor

FOP project, **Track 1: Student Learning & Education**.

An interactive Java learning platform: students study chapters, take quiz
sprints, and ask an AI tutor; lecturers create chapters and quiz questions and
view class analytics. All program logic (business rules, data storage, file
I/O, exceptions) runs in a **Java backend**; the frontend is HTML/CSS/JavaScript
and talks to the backend through its HTTP API.

## Requirements

- **JDK 11 or later** (built and tested with `javac` — the backend uses
  `com.sun.net.httpserver` and `java.net.http.HttpClient`, which ship with the JDK)
- A terminal (Command Prompt / PowerShell / Git Bash)
- Optional: an API key for the AI tutor (see *AI Feature Setup* below)

## How to Run

The server loads `data/*.txt` and serves `frontend/` using **relative paths**, so
you must compile and run it from the **project root folder** (the folder that
contains `backend/`, `frontend/` and `data/`).

### 1. Compile the backend

```bash
javac -d bin backend/MainServer.java backend/model/*.java backend/service/*.java backend/exception/*.java
```

On Windows CMD the `*` wildcard is not expanded, so list the files instead:

```bat
javac -d bin backend\MainServer.java backend\model\Chapter.java backend\model\Lecturer.java backend\model\QuizQuestion.java backend\model\Student.java backend\model\User.java backend\service\AIService.java backend\service\DataManager.java backend\exception\InvalidInputException.java backend\exception\QuizNotFoundException.java backend\exception\StorageFullException.java
```

### 2. Start the server

```bash
java -cp bin MainServer
```

You should see:

```
Server running at http://localhost:8080/index.html
```

### 3. Open the frontend

Open **http://localhost:8080/index.html** in your browser. The Java backend
serves the page itself, so no separate web server is needed.

A **sign-in screen** appears first. The session is kept for the browser tab
(page refreshes keep you logged in); use the **Logout** button (top-right) to
sign out.

### Default accounts

| Role | User ID | Password |
|---|---|---|
| Lecturer | `L001` | `pass123` |
| Student | `S001` | `pass123` |

Enter a User ID and password in the sign-in form, or use the **Quick Demo
Login** buttons on the sign-in screen to fill in either account. Lecturers see
the Lecturer Hub tab; students see the XP badge and student views.

## Running with Docker (optional)

If you have Docker installed, the included `Dockerfile` builds and runs the
whole project in one step:

```bash
docker build -t codeloop .
docker run -p 8080:8080 codeloop
```

Then open http://localhost:8080/index.html. To use the AI feature in Docker,
pass the key with `-e ANTHROPIC_API_KEY=your_key_here`; note that the
`data/*.txt` files inside the container reset when the container is removed.

## AI Feature Setup (optional)

The AI tutor and the "explain my wrong answer" feature call an external AI
API. Set one of these environment variables before starting the server,
otherwise AI requests return an error message:

```bash
# Linux / macOS / Git Bash
export ANTHROPIC_API_KEY=your_key_here
# or
export ILMU_API_KEY=your_key_here

# Windows CMD
set ANTHROPIC_API_KEY=your_key_here
# Windows PowerShell (VS Code default terminal)
$env:ANTHROPIC_API_KEY="your_key_here"
```

Everything else (chapters, quizzes, login) works without a key.

## Data Files

All data is stored in plain text files under `data/`, using `|` as the field
separator. The files are created automatically if missing, and their contents
reload every time the program restarts.

| File | Format | Example line |
|---|---|---|
| `users.txt` | `ROLE,ID,Name,Password` | `LECTURER,L001,Dr. Ahmad,pass123` |
| `chapters.txt` | `ChapterID,Title,Notes,ExercisePrompt,ExerciseAnswer` | `CH01,Variables & Data Types,In Java...,Declare an int...,int count = 10;` |
| `quizzes.txt` | `QuestionID,ChapterID,Question,OptionA,OptionB,OptionC,OptionD,CorrectOption,Explanation` | `Q01,CH01,Which data type stores whole numbers?,String,int,double,boolean,B,int stores...` |

Fields may not contain the `|` character or line breaks (validated by
`InvalidInputException`).

## How the Frontend Connects to the Backend

The single-page frontend (`frontend/index.html`) uses `fetch()` to call the
Java backend's JSON API — all processing happens in Java:

| Endpoint | Method | Purpose |
|---|---|---|
| `/api/login` | POST | Authenticate a user, returns name + role |
| `/api/chapters` | GET | List all chapters (loaded from `chapters.txt`) |
| `/api/createChapter` | POST | Add a chapter (lecturer) |
| `/api/quizzes` | GET | List all quiz questions (optional `?chapterId=`) |
| `/api/createQuiz` | POST | Add a quiz question (lecturer) |
| `/api/aiExplain` | POST | AI explains why an answer was wrong |
| `/api/aiHomework` | POST | AI study-buddy chat |

## Design Notes (guideline compliance)

- **No Java Collections** — plain Java arrays with integer counters are used
  everywhere (e.g. `DataManager.loadFile` uses `String[1000]` + a `count`
  variable); JSON is parsed manually.
- **Inheritance & polymorphism** — abstract `User` with subclasses `Student`
  and `Lecturer`, each overriding `getRolePermissions()`.
- **Custom exceptions** — `InvalidInputException`, `QuizNotFoundException`,
  `StorageFullException`, thrown in `DataManager` and caught in `MainServer`.
- **File I/O** — all records are saved to and reloaded from `data/*.txt` via
  `BufferedReader`/`BufferedWriter`.

## Project Structure

```
backend/
  MainServer.java          HTTP server: API routes + static frontend hosting
  exception/               Custom exception classes
  model/                   User (abstract), Student, Lecturer, Chapter, QuizQuestion
  service/
    DataManager.java       Business rules, file I/O, array storage
    AIService.java         AI tutor API calls
frontend/
  index.html               GUI (single-page app, Tailwind CSS)
data/
  users.txt                User accounts
  chapters.txt             Learning chapters
  quizzes.txt              Quiz questions
```
