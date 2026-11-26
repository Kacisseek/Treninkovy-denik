package com.example.treninkdenik;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.treninkdenik.database.DbHelper;
import com.example.treninkdenik.model.Profil;

// Obrazovka s profilem uživatele (jméno, hmotnost, výška).
public class ProfilActivity extends AppCompatActivity {

    private EditText etJmeno, etHmotnost, etVyska;
    private DbHelper db;
    private Profil profil; // uložený profil, nebo null, když ještě žádný není

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etJmeno = findViewById(R.id.etJmeno);
        etHmotnost = findViewById(R.id.etHmotnost);
        etVyska = findViewById(R.id.etVyska);
        Button btnUlozit = findViewById(R.id.btnUlozit);

        db = new DbHelper(this);

        // Když už je profil uložený, vyplníme jím políčka.
        profil = db.nactiProfil();
        if (profil != null) {
            etJmeno.setText(profil.getJmeno());
            etHmotnost.setText(String.valueOf(profil.getHmotnost()));
            etVyska.setText(String.valueOf(profil.getVyska()));
        }

        btnUlozit.setOnClickListener(v -> ulozProfil());
    }

    private void ulozProfil() {
        String jmeno = etJmeno.getText().toString().trim();
        // Čárku nahradíme tečkou, ať jde zadat 80,5 i 80.5.
        String hmotnostText = etHmotnost.getText().toString().trim().replace(',', '.');
        String vyskaText = etVyska.getText().toString().trim().replace(',', '.');

        // Kontrola jména.
        if (jmeno.isEmpty()) {
            etJmeno.setError("Zadej své jméno");
            return;
        }

        // Kontrola hmotnosti: musí jít převést na číslo a být v rozsahu.
        double hmotnost;
        try {
            hmotnost = Double.parseDouble(hmotnostText);
        } catch (NumberFormatException e) {
            etHmotnost.setError("Zadej hmotnost jako číslo");
            return;
        }
        // Zápis !(a && b) zachytí i nesmyslné hodnoty typu NaN.
        if (!(hmotnost >= 20 && hmotnost <= 400)) {
            etHmotnost.setError("Hmotnost musí být mezi 20 a 400 kg");
            return;
        }

        // Stejná kontrola výšky.
        double vyska;
        try {
            vyska = Double.parseDouble(vyskaText);
        } catch (NumberFormatException e) {
            etVyska.setError("Zadej výšku jako číslo");
            return;
        }
        if (!(vyska >= 100 && vyska <= 250)) {
            etVyska.setError("Výška musí být mezi 100 a 250 cm");
            return;
        }

        // Když profil už existuje, použijeme jeho id (úprava), jinak 0 (nový).
        int id = 0;
        if (profil != null) {
            id = profil.getId();
        }
        db.ulozProfil(new Profil(id, jmeno, hmotnost, vyska));

        // Znovu načteme profil, aby měl id. Jinak by další uložení
        // vytvořilo druhý profil místo úpravy.
        profil = db.nactiProfil();

        Toast.makeText(this, "Profil byl uložen", Toast.LENGTH_SHORT).show();
    }
}