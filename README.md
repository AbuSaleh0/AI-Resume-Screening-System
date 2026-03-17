# 🤖 AI Resume Screening System

A Java-based resume screening tool that analyzes `.txt` resumes and matches them against job descriptions using keyword-based AI matching. Candidates are scored and ranked automatically.

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 17+ | Core language |
| Java Swing | GUI dashboard |
| SQLite | Embedded database |
| SQLite JDBC + SLF4J | Libraries (in `lib/` folder) |

---

## 📁 Project Structure

```
Java Project/
├── build.bat                           ← compile the project
├── run.bat                             ← run the application
├── schema.sql                          ← database schema reference
├── README.md
├── lib/                                ← required JAR libraries
│   ├── sqlite-jdbc-3.45.1.0.jar
│   ├── slf4j-api-2.0.9.jar
│   └── slf4j-simple-2.0.9.jar
├── sample_resumes/                     ← test data
│   ├── resume_alice.txt
│   ├── resume_bob.txt
│   └── resume_charlie.txt
└── src/main/java/com/resumescreener/
    ├── Main.java                       ← entry point
    ├── model/Candidate.java            ← data model
    ├── parser/ResumeParser.java        ← .txt file parsing
    ├── engine/Matcher.java             ← keyword matching + scoring + ranking
    ├── db/DatabaseManager.java         ← SQLite operations
    └── ui/DashboardFrame.java          ← Swing dashboard
```

---

## ⚙️ How to Build & Run

### Prerequisites
- **Java 17+** installed (`java -version`)

### Option 1: Using batch scripts (Windows)
```
build.bat      ← compiles all Java files
run.bat        ← launches the application
```

### Option 2: Manual commands
```bash
# Compile
javac -d out -cp "lib\sqlite-jdbc-3.45.1.0.jar;lib\slf4j-api-2.0.9.jar" ^
  src\main\java\com\resumescreener\model\Candidate.java ^
  src\main\java\com\resumescreener\parser\ResumeParser.java ^
  src\main\java\com\resumescreener\engine\Matcher.java ^
  src\main\java\com\resumescreener\db\DatabaseManager.java ^
  src\main\java\com\resumescreener\ui\DashboardFrame.java ^
  src\main\java\com\resumescreener\Main.java

# Run
java -cp "out;lib\sqlite-jdbc-3.45.1.0.jar;lib\slf4j-api-2.0.9.jar;lib\slf4j-simple-2.0.9.jar" ^
  com.resumescreener.Main
```

---

## 🚀 How to Use

1. **Launch the app** using `run.bat` or the manual run command
2. **Upload resumes** — click "Browse Files" and select `.txt` resume files (samples in `sample_resumes/`)
3. **Enter job description** — type or paste a job description in the text area
4. **Click "Analyze & Rank"** — the system will:
   - Parse each resume to extract skills, education, and experience
   - Match resume content against job description keywords
   - Score each candidate (% of keywords matched)
   - Rank candidates from highest to lowest
5. **View results** in the ranked table showing score and matched keywords

---

## 🧠 AI Matching Algorithm

The system uses a **keyword matching** approach:

1. **Tokenization** — Job description is split into individual words
2. **Stop-word removal** — Common words (the, is, and, etc.) are filtered out
3. **Keyword matching** — Each resume is checked for the presence of job keywords
4. **Scoring** — `Score = (matched keywords / total job keywords) × 100%`
5. **Ranking** — Candidates are sorted by score (highest first)

---

## 💾 Database Schema

| Table | Columns |
|---|---|
| `candidates` | id, name, resume_text |
| `jobs` | id, title, description |
| `results` | candidate_id, job_id, score, matched_keywords |

The SQLite database file (`resume_screener.db`) is created automatically on first run.

---

## 📝 Sample Resumes

Three test resumes are included in `sample_resumes/`:

| File | Profile | Expected Score (for Java backend job) |
|---|---|---|
| `resume_alice.txt` | Backend developer (Java, Spring Boot) | High |
| `resume_bob.txt` | Frontend developer (React, Angular) | Low |
| `resume_charlie.txt` | Full-stack (Java, Spring Boot, React) | Highest |
