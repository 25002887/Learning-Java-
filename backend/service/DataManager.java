package service;

import exception.InvalidInputException;
import exception.QuizNotFoundException;
import exception.StorageFullException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import model.Chapter;
import model.Lecturer;
import model.QuizQuestion;
import model.Student;
import model.User;

public class DataManager {

    private static final String DATA_FOLDER = "data/";
    private static final String USERS_FILE = DATA_FOLDER + "users.txt";
    private static final String CHAPTERS_FILE = DATA_FOLDER + "chapters.txt";
    private static final String QUIZZES_FILE = DATA_FOLDER + "quizzes.txt";

    private static final int MAX_RECORDS = 1000;

    // --- FILE I/O HELPERS (Plain arrays only, no java.util.Collections) ---

    private String[] loadFile(String fileName) throws IOException, StorageFullException {
        String[] records = new String[MAX_RECORDS];
        int count = 0;

        File file = new File(fileName);
        if (!file.exists()) {
            return new String[0];
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (count >= MAX_RECORDS) {
                    throw new StorageFullException("Storage has reached its maximum capacity.");
                }
                if (!line.trim().isEmpty()) {
                    records[count] = line;
                    count++;
                }
            }
        }

        String[] result = new String[count];
        for (int i = 0; i < count; i++) {
            result[i] = records[i];
        }
        return result;
    }

    private void saveFile(String fileName, String[] records) throws IOException {
        File file = new File(fileName);
        File parent = file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            for (int i = 0; i < records.length; i++) {
                writer.write(records[i]);
                writer.newLine();
            }
        }
    }

    private void validateFields(String... fields) throws InvalidInputException {
        for (int i = 0; i < fields.length; i++) {
            if (fields[i] == null || fields[i].trim().isEmpty()) {
                throw new InvalidInputException("Fields cannot be empty.");
            }
            if (fields[i].contains("|") || fields[i].contains("\n") || fields[i].contains("\r")) {
                throw new InvalidInputException("Fields cannot contain | or line breaks.");
            }
        }
    }

    // =========================
    // USER MANAGEMENT (Polymorphism: User[] holds Lecturer & Student)
    // =========================

    public User[] getAllUsers() throws IOException, StorageFullException {
        String[] lines = loadFile(USERS_FILE);
        User[] temp = new User[lines.length];
        int count = 0;

        for (int i = 0; i < lines.length; i++) {
            String[] parts = lines[i].split("\\|", -1);
            if (parts.length < 4) continue;

            if (parts[0].equalsIgnoreCase("LECTURER")) {
                temp[count++] = new Lecturer(parts[1], parts[2], parts[3]);
            } else if (parts[0].equalsIgnoreCase("STUDENT")) {
                temp[count++] = new Student(parts[1], parts[2], parts[3]);
            }
        }

        User[] users = new User[count];
        for (int i = 0; i < count; i++) {
            users[i] = temp[i];
        }
        return users;
    }

    public User authenticate(String userId, String password)
            throws IOException, InvalidInputException, StorageFullException {
        validateFields(userId, password);
        User[] users = getAllUsers();

        for (int i = 0; i < users.length; i++) {
            if (users[i].getId().equals(userId) && users[i].getPassword().equals(password)) {
                return users[i];
            }
        }
        throw new InvalidInputException("Invalid User ID or password.");
    }

    public void registerStudent(String userId, String name, String password)
            throws IOException, InvalidInputException, StorageFullException {
        validateFields(userId, name, password);
        String[] lines = loadFile(USERS_FILE);

        for (int i = 0; i < lines.length; i++) {
            String[] parts = lines[i].split("\\|", -1);
            if (parts.length > 1 && parts[1].equals(userId)) {
                throw new InvalidInputException("User ID already exists.");
            }
        }

        if (lines.length >= MAX_RECORDS) {
            throw new StorageFullException("User storage is full.");
        }

        Student newStudent = new Student(userId, name, password);
        String[] updated = new String[lines.length + 1];
        for (int i = 0; i < lines.length; i++) {
            updated[i] = lines[i];
        }
        updated[lines.length] = newStudent.toFileString();
        saveFile(USERS_FILE, updated);
    }

    // =========================
    // CHAPTER MANAGEMENT
    // =========================

    public Chapter[] getAllChapters() throws IOException, StorageFullException {
        String[] lines = loadFile(CHAPTERS_FILE);
        Chapter[] temp = new Chapter[lines.length];
        int count = 0;

        for (int i = 0; i < lines.length; i++) {
            String[] parts = lines[i].split("\\|", -1);
            if (parts.length >= 5) {
                temp[count++] = new Chapter(parts[0], parts[1], parts[2], parts[3], parts[4]);
            }
        }

        Chapter[] chapters = new Chapter[count];
        for (int i = 0; i < count; i++) {
            chapters[i] = temp[i];
        }
        return chapters;
    }

    public void addChapter(Chapter chapter)
            throws IOException, InvalidInputException, StorageFullException {
        validateFields(
                chapter.getChapterId(),
                chapter.getTitle(),
                chapter.getNotes(),
                chapter.getExercisePrompt(),
                chapter.getExerciseAnswer()
        );

        String[] lines = loadFile(CHAPTERS_FILE);
        for (int i = 0; i < lines.length; i++) {
            String[] parts = lines[i].split("\\|", -1);
            if (parts[0].equals(chapter.getChapterId())) {
                throw new InvalidInputException("Chapter ID already exists.");
            }
        }

        if (lines.length >= MAX_RECORDS) {
            throw new StorageFullException("Chapter storage is full.");
        }

        String[] updated = new String[lines.length + 1];
        for (int i = 0; i < lines.length; i++) {
            updated[i] = lines[i];
        }
        updated[lines.length] = chapter.toFileString();
        saveFile(CHAPTERS_FILE, updated);
    }

    public Chapter findChapterById(String chapterId)
            throws IOException, StorageFullException, QuizNotFoundException {
        Chapter[] chapters = getAllChapters();
        for (int i = 0; i < chapters.length; i++) {
            if (chapters[i].getChapterId().equalsIgnoreCase(chapterId)) {
                return chapters[i];
            }
        }
        throw new QuizNotFoundException("Chapter not found: " + chapterId);
    }

    // =========================
    // QUIZ QUESTION MANAGEMENT
    // =========================

    public QuizQuestion[] getAllQuestions() throws IOException, StorageFullException {
        String[] lines = loadFile(QUIZZES_FILE);
        QuizQuestion[] temp = new QuizQuestion[lines.length];
        int count = 0;

        for (int i = 0; i < lines.length; i++) {
            String[] parts = lines[i].split("\\|", -1);
            if (parts.length >= 9) {
                temp[count++] = new QuizQuestion(
                        parts[0], parts[1], parts[2], parts[3], parts[4],
                        parts[5], parts[6], parts[7], parts[8]
                );
            }
        }

        QuizQuestion[] questions = new QuizQuestion[count];
        for (int i = 0; i < count; i++) {
            questions[i] = temp[i];
        }
        return questions;
    }

    public void addQuestion(QuizQuestion q)
            throws IOException, InvalidInputException, StorageFullException, QuizNotFoundException {
        validateFields(
                q.getQuestionId(), q.getChapterId(), q.getQuestionText(),
                q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD(),
                q.getCorrectOption(), q.getExplanation()
        );

        String ans = q.getCorrectOption();
        if (!ans.equalsIgnoreCase("A") && !ans.equalsIgnoreCase("B")
                && !ans.equalsIgnoreCase("C") && !ans.equalsIgnoreCase("D")) {
            throw new InvalidInputException("Correct answer must be A, B, C, or D.");
        }

        findChapterById(q.getChapterId());

        String[] lines = loadFile(QUIZZES_FILE);
        for (int i = 0; i < lines.length; i++) {
            String[] parts = lines[i].split("\\|", -1);
            if (parts[0].equals(q.getQuestionId())) {
                throw new InvalidInputException("Question ID already exists.");
            }
        }

        if (lines.length >= MAX_RECORDS) {
            throw new StorageFullException("Question storage is full.");
        }

        String[] updated = new String[lines.length + 1];
        for (int i = 0; i < lines.length; i++) {
            updated[i] = lines[i];
        }
        updated[lines.length] = q.toFileString();
        saveFile(QUIZZES_FILE, updated);
    }

    public QuizQuestion[] getQuestionsByChapter(String chapterId)
            throws IOException, StorageFullException, QuizNotFoundException {
        QuizQuestion[] all = getAllQuestions();
        int matchCount = 0;

        for (int i = 0; i < all.length; i++) {
            if (all[i].getChapterId().equalsIgnoreCase(chapterId)) {
                matchCount++;
            }
        }

        if (matchCount == 0) {
            throw new QuizNotFoundException("No quiz questions found for chapter: " + chapterId);
        }

        QuizQuestion[] filtered = new QuizQuestion[matchCount];
        int idx = 0;
        for (int i = 0; i < all.length; i++) {
            if (all[i].getChapterId().equalsIgnoreCase(chapterId)) {
                filtered[idx++] = all[i];
            }
        }
        return filtered;
    }
}