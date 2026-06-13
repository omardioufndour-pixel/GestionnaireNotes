package com.example.gestionnarenotes;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private NoteDatabase db;
    private NoteAdapter adapter;
    private List<Note> notes = new ArrayList<>();
    private boolean afficherFavoris = false;
    private LinearLayout layoutPalette;
    private boolean paletteVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new NoteDatabase(this);
        RecyclerView recycler = findViewById(R.id.recyclerNotes);
        TextView textAucune = findViewById(R.id.textAucuneNote);
        EditText editRecherche = findViewById(R.id.editRecherche);
        Button btnFavoris = findViewById(R.id.btnFavoris);
        layoutPalette = findViewById(R.id.layoutPalette);
        FloatingActionButton fab = findViewById(R.id.fabAjouter);

        adapter = new NoteAdapter(notes, new NoteAdapter.OnNoteClickListener() {
            @Override
            public void onClick(Note note) {
                Intent intent = new Intent(MainActivity.this, NoteActivity.class);
                intent.putExtra("id", note.getId());
                intent.putExtra("titre", note.getTitre());
                intent.putExtra("contenu", note.getContenu());
                intent.putExtra("couleur", note.getCouleur());
                startActivity(intent);
            }

            @Override
            public void onDoubleClick(Note note) {
                note.setFavori(!note.isFavori());
                db.modifierNote(note);
                chargerNotes();
            }
        });

        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        editRecherche.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) {
                String query = s.toString();
                notes.clear();
                notes.addAll(query.isEmpty() ? db.getToutesLesNotes() : db.rechercherNotes(query));
                adapter.setNotes(notes);
                textAucune.setVisibility(notes.isEmpty() ? View.VISIBLE : View.GONE);
            }
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        btnFavoris.setOnClickListener(v -> {
            afficherFavoris = !afficherFavoris;
            btnFavoris.setText(afficherFavoris ? "Toutes" : "Favoris");
            chargerNotes();
        });

        fab.setOnClickListener(v -> {
            paletteVisible = !paletteVisible;
            layoutPalette.setVisibility(paletteVisible ? View.VISIBLE : View.GONE);
        });

        int[] colorViews = {R.id.colorVert, R.id.colorRouge, R.id.colorBleu,
                R.id.colorJaune, R.id.colorOrange, R.id.colorGris};
        String[] colorValues = {"#219653", "#EB5757", "#2F80ED",
                "#F2C94C", "#F2994A", "#828282"};

        for (int i = 0; i < colorViews.length; i++) {
            final String couleur = colorValues[i];
            findViewById(colorViews[i]).setOnClickListener(v -> {
                layoutPalette.setVisibility(View.GONE);
                paletteVisible = false;
                Intent intent = new Intent(MainActivity.this, NoteActivity.class);
                intent.putExtra("couleur", couleur);
                startActivity(intent);
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerNotes();
    }

    private void chargerNotes() {
        notes.clear();
        notes.addAll(afficherFavoris ? db.getFavoris() : db.getToutesLesNotes());
        adapter.setNotes(notes);
        TextView textAucune = findViewById(R.id.textAucuneNote);
        textAucune.setVisibility(notes.isEmpty() ? View.VISIBLE : View.GONE);
    }
}