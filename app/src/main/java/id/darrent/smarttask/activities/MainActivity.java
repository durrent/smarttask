package id.darrent.smarttask.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import id.darrent.smarttask.R;
import id.darrent.smarttask.adapter.TaskAdapter;
import id.darrent.smarttask.model.Task;
import id.darrent.smarttask.repository.TaskRepository;
import id.darrent.smarttask.utils.PreferenceManager;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerTask;
    FloatingActionButton fabAdd;
    EditText edtSearch;
    TextView txtDashboard;
    RadioGroup rgFilter;
    LinearLayout layoutEmpty;
    SwitchCompat switchTheme;

    TaskRepository repository;
    TaskAdapter adapter;
    PreferenceManager prefManager;

    List<Task> originalList = new ArrayList<>();
    List<Task> filteredList = new ArrayList<>();

    private String currentSearchText = "";
    private int currentFilterId = R.id.rbAll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerTask = findViewById(R.id.recyclerTask);
        fabAdd = findViewById(R.id.fabAdd);
        edtSearch = findViewById(R.id.edtSearch);
        txtDashboard = findViewById(R.id.txtDashboard);
        rgFilter = findViewById(R.id.rgFilter);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        switchTheme = findViewById(R.id.switchTheme);

        repository = new TaskRepository(this);
        prefManager = new PreferenceManager(this);

        switchTheme.setChecked(prefManager.isDarkMode());
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefManager.setDarkMode(isChecked);
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        recyclerTask.setLayoutManager(new LinearLayoutManager(this));

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddTaskActivity.class)));

        setupSearch();
        setupFilter();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        originalList = repository.getAllTasks();
        applyFilters();
        updateDashboard();
    }

    private void setupSearch() {
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchText = s.toString();
                applyFilters();
            }

            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilter() {
        rgFilter.setOnCheckedChangeListener((group, checkedId) -> {
            currentFilterId = checkedId;
            applyFilters();
        });
    }

    private void applyFilters() {
        filteredList.clear();

        for (Task t : originalList) {
            boolean matchesSearch = t.getTitle().toLowerCase().contains(currentSearchText.toLowerCase());
            boolean matchesFilter = true;

            if (currentFilterId == R.id.rbPending) {
                matchesFilter = !t.isCompleted();
            } else if (currentFilterId == R.id.rbDone) {
                matchesFilter = t.isCompleted();
            }

            if (matchesSearch && matchesFilter) {
                filteredList.add(t);
            }
        }

        if (filteredList.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            recyclerTask.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            recyclerTask.setVisibility(View.VISIBLE);
        }

        adapter = new TaskAdapter(this, filteredList);
        recyclerTask.setAdapter(adapter);
    }

    private void updateDashboard() {
        int done = 0;
        for (Task t : originalList) {
            if (t.isCompleted()) done++;
        }
        txtDashboard.setText(
                "Total: " + originalList.size() +
                        " | Done: " + done +
                        " | Pending: " + (originalList.size() - done)
        );
    }
}