package id.darrent.smarttask.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

import id.darrent.smarttask.R;
import id.darrent.smarttask.model.Task;
import id.darrent.smarttask.repository.TaskRepository;

public class DetailTaskActivity extends AppCompatActivity {

    EditText edtTitle, edtDesc;
    Button btnUpdate, btnDelete, btnTTS, btnMaps;

    Task task;
    TaskRepository repository;
    TextToSpeech textToSpeech;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_task);

        edtTitle = findViewById(R.id.edtTitle);
        edtDesc = findViewById(R.id.edtDesc);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnTTS = findViewById(R.id.btnTTS);
        btnMaps = findViewById(R.id.btnMaps);

        repository = new TaskRepository(this);

        task = (Task) getIntent().getSerializableExtra("task");

        if (task == null) {
            finish();
            return;
        }

        edtTitle.setText(task.getTitle());
        edtDesc.setText(task.getDescription());

        // Inisialisasi TextToSpeech
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech.setLanguage(new Locale("id", "ID"));
            }
        });

        // TTS Button
        btnTTS.setOnClickListener(v -> {
            String titleToSpeak = edtTitle.getText().toString();
            String descToSpeak = edtDesc.getText().toString();
            String locationToSpeak = task.getLocation() != null ? " di lokasi " + task.getLocation() : "";
            
            String text = "Tugas: " + titleToSpeak + ". Deskripsi: " + descToSpeak + locationToSpeak;
            textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        });

        // Maps Button
        btnMaps.setOnClickListener(v -> {
            String location = task.getLocation();
            if (location != null && !location.trim().isEmpty()) {
                Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(location));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps"); // Coba Google Maps dulu
                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    // Fallback jika tidak ada Gmaps (misal waze/lainnya)
                    Intent genericMapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                    startActivity(genericMapIntent);
                }
            } else {
                Toast.makeText(this, "Lokasi belum disetel untuk tugas ini", Toast.LENGTH_SHORT).show();
            }
        });

        // UPDATE
        btnUpdate.setOnClickListener(v -> {
            task.setTitle(edtTitle.getText().toString());
            task.setDescription(edtDesc.getText().toString());
            // Lokasi juga idealnya bisa diupdate, tapi untuk MVP kita update title/desc dulu
            repository.update(task);

            Toast.makeText(this, "Task diupdate", Toast.LENGTH_SHORT).show();
            finish();
        });

        // DELETE
        btnDelete.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Hapus Tugas")
                .setMessage("Apakah Anda yakin ingin menghapus tugas ini?")
                .setPositiveButton("Ya", (dialog, which) -> {
                    repository.delete(task);
                    Toast.makeText(this, "Task dihapus", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Tidak", null)
                .show();
        });
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }
}