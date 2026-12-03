package ua.edu.duit.studentplanner;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class TaskRepository {
    interface Result<T> {
        void onComplete(T value, Exception error);
    }

    private final TaskDbHelper database;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    TaskRepository(Context context) {
        database = new TaskDbHelper(context.getApplicationContext());
    }

    void loadTasks(Result<List<StudentTask>> result) {
        execute(database::getTasks, result);
    }

    void saveTask(StudentTask task, Result<Boolean> result) {
        execute(() -> {
            if (task.getId() == 0) {
                database.insertTask(task.getTitle(), task.getSubject(), task.getDueDate(),
                        task.getDescription());
            } else if (database.updateTask(task) == 0) {
                throw new IllegalStateException("Завдання вже не існує");
            }
            return true;
        }, result);
    }

    void deleteTask(long id, Result<Boolean> result) {
        execute(() -> {
            if (database.deleteTask(id) == 0) {
                throw new IllegalStateException("Завдання вже видалено");
            }
            return true;
        }, result);
    }

    void close() {
        executor.execute(database::close);
        executor.shutdown();
    }

    private <T> void execute(Callable<T> operation, Result<T> result) {
        executor.execute(() -> {
            T value = null;
            Exception failure = null;
            try {
                value = operation.call();
            } catch (Exception error) {
                failure = error;
            }
            T completedValue = value;
            Exception completedFailure = failure;
            mainHandler.post(() -> result.onComplete(completedValue, completedFailure));
        });
    }
}
