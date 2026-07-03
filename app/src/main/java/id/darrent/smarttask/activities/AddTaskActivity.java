package id.darrent.smarttask.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;

import id.darrent.smarttask.model.Task;
import id.darrent.smarttask.repository.TaskRepository;
import id.darrent.smarttask.R;
import id.darrent.smarttask.helper.ReminderHelper;
import id.darrent.smarttask.utils.SpeechParser;

public class AddTaskActivity extends AppCompatActivity {

    private EditText edtTitle, edtDesc, edtDate, edtTime, edtPriority, edtLocation;
    private Button btnSpeech, btnSave;

    private TaskRepository repository;
    private Calendar calendar;

    private final ActivityResultLauncher<Intent> speechLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {

                            ArrayList<String> data =
                                    result.getData().getStringArrayListExtra(
                                            RecognizerIntent.EXTRA_RESULTS);

                            if (data != null && !data.isEmpty()) {

                                String speechText = data.get(0);

                                // Simpan teks mentah ke deskripsi sebagai referensi
                                edtDesc.setText(speechText);

                                // Parse speech menjadi field-field terpisah
                                SpeechParser.ParsedResult parsed = SpeechParser.parse(speechText);

                                // Isi otomatis ke masing-masing EditText
                                if (!parsed.title.isEmpty())    edtTitle.setText(parsed.title);
                                if (!parsed.date.isEmpty())     edtDate.setText(parsed.date);
                                if (!parsed.time.isEmpty())     edtTime.setText(parsed.time);
                                if (!parsed.location.isEmpty()) edtLocation.setText(parsed.location);
                                edtPriority.setText(parsed.priority);

                                Toast.makeText(AddTaskActivity.this,
                                        "✅ Speech berhasil diparsing!", Toast.LENGTH_SHORT).show();

                            }

                        }

                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        initView();

        repository = new TaskRepository(this);

        calendar = Calendar.getInstance();

        setupPickers();

        setupSpeech();

        setupSave();
    }

    private void initView() {

        edtTitle = findViewById(R.id.edtTitle);
        edtDesc = findViewById(R.id.edtDesc);
        edtDate = findViewById(R.id.edtDate);
        edtTime = findViewById(R.id.edtTime);
        edtPriority = findViewById(R.id.edtPriority);
        edtLocation = findViewById(R.id.edtLocation);

        btnSpeech = findViewById(R.id.btnSpeech);
        btnSave = findViewById(R.id.btnSave);
    }

    private void setupPickers() {

        edtDate.setOnClickListener(v -> {

            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {

                        edtDate.setText(dayOfMonth + "/" + (month + 1) + "/" + year);

                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            dialog.show();
        });

        edtTime.setOnClickListener(v -> {

            TimePickerDialog dialog = new TimePickerDialog(
                    this,
                    (view, hourOfDay, minute) -> {

                        edtTime.setText(String.format("%02d:%02d", hourOfDay, minute));

                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
            );

            dialog.show();
        });
    }

    private void setupSpeech() {

        btnSpeech.setOnClickListener(v -> {

            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID");

            speechLauncher.launch(intent);
        });
    }

    private void setupSave() {

        btnSave.setOnClickListener(v -> {

            String title = edtTitle.getText().toString();

            if (title.isEmpty()) {
                edtTitle.setError("Judul wajib diisi");
                return;
            }

            Task task = new Task(
                    title,
                    edtDesc.getText().toString(),
                    edtDate.getText().toString(),
                    edtTime.getText().toString(),
                    edtPriority.getText().toString(),
                    edtLocation.getText().toString(),
                    false
            );

            repository.insert(task);

// AUTO REMINDER
            try {

                String[] timeParts = edtTime.getText().toString().split(":");

                int hour = Integer.parseInt(timeParts[0]);
                int minute = Integer.parseInt(timeParts[1]);

                ReminderHelper.setReminder(this, title, hour, minute, edtPriority.getText().toString());

            } catch (Exception e) {
                e.printStackTrace();
            }

            Toast.makeText(this, "Task & Reminder berhasil disimpan", Toast.LENGTH_SHORT).show();

            finish();
        });
    }
}