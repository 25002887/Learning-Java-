package service;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class DataManager {

    private static final String DATA_FOLDER = "data/";
    private static final String USERS_FILE = DATA_FOLDER + "users.txt";
    private static final String CHAPTERS_FILE = DATA_FOLDER + "chapters.txt";
    private static final String QUIZZES_FILE = DATA_FOLDER + "quizzes.txt";

    private static final int MAX_RECORDS = 1000;

    // Loads records from a text file into an array
    private String[] loadFile(String fileName)
            throws IOException, StorageFullException {

        String[] records = new String[MAX_RECORDS];
        int count = 0;

        File file = new File(fileName);

        if (!file.exists()) {
            return new String[0];
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(file),
                        StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {
                if (count >= MAX_RECORDS) {
                    throw new StorageFullException(
                            "Storage has reached its maximum capacity.");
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

    // Saves records from an array into a text file
    private void saveFile(String fileName, String[] records)
            throws IOException {

        File file = new File(fileName);

        File parent = file.getParentFile();

        if (parent != null) {
            parent.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(
                        new FileOutputStream(file),
                        StandardCharsets.UTF_8))) {

            for (int i = 0; i < records.length; i++) {
                writer.write(records[i]);
                writer.newLine();
            }
        }
    }

    // Checks that fields are valid for our text-file format
    private void validateFields(String... fields)
            throws InvalidInputException {

        for (int i = 0; i < fields.length; i++) {
            if (fields[i] == null || fields[i].trim().isEmpty()) {
                throw new InvalidInputException(
                        "Fields cannot be empty.");
            }

            if (fields[i].contains("|")
                    || fields[i].contains("\n")
                    || fields[i].contains("\r")) {

                throw new InvalidInputException(
                        "Fields cannot contain | or line breaks.");
            }
        }
    }

    private boolean idExists(String[] records, String id, String type) {
        for (int i = 0; i < records.length; i++) {
            String[] parts = records[i].split("\\|", -1);

            if (parts.length > 1
                    && parts[0].equals(type)
                    && parts[1].equals(id)) {
                return true;
            }
        }

        return false;
    }

    // =========================
    // USER MANAGEMENT
    // =========================

    public void registerUser(String userId, String password, String name)
            throws IOException, InvalidInputException,
            StorageFullException {

        validateFields(userId, password, name);

        String[] users = loadFile(USERS_FILE);

        for (int i = 0; i < users.length; i++) {
            String[] parts = users[i].split("\\|", -1);

            if (parts[0].equals(userId)) {
                throw new InvalidInputException(
                        "User ID already exists.");
            }
        }

        if (users.length >= MAX_RECORDS) {
            throw new StorageFullException("User storage is full.");
        }

        String[] updated = new String[users.length + 1];

        for (int i = 0; i < users.length; i++) {
            updated[i] = users[i];
        }

        updated[users.length] = userId + "|" + password + "|" + name;

        saveFile(USERS_FILE, updated);
    }

    public boolean authenticate(String userId, String password)
            throws IOException, StorageFullException {

        String[] users = loadFile(USERS_FILE);

        for (int i = 0; i < users.length; i++) {
            String[] parts = users[i].split("\\|", -1);

            if (parts.length == 3
                    && parts[0].equals(userId)
                    && parts[1].equals(password)) {
                return true;
            }
        }

        return false;
    }

    public String[] getAllUsers()
            throws IOException, StorageFullException {

        return loadFile(USERS_FILE);
    }

    // =========================
    // CHAPTER MANAGEMENT
    // =========================

    public void addChapter(String chapterId, String title,
                           String description)
            throws IOException, InvalidInputException,
            StorageFullException {

        validateFields(chapterId, title, description);

        String[] chapters = loadFile(CHAPTERS_FILE);

        for (int i = 0; i < chapters.length; i++) {
            String[] parts = chapters[i].split("\\|", -1);

            if (parts[0].equals(chapterId)) {
                throw new InvalidInputException(
                        "Chapter ID already exists.");
            }
        }

        if (chapters.length >= MAX_RECORDS) {
            throw new StorageFullException("Chapter storage is full.");
        }

        String[] updated = new String[chapters.length + 1];

        for (int i = 0; i < chapters.length; i++) {
            updated[i] = chapters[i];
        }

        updated[chapters.length] =
                chapterId + "|" + title + "|" + description;

        saveFile(CHAPTERS_FILE, updated);
    }

    public String[] getAllChapters()
            throws IOException, StorageFullException {

        return loadFile(CHAPTERS_FILE);
    }

    public String findChapterById(String chapterId)
            throws IOException, StorageFullException,
            QuizNotFoundException {

        String[] chapters = loadFile(CHAPTERS_FILE);

        for (int i = 0; i < chapters.length; i++) {
            String[] parts = chapters[i].split("\\|", -1);

            if (parts[0].equals(chapterId)) {
                return chapters[i];
            }
        }

        throw new QuizNotFoundException("Chapter not found.");
    }

    // =========================
    // QUIZ MANAGEMENT
    // =========================

    public void addQuiz(String quizId, String title, String chapterId)
            throws IOException, InvalidInputException,
            StorageFullException, QuizNotFoundException {

        validateFields(quizId, title, chapterId);

        findChapterById(chapterId);

        String[] records = loadFile(QUIZZES_FILE);

        if (idExists(records, quizId, "QUIZ")) {
            throw new InvalidInputException(
                    "Quiz ID already exists.");
        }

        if (records.length >= MAX_RECORDS) {
            throw new StorageFullException("Quiz storage is full.");
        }

        String[] updated = new String[records.length + 1];

        for (int i = 0; i < records.length; i++) {
            updated[i] = records[i];
        }

        updated[records.length] =
                "QUIZ|" + quizId + "|" + title + "|" + chapterId;

        saveFile(QUIZZES_FILE, updated);
    }

    public String[] getAllQuizzes()
            throws IOException, StorageFullException {

        String[] records = loadFile(QUIZZES_FILE);

        int count = 0;

        for (int i = 0; i < records.length; i++) {
            if (records[i].startsWith("QUIZ|")) {
                count++;
            }
        }

        String[] quizzes = new String[count];
        int index = 0;

        for (int i = 0; i < records.length; i++) {
            if (records[i].startsWith("QUIZ|")) {
                quizzes[index] = records[i];
                index++;
            }
        }

        return quizzes;
    }

    public String findQuizById(String quizId)
            throws IOException, StorageFullException,
            QuizNotFoundException {

        String[] records = loadFile(QUIZZES_FILE);

        for (int i = 0; i < records.length; i++) {
            String[] parts = records[i].split("\\|", -1);

            if (parts.length > 1
                    && parts[0].equals("QUIZ")
                    && parts[1].equals(quizId)) {
                return records[i];
            }
        }

        throw new QuizNotFoundException("Quiz not found.");
    }

    // =========================
    // QUESTION MANAGEMENT
    // =========================

    public void addQuestion(String questionId, String quizId,
                            String questionText,
                            String optionA, String optionB,
                            String optionC, String optionD,
                            String correctAnswer)
            throws IOException, InvalidInputException,
            StorageFullException, QuizNotFoundException {

        validateFields(questionId, quizId, questionText,
                optionA, optionB, optionC, optionD, correctAnswer);

        if (!correctAnswer.equalsIgnoreCase("A")
                && !correctAnswer.equalsIgnoreCase("B")
                && !correctAnswer.equalsIgnoreCase("C")
                && !correctAnswer.equalsIgnoreCase("D")) {

            throw new InvalidInputException(
                    "Correct answer must be A, B, C or D.");
        }

        findQuizById(quizId);

        String[] records = loadFile(QUIZZES_FILE);

        for (int i = 0; i < records.length; i++) {
            String[] parts = records[i].split("\\|", -1);

            if (parts.length > 1
                    && parts[0].equals("QUESTION")
                    && parts[1].equals(questionId)) {

                throw new InvalidInputException(
                        "Question ID already exists.");
            }
        }

        if (records.length >= MAX_RECORDS) {
            throw new StorageFullException("Question storage is full.");
        }

        String[] updated = new String[records.length + 1];

        for (int i = 0; i < records.length; i++) {
            updated[i] = records[i];
        }

        updated[records.length] =
                "QUESTION|" + questionId + "|" + quizId + "|"
                + questionText + "|" + optionA + "|" + optionB
                + "|" + optionC + "|" + optionD + "|"
                + correctAnswer.toUpperCase();

        saveFile(QUIZZES_FILE, updated);
    }

    public String[] getQuestionsForQuiz(String quizId)
            throws IOException, StorageFullException {

        String[] records = loadFile(QUIZZES_FILE);

        int count = 0;

        for (int i = 0; i < records.length; i++) {
            String[] parts = records[i].split("\\|", -1);

            if (parts.length > 2
                    && parts[0].equals("QUESTION")
                    && parts[2].equals(quizId)) {
                count++;
            }
        }

        String[] questions = new String[count];
        int index = 0;

        for (int i = 0; i < records.length; i++) {
            String[] parts = records[i].split("\\|", -1);

            if (parts.length > 2
                    && parts[0].equals("QUESTION")
                    && parts[2].equals(quizId)) {
                questions[index] = records[i];
                index++;
            }
        }

        return questions;
    }
}
