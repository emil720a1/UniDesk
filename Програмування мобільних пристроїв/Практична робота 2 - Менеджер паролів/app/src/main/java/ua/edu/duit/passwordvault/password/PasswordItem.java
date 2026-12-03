package ua.edu.duit.passwordvault.password;

public final class PasswordItem {
    private final String id;
    private final String service;
    private final String username;
    private final String password;
    private final String note;

    public PasswordItem(String id, String service, String username, String password, String note) {
        this.id = id;
        this.service = service;
        this.username = username;
        this.password = password;
        this.note = note;
    }

    public String getId() {
        return id;
    }

    public String getService() {
        return service;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getNote() {
        return note;
    }
}
