package com.example.gestionnarenotes;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    public interface OnNoteClickListener {
        void onClick(Note note);
        void onDoubleClick(Note note);
    }

    private List<Note> notes;
    private OnNoteClickListener listener;

    public NoteAdapter(List<Note> notes, OnNoteClickListener listener) {
        this.notes = notes;
        this.listener = listener;
    }

    @Override
    public NoteViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(NoteViewHolder holder, int position) {
        Note note = notes.get(position);
        holder.titre.setText(note.getTitre());
        holder.date.setText(note.getDate());

        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(24f);
        drawable.setColor(Color.parseColor(note.getCouleur()));
        holder.itemView.setBackground(drawable);

        holder.iconFavori.setVisibility(note.isFavori() ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            private int clickCount = 0;
            @Override
            public void onClick(View v) {
                clickCount++;
                if (clickCount == 1) {
                    v.postDelayed(() -> {
                        if (clickCount == 1) listener.onClick(note);
                        else listener.onDoubleClick(note);
                        clickCount = 0;
                    }, 300);
                }
            }
        });
    }

    @Override
    public int getItemCount() { return notes.size(); }

    public void setNotes(List<Note> notes) {
        this.notes = notes;
        notifyDataSetChanged();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView titre, date;
        ImageView iconFavori;

        NoteViewHolder(View itemView) {
            super(itemView);
            titre = itemView.findViewById(R.id.textTitre);
            date = itemView.findViewById(R.id.textDate);
            iconFavori = itemView.findViewById(R.id.iconFavori);
        }
    }
}