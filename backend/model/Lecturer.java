package model;

public class Lecturer extends User {
    public Lecturer(String id, String name, String password) {
        super(id, name, password); // Calls the parent User constructor
    }

    @Override
    public String getRolePermissions() {
        return "CAN_CREATE_QUIZ,CAN_EDIT_CHAPTER";
    }
}
