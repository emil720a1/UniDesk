package ua.edu.duit.studentplanner;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

final class TaskDbHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "student_tasks.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_TASKS = "tasks";

    TaskDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_TASKS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "title TEXT NOT NULL, "
                + "subject TEXT NOT NULL, "
                + "due_date TEXT NOT NULL DEFAULT '', "
                + "description TEXT NOT NULL DEFAULT '', "
                + "is_done INTEGER NOT NULL DEFAULT 0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("No migration path from database version "
                + oldVersion + " to " + newVersion);
    }

    List<StudentTask> getTasks() {
        List<StudentTask> tasks = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(TABLE_TASKS, null, null, null,
                null, null, "is_done ASC, id DESC")) {
            while (cursor.moveToNext()) {
                tasks.add(new StudentTask(
                        cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("subject")),
                        cursor.getString(cursor.getColumnIndexOrThrow("due_date")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("is_done")) == 1));
            }
        }
        return tasks;
    }

    long insertTask(String title, String subject, String dueDate, String description) {
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("subject", subject);
        values.put("due_date", dueDate);
        values.put("description", description);
        return getWritableDatabase().insertOrThrow(TABLE_TASKS, null, values);
    }

    int updateTask(StudentTask task) {
        ContentValues values = new ContentValues();
        values.put("title", task.getTitle());
        values.put("subject", task.getSubject());
        values.put("due_date", task.getDueDate());
        values.put("description", task.getDescription());
        values.put("is_done", task.isDone() ? 1 : 0);
        return getWritableDatabase().update(TABLE_TASKS, values, "id = ?",
                new String[]{Long.toString(task.getId())});
    }

    int deleteTask(long id) {
        return getWritableDatabase().delete(TABLE_TASKS, "id = ?",
                new String[]{Long.toString(id)});
    }
}
