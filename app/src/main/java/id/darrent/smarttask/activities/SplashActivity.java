package id.darrent.smarttask.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import id.darrent.smarttask.R;

public class SplashActivity extends AppCompatActivity {

    private Object layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(id.darrent.smarttask.R.layout.activity_splash);

        // Delay 2 detik lalu masuk MainActivity
        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish(); // biar tidak bisa back ke splash

        }, 2000);
    }
}