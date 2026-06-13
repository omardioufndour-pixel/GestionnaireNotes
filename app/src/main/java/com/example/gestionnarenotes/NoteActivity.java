package com.example.gestionnarenotes;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NoteActivity extends AppCompatActivity {

    private NoteDatabase db;
    private int noteId = -1;
    private String couleur;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note);

        db = new NoteDatabase(this);
        EditText editTitre = findViewById(R.id.editTitre);
        EditText editContenu = findViewById(R.id.editContenu);
        Button btnAction = findViewById(R.id.btnAction);

        noteId = getIntent().getIntExtra("id", -1);
        couleur = getIntent().getStringExtra("couleur");
        if (couleur == null) couleur = "#219653";

        if (noteId != -1) {
            editTitre.setText(getIntent().getStringExtra("titre"));
            editContenu.setText(getIntent().getStringExtra("contenu"));
            btnAction.setText("Modifier");
        } else {
            btnAction.setText("Créer");
        }

        findViewById(R.id.layoutNote).setBackgroundColor(
                Color.parseColor(couleur));

        btnAction.setOnClickListener(v -> {
            String titre = editTitre.getText().toString().trim();
            String contenu = editContenu.getText().toString().trim();

            if (titre.isEmpty() || contenu.isEmpty()) {
                Toast.makeText(this, "Titre et contenu requis", Toast.LENGTH_SHORT).show();
                return;
            }

            String date = new SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH)
                    .format(new Date());

            if (noteId == -1) {
                db.ajouterNote(new Note(-1, titre, contenu, couleur, false, date));
            } else {
                db.modifierNote(new Note(noteId, titre, contenu, couleur, false, date));
            }

            finish();
        });
    }
}