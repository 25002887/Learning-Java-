package model;

public class Chapter {
    private String chapterId;
    private String title;
    private String notes;
    private String exercisePrompt;
    private String exerciseAnswer;

    public Chapter(String chapterId, String title, String notes, String exercisePrompt, String exerciseAnswer) {
        this.chapterId = chapterId;
        this.title = title;
        this.notes = notes;
        this.exercisePrompt = exercisePrompt;
        this.exerciseAnswer = exerciseAnswer;
    }

    public String getChapterId() { return chapterId; }
    public String getTitle() { return title; }
    public String getNotes() { return notes; }
    public String getExercisePrompt() { return exercisePrompt; }
    public String getExerciseAnswer() { return exerciseAnswer; }

    public String toFileString() {
        return chapterId + "|" + title + "|" + notes + "|" + exercisePrompt + "|" + exerciseAnswer;
    }
}
