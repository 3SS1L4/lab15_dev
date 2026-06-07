package com.example.lab15;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.lab15.classes.Etudiant;
import com.example.lab15.service.EtudiantService;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

/**
 * MainActivity : Pilote de l'application de gestion des étudiants.
 * Version synchronisée avec les IDs du layout activity_main.xml.
 */
public class MainActivity extends AppCompatActivity {

    private TextInputEditText inputNom, inputPrenom, inputSearchId;
    private MaterialButton btnSave, btnFind, btnRemove;
    private TextView displayResult;
    private EtudiantService etudiantService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Application des marges système (Design moderne "Edge-to-Edge")
        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        // Initialisation du service SQLite
        etudiantService = new EtudiantService(this);

        // Liaison des composants UI
        initUI();

        // Configuration des actions utilisateurs
        setupActions();

        // Test Logcat initial
        logDatabase();
    }

    private void initUI() {
        inputNom = findViewById(R.id.input_nom);
        inputPrenom = findViewById(R.id.input_prenom);
        inputSearchId = findViewById(R.id.input_search_id);
        btnSave = findViewById(R.id.btn_save);
        btnFind = findViewById(R.id.btn_find);
        btnRemove = findViewById(R.id.btn_remove);
        displayResult = findViewById(R.id.display_result);
    }

    private void setupActions() {
        // AJOUTER UN ETUDIANT
        btnSave.setOnClickListener(v -> {
            String nom = String.valueOf(inputNom.getText()).trim();
            String prenom = String.valueOf(inputPrenom.getText()).trim();

            if (nom.isEmpty() || prenom.isEmpty()) {
                toast("Veuillez remplir le nom et le prénom");
                return;
            }

            Etudiant etudiant = new Etudiant(nom.toUpperCase(), prenom);
            long newId = etudiantService.create(etudiant);

            if (newId != -1) {
                toast("✅ Succès ! ID : " + newId);
                clearInputs();
                logDatabase();
            } else {
                toast("❌ Erreur lors de l'enregistrement");
            }
        });

        // CHERCHER UN ETUDIANT
        btnFind.setOnClickListener(v -> {
            String idStr = String.valueOf(inputSearchId.getText()).trim();
            if (idStr.isEmpty()) {
                toast("Saisissez un ID pour chercher");
                return;
            }

            try {
                int id = Integer.parseInt(idStr);
                Etudiant e = etudiantService.findById(id);

                if (e != null) {
                    showResult(e.toString(), false);
                } else {
                    showResult("⚠️ Aucun étudiant avec l'ID " + id, true);
                }
            } catch (NumberFormatException e) {
                toast("ID invalide");
            }
        });

        // SUPPRIMER UN ETUDIANT
        btnRemove.setOnClickListener(v -> {
            String idStr = String.valueOf(inputSearchId.getText()).trim();
            if (idStr.isEmpty()) {
                toast("Saisissez un ID à supprimer");
                return;
            }

            try {
                int id = Integer.parseInt(idStr);
                if (etudiantService.delete(id)) {
                    toast("🗑️ Étudiant supprimé");
                    showResult("Données effacées", false);
                    inputSearchId.setText("");
                    logDatabase();
                } else {
                    toast("Impossible de supprimer : ID introuvable");
                }
            } catch (NumberFormatException e) {
                toast("ID invalide");
            }
        });
    }

    private void showResult(String text, boolean isError) {
        displayResult.setText(text);
        displayResult.setTextColor(getResources().getColor(isError ? android.R.color.holo_red_dark : android.R.color.black));
        
        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(500);
        displayResult.startAnimation(fadeIn);
    }

    private void clearInputs() {
        inputNom.setText("");
        inputPrenom.setText("");
        inputNom.requestFocus();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void logDatabase() {
        List<Etudiant> all = etudiantService.findAll();
        Log.d("LAB15_DATABASE", "--- Liste des Étudiants (" + all.size() + ") ---");
        for (Etudiant e : all) {
            Log.d("LAB15_DATABASE", e.toString());
        }
    }
}
