package id.darrent.smarttask.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import id.darrent.smarttask.R;
import id.darrent.smarttask.activities.DetailTaskActivity;
import id.darrent.smarttask.model.Task;
import id.darrent.smarttask.repository.TaskRepository;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.Holder> {

    Context context;
    List<Task> list;
    TaskRepository repository;

    public TaskAdapter(Context context, List<Task> list) {
        this.context = context;
        this.list = list;
        this.repository = new TaskRepository(context);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_task, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {

        Task t = list.get(position);

        h.title.setText(t.getTitle());
        h.desc.setText(t.getDescription());
        h.time.setText(t.getDate() + " " + t.getTime());

        // PRIORITY COLOR
        if ("Sangat Penting".equals(t.getPriority())) {
            h.bar.setBackgroundColor(Color.RED);
        } else if ("Penting".equals(t.getPriority())) {
            h.bar.setBackgroundColor(Color.YELLOW);
        } else {
            h.bar.setBackgroundColor(Color.GREEN);
        }

        h.check.setChecked(t.isCompleted());

        h.check.setOnClickListener(v -> {
            t.setCompleted(h.check.isChecked());
            repository.update(t);
        });

        // 🔥 CLICK TASK → DETAIL
        h.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailTaskActivity.class);
            intent.putExtra("task", t);
            context.startActivity(intent);
        });

        // 🔥 ANIMATION
        h.itemView.startAnimation(android.view.animation.AnimationUtils.loadAnimation(context, R.anim.slide_up));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class Holder extends RecyclerView.ViewHolder {

        TextView title, desc, time;
        View bar;
        CheckBox check;

        public Holder(@NonNull View itemView) {
            super(itemView);

            title = itemView.findViewById(R.id.txtTitle);
            desc = itemView.findViewById(R.id.txtDesc);
            time = itemView.findViewById(R.id.txtDateTime);
            bar = itemView.findViewById(R.id.viewPriority);
            check = itemView.findViewById(R.id.checkComplete);
        }
    }
}