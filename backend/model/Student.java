package model;

public class Student extends User {
    public Student(String id, String name, String password) {
        super(id, name, password);
    }

    @Override
    public String getRolePermissions() {
        return "CAN_READ_CHAPTER,CAN_TAKE_QUIZ,CAN_USE_AI";
    }
}
