package model;

public class QuizQuestion {
    private String questionId;
    private String chapterId;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctOption;
    private String explanation;

    public QuizQuestion(String questionId, String chapterId, String questionText,
                        String optionA, String optionB, String optionC, String optionD,
                        String correctOption, String explanation) {
        this.questionId = questionId;
        this.chapterId = chapterId;
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctOption = correctOption;
        this.explanation = explanation;
    }

    public String getQuestionId() { return questionId; }
    public String getChapterId() { return chapterId; }
    public String getQuestionText() { return questionText; }
    public String getOptionA() { return optionA; }
    public String getOptionB() { return optionB; }
    public String getOptionC() { return optionC; }
    public String getOptionD() { return optionD; }
    public String getCorrectOption() { return correctOption; }
    public String getExplanation() { return explanation; }

    public String toFileString() {
        return questionId + "|" + chapterId + "|" + questionText + "|" +
               optionA + "|" + optionB + "|" + optionC + "|" + optionD + "|" +
               correctOption + "|" + explanation;
    }
}
