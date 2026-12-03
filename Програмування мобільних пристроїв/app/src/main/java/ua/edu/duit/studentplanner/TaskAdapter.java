package ua.edu.duit.studentplanner;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

final class TaskAdapter extends BaseAdapter {
    interface Actions {
        void onTaskSelected(StudentTask task);
        void onCompletionChanged(StudentTask task, boolean done);
    }

    private final LayoutInflater inflater;
    private final Actions actions;
    private final List<StudentTask> tasks = new ArrayList<>();

    TaskAdapter(Context context, Actions actions) {
        inflater = LayoutInflater.from(context);
        this.actions = actions;
    }

    void setTasks(List<StudentTask> tasks) {
        this.tasks.clear();
        this.tasks.addAll(tasks);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() { return tasks.size(); }

    @Override
    public StudentTask getItem(int position) { return tasks.get(position); }

    @Override
    public long getItemId(int position) { return getItem(position).getId(); }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView == null
                ? inflater.inflate(R.layout.row_task, parent, false) : convertView;
        StudentTask task = getItem(position);
        TextView title = row.findViewById(R.id.taskTitle);
        TextView meta = row.findViewById(R.id.taskMeta);
        CheckBox done = row.findViewById(R.id.taskDone);
        title.setText(task.getTitle());
        title.setPaintFlags(task.isDone()
                ? title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
                : title.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        String dueDate = task.getDueDate().isEmpty()
                ? row.getContext().getString(R.string.no_due_date) : task.getDueDate();
        meta.setText(task.getSubject() + " · " + dueDate);
        done.setOnCheckedChangeListener(null);
        done.setChecked(task.isDone());
        done.setOnCheckedChangeListener((button, checked) ->
                actions.onCompletionChanged(task, checked));
        row.setOnClickListener(view -> actions.onTaskSelected(task));
        return row;
    }
}
