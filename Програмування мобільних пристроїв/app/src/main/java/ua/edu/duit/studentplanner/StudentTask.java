package ua.edu.duit.studentplanner;

public final class StudentTask {
    private final long id;
    private final String title;
    private final String subject;
    private final String dueDate;
    private final String description;
    private final boolean done;

    public StudentTask(long id, String title, String subject, String dueDate,
                       String description, boolean done) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.dueDate = dueDate;
        this.description = description;
        this.done = done;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getSubject() { return subject; }
    public String getDueDate() { return dueDate; }
    public String getDescription() { return description; }
    public boolean isDone() { return done; }
}
