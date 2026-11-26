package com.example.treninkdenik;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// Uvítací obrazovka s hlavním menu. Spouští se jako první.
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btnKatalog = findViewById(R.id.btnKatalog);
        Button btnProfil = findViewById(R.id.btnProfil);

        // Každé tlačítko otevře svou obrazovku.
        btnKatalog.setOnClickListener(v ->
                startActivity(new Intent(this, KatalogCvikuActivity.class)));
        btnProfil.setOnClickListener(v ->
                startActivity(new Intent(this, ProfilActivity.class)));
    }
}