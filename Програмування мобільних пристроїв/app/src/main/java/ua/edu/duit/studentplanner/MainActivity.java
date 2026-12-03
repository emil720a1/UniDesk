package ua.edu.duit.studentplanner;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public final class MainActivity extends Activity implements TaskAdapter.Actions {
    private static final int FILTER_ALL = 0;
    private static final int FILTER_OPEN = 1;
    private static final int FILTER_DONE = 2;

    private TaskRepository repository;
    private TaskAdapter adapter;
    private TextView countView;
    private TextView emptyView;
    private Spinner filterSpinner;
    private List<StudentTask> allTasks = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        repository = new TaskRepository(this);
        countView = findViewById(R.id.taskCount);
        emptyView = findViewById(R.id.emptyMessage);
        filterSpinner = findViewById(R.id.filterSpinner);
        ListView taskList = findViewById(R.id.taskList);
        Button addButton = findViewById(R.id.addTaskButton);

        adapter = new TaskAdapter(this, this);
        taskList.setAdapter(adapter);
        taskList.setEmptyView(emptyView);
        ArrayAdapter<CharSequence> filters = ArrayAdapter.createFromResource(this,
                R.array.task_filters, android.R.layout.simple_spinner_item);
        filters.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filterSpinner.setAdapter(filters);
        filterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                renderTasks();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
        addButton.setOnClickListener(view -> showTaskEditor(null));
        refreshTasks();
    }

    @Override
    protected void onDestroy() {
        if (repository != null) repository.close();
        super.onDestroy();
    }

    @Override
    public void onTaskSelected(StudentTask task) {
        String dueDate = task.getDueDate().isEmpty()
                ? getString(R.string.no_due_date) : task.getDueDate();
        String description = task.getDescription().isEmpty()
                ? "Опис не додано" : task.getDescription();
        new AlertDialog.Builder(this)
                .setTitle(task.getTitle())
                .setMessage(task.getSubject() + "\nТермін: " + dueDate + "\n\n" + description
                        + "\n\nСтатус: " + (task.isDone() ? "Виконано" : "У процесі"))
                .setNeutralButton(R.string.edit, (dialog, which) -> showTaskEditor(task))
                .setNegativeButton(R.string.delete, (dialog, which) -> confirmDelete(task))
                .setPositiveButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onCompletionChanged(StudentTask task, boolean done) {
        StudentTask changed = new StudentTask(task.getId(), task.getTitle(), task.getSubject(),
                task.getDueDate(), task.getDescription(), done);
        repository.saveTask(changed, (saved, error) -> {
            if (isFinishing() || isDestroyed()) return;
            if (error != null) showError(error);
            refreshTasks();
        });
    }

    private void refreshTasks() {
        repository.loadTasks((tasks, error) -> {
            if (isFinishing() || isDestroyed()) return;
            if (error != null) {
                showError(error);
                return;
            }
            allTasks = tasks;
            renderTasks();
        });
    }

    private void renderTasks() {
        if (adapter == null || filterSpinner == null) return;
        int selectedFilter = filterSpinner.getSelectedItemPosition();
        List<StudentTask> visible = new ArrayList<>();
        int completed = 0;
        for (StudentTask task : allTasks) {
            if (task.isDone()) completed++;
            if (selectedFilter == FILTER_ALL
                    || (selectedFilter == FILTER_OPEN && !task.isDone())
                    || (selectedFilter == FILTER_DONE && task.isDone())) {
                visible.add(task);
            }
        }
        adapter.setTasks(visible);
        countView.setText(getResources().getQuantityString(R.plurals.task_count,
                allTasks.size(), allTasks.size(), completed));
        emptyView.setVisibility(visible.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showTaskEditor(StudentTask original) {
        boolean editing = original != null;
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        int horizontal = dp(24);
        form.setPadding(horizontal, dp(8), horizontal, 0);
        EditText title = field(R.string.title_hint, original == null ? "" : original.getTitle());
        EditText subject = field(R.string.subject_hint,
                original == null ? "" : original.getSubject());
        EditText dueDate = field(R.string.due_date_hint,
                original == null ? "" : original.getDueDate());
        EditText description = field(R.string.description_hint,
                original == null ? "" : original.getDescription());
        description.setMinLines(2);
        description.setGravity(android.view.Gravity.TOP);
        form.addView(title);
        form.addView(subject);
        form.addView(dueDate);
        form.addView(description);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(editing ? R.string.edit : R.string.add_task)
                .setView(form)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> saveTask(dialog, original, title, subject,
                        dueDate, description)));
        dialog.show();
    }

    private EditText field(int hint, String value) {
        EditText field = new EditText(this);
        field.setSingleLine(hint != R.string.description_hint);
        field.setHint(hint);
        field.setText(value);
        field.setTextColor(Color.BLACK);
        field.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return field;
    }

    private void saveTask(AlertDialog dialog, StudentTask original, EditText title,
                          EditText subject, EditText dueDate, EditText description) {
        String titleValue = title.getText().toString().trim();
        String subjectValue = subject.getText().toString().trim();
        String dateValue = dueDate.getText().toString().trim();
        String descriptionValue = description.getText().toString().trim();
        String error = TaskValidator.validate(titleValue, subjectValue, dateValue,
                descriptionValue);
        if (error != null) {
            int message = switch (error) {
                case "title" -> R.string.validation_title;
                case "subject" -> R.string.validation_subject;
                case "description" -> R.string.validation_description;
                default -> R.string.validation_date;
            };
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            return;
        }

        long id = original == null ? 0 : original.getId();
        boolean done = original != null && original.isDone();
        StudentTask task = new StudentTask(id, titleValue, subjectValue, dateValue,
                descriptionValue, done);
        repository.saveTask(task, (saved, failure) -> {
            if (isFinishing() || isDestroyed()) return;
            if (failure != null) {
                showError(failure);
                return;
            }
            dialog.dismiss();
            Toast.makeText(this, R.string.task_saved, Toast.LENGTH_SHORT).show();
            refreshTasks();
        });
    }

    private void confirmDelete(StudentTask task) {
        new AlertDialog.Builder(this)
                .setMessage(R.string.delete_confirmation)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        repository.deleteTask(task.getId(), (deleted, error) -> {
                            if (isFinishing() || isDestroyed()) return;
                            if (error != null) {
                                showError(error);
                                return;
                            }
                            Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show();
                            refreshTasks();
                        }))
                .show();
    }

    private void showError(Exception error) {
        Toast.makeText(this, "Не вдалося виконати операцію: " + error.getMessage(),
                Toast.LENGTH_LONG).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
