import java.util.ArrayList;
import java.util.List;

public class DataManager {

    // ------------------------------------------------------------------
    // Data classes
    // ------------------------------------------------------------------
    public static class Question {
        public final int id;
        public final String topic;          // e.g. "Arrays", "Repetition"
        public final String text;
        public final String[] options;      // null or empty for short-answer questions
        public final String correctAnswer;  // option letter (A/B/C/D) or short text

        public Question(int id, String topic, String text, String[] options, String correctAnswer) {
            this.id = id;
            this.topic = topic;
            this.text = text;
            this.options = options;
            this.correctAnswer = correctAnswer;
        }

        public boolean isMultipleChoice() {
            return options != null && options.length > 0;
        }

        public String display() {
            StringBuilder sb = new StringBuilder(text);
            if (isMultipleChoice()) {
                for (int i = 0; i < options.length; i++) {
                    sb.append("\n   ").append((char) ('A' + i)).append(". ").append(options[i]);
                }
            }
            return sb.toString();
        }
    }

    /** One graded answer. */
    public static class GradedAnswer {
        public final Question question;
        public final String studentAnswer;
        public final boolean correct;

        public GradedAnswer(Question question, String studentAnswer, boolean correct) {
            this.question = question;
            this.studentAnswer = studentAnswer;
            this.correct = correct;
        }
    }

    /** Result of a whole quiz. */
    public static class QuizResult {
        public final List<GradedAnswer> answers = new ArrayList<>();
        public int score = 0;

        public int total() { return answers.size(); }

        public double percentage() {
            return total() == 0 ? 0 : (score * 100.0) / total();
        }

        public List<GradedAnswer> wrongAnswers() {
            List<GradedAnswer> wrong = new ArrayList<>();
            for (GradedAnswer a : answers) {
                if (!a.correct) wrong.add(a);
            }
            return wrong;
        }

        public String grade() {
            double p = percentage();
            if (p >= 90) return "Excellent";
            if (p >= 70) return "Good";
            if (p >= 50) return "Pass - keep practising";
            return "Needs more revision";
        }
    }

    // ------------------------------------------------------------------
    // Question bank
    // ------------------------------------------------------------------
    private final List<Question> questionBank = new ArrayList<>();

    public DataManager() {
        loadSampleQuestions();
    }

    public void addQuestion(Question q) {
        questionBank.add(q);
    }

    public List<String> getTopics() {
        List<String> topics = new ArrayList<>();
        for (Question q : questionBank) {
            if (!topics.contains(q.topic)) topics.add(q.topic);
        }
        return topics;
    }

    public List<Question> getQuestionsByTopic(String topic) {
        List<Question> result = new ArrayList<>();
        for (Question q : questionBank) {
            if (q.topic.equalsIgnoreCase(topic)) result.add(q);
        }
        return result;
    }

    // ------------------------------------------------------------------
    // Auto-grading logic
    // ------------------------------------------------------------------

    /** Grades a single answer. Ignores case and extra spaces. */
    public boolean gradeAnswer(Question q, String studentAnswer) {
        if (studentAnswer == null) return false;
        return normalize(studentAnswer).equals(normalize(q.correctAnswer));
    }

    /**
     * Grades a whole quiz. studentAnswers[i] belongs to questions.get(i).
     */
    public QuizResult gradeQuiz(List<Question> questions, String[] studentAnswers) {
        QuizResult result = new QuizResult();
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String answer = (i < studentAnswers.length) ? studentAnswers[i] : "";
            boolean correct = gradeAnswer(q, answer);
            if (correct) result.score++;
            result.answers.add(new GradedAnswer(q, answer, correct));
        }
        return result;
    }

    /** Removes spaces/semicolons and lowercases so "A", " a " and "int[] x;" style answers match fairly. */
    private String normalize(String s) {
        return s.trim().toLowerCase().replaceAll("\\s+", "").replace(";", "");
    }

    /** For MCQ: true only if the input is a single valid option letter (A, B, C...). Short-answer: any non-empty text. */
    public boolean isValidAnswer(Question q, String input) {
        if (input == null || input.trim().isEmpty()) return false;
        if (!q.isMultipleChoice()) return true;
        String s = input.trim().toUpperCase();
        if (s.length() != 1) return false;
        int idx = s.charAt(0) - 'A';
        return idx >= 0 && idx < q.options.length;
    }

    /** Text version of the correct answer, e.g. "B. 3" - used when asking the AI to explain. */
    public String correctAnswerText(Question q) {
        if (q.isMultipleChoice() && q.correctAnswer.length() == 1) {
            int idx = Character.toUpperCase(q.correctAnswer.charAt(0)) - 'A';
            if (idx >= 0 && idx < q.options.length) {
                return q.correctAnswer.toUpperCase() + ". " + q.options[idx];
            }
        }
        return q.correctAnswer;
    }

    // ------------------------------------------------------------------
    // Sample questions (replace / extend with your team's content)
    // ------------------------------------------------------------------
    private void loadSampleQuestions() {
        // ARRAYS
        addQuestion(new Question(1, "Arrays",
                "What is the index of the FIRST element in a Java array?",
                new String[]{"0", "1", "-1", "It depends on the size"}, "A"));
        addQuestion(new Question(2, "Arrays",
                "Given int[] nums = {4, 8, 15, 16}; what is nums.length?",
                new String[]{"3", "4", "15", "16"}, "B"));
        addQuestion(new Question(3, "Arrays",
                "Given int[] nums = {4, 8, 15, 16}; what does nums[2] return?",
                new String[]{"8", "16", "15", "Error"}, "C"));
        addQuestion(new Question(4, "Arrays",
                "Which exception is thrown when you access nums[10] on an array of size 4?",
                null, "ArrayIndexOutOfBoundsException"));

        // REPETITION (LOOPS)
        addQuestion(new Question(5, "Repetition",
                "How many times does this loop run? for (int i = 0; i < 5; i++)",
                new String[]{"4", "5", "6", "Infinite"}, "B"));
        addQuestion(new Question(6, "Repetition",
                "Which loop always runs its body at least once?",
                new String[]{"for", "while", "do-while", "for-each"}, "C"));
        addQuestion(new Question(7, "Repetition",
                "What is the final value of sum? int sum = 0; for (int i = 1; i <= 3; i++) sum += i;",
                null, "6"));
    }
}

