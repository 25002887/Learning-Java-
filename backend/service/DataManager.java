package service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class DataManager {

    // =====================================
    // FILE LOCATIONS
    // =====================================

    private static final String USERS_FILE = "data/users.txt";
    private static final String CHAPTERS_FILE = "data/chapters.txt";
    private static final String QUIZZES_FILE = "data/quizzes.txt";
    private static final String QUESTIONS_FILE = "data/questions.txt";
    private static final String EXERCISES_FILE = "data/exercises.txt";
    private static final String PROGRESS_FILE = "data/progress.txt";


    // =====================================
    // 1. SAVE RECORDS
    // =====================================

    public void saveRecords(
            String fileName,
            String[] records,
            int count)
            throws InvalidInputException, IOException {

        if (fileName == null || fileName.trim().isEmpty()) {
            throw new InvalidInputException(
                    "File name cannot be empty.");
        }

        if (records == null || count < 0 || count > records.length) {
            throw new InvalidInputException(
                    "Invalid array or record counter.");
        }

        Path path = Path.of(fileName);

        Path parent = path.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                path, StandardCharsets.UTF_8)) {

            for (int i = 0; i < count; i++) {

                if (records[i] == null ||
                        records[i].trim().isEmpty()) {

                    throw new InvalidInputException(
                            "Record at index " + i + " is empty.");
                }

                writer.write(records[i]);
                writer.newLine();
            }
        }
    }


    // =====================================
    // 2. LOAD RECORDS
    // =====================================

    public int loadRecords(
            String fileName,
            String[] records)
            throws InvalidInputException,
            StorageFullException, IOException {

        if (fileName == null || fileName.trim().isEmpty()
                || records == null) {

            throw new InvalidInputException(
                    "Invalid filename or array.");
        }

        Path path = Path.of(fileName);

        for (int i = 0; i < records.length; i++) {
            records[i] = null;
        }

        if (!Files.exists(path)) {
            return 0;
        }

        int count = 0;

        try (BufferedReader reader = Files.newBufferedReader(
                path, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                if (count >= records.length) {
                    throw new StorageFullException(
                            "Storage capacity is full.");
                }

                records[count] = line;
                count++;
            }
        }

        return count;
    }


    // =====================================
    // 3. SAVE AND LOAD USERS
    // =====================================

    public void saveUsers(String[] users, int count)
            throws InvalidInputException, IOException {

        saveRecords(USERS_FILE, users, count);
    }

    public int loadUsers(String[] users)
            throws InvalidInputException,
            StorageFullException, IOException {

        return loadRecords(USERS_FILE, users);
    }


    // =====================================
    // 4. SAVE AND LOAD CHAPTERS
    // =====================================

    public void saveChapters(String[] chapters, int count)
            throws InvalidInputException, IOException {

        saveRecords(CHAPTERS_FILE, chapters, count);
    }

    public int loadChapters(String[] chapters)
            throws InvalidInputException,
            StorageFullException, IOException {

        return loadRecords(CHAPTERS_FILE, chapters);
    }


    // =====================================
    // 5. SAVE AND LOAD QUIZZES
    // =====================================

    public void saveQuizzes(String[] quizzes, int count)
            throws InvalidInputException, IOException {

        saveRecords(QUIZZES_FILE, quizzes, count);
    }

    public int loadQuizzes(String[] quizzes)
            throws InvalidInputException,
            StorageFullException, IOException {

        return loadRecords(QUIZZES_FILE, quizzes);
    }


    // =====================================
    // 6. SAVE AND LOAD QUESTIONS
    // =====================================

    public void saveQuestions(String[] questions, int count)
            throws InvalidInputException, IOException {

        saveRecords(QUESTIONS_FILE, questions, count);
    }

    public int loadQuestions(String[] questions)
            throws InvalidInputException,
            StorageFullException, IOException {

        return loadRecords(QUESTIONS_FILE, questions);
    }


    // =====================================
    // 7. SAVE AND LOAD EXERCISES
    // =====================================

    public void saveExercises(String[] exercises, int count)
            throws InvalidInputException, IOException {

        saveRecords(EXERCISES_FILE, exercises, count);
    }

    public int loadExercises(String[] exercises)
            throws InvalidInputException,
            StorageFullException, IOException {

        return loadRecords(EXERCISES_FILE, exercises);
    }


    // =====================================
    // 8. SAVE AND LOAD STUDENT PROGRESS
    // =====================================

    public void saveProgress(String[] progress, int count)
            throws InvalidInputException, IOException {

        saveRecords(PROGRESS_FILE, progress, count);
    }

    public int loadProgress(String[] progress)
            throws InvalidInputException,
            StorageFullException, IOException {

        return loadRecords(PROGRESS_FILE, progress);
    }


    // =====================================
    // 9. FIND QUIZ BY ID
    // =====================================

    public String findQuizById(
            String[] quizzes,
            int quizCount,
            String quizId)
            throws InvalidInputException,
            QuizNotFoundException {

        if (quizzes == null ||
                quizCount < 0 ||
                quizCount > quizzes.length ||
                quizId == null ||
                quizId.trim().isEmpty()) {

            throw new InvalidInputException(
                    "Invalid quiz search information.");
        }

        for (int i = 0; i < quizCount; i++) {

            if (quizzes[i] != null) {

                int separator = quizzes[i].indexOf('|');

                if (separator > 0) {

                    String currentId =
                            quizzes[i].substring(0, separator);

                    if (currentId.equalsIgnoreCase(quizId.trim())) {
                        return quizzes[i];
                    }
                }
            }
        }

        throw new QuizNotFoundException(
                "Quiz ID " + quizId + " was not found.");
    }
}

