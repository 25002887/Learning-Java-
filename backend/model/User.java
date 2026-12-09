package model;

public abstract class User {
    private String id;
    private String name;
    private String password;

    public User(String id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }

    // Abstract method: forces Lecturer and Student to implement their own version
    public abstract String getRolePermissions();

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getPassword() { return password; }

    // Format for saving to users.txt
    public String toFileString() {
        return getClass().getSimpleName().toUpperCase() + "|" + id + "|" + name + "|" + password;
    }
}


