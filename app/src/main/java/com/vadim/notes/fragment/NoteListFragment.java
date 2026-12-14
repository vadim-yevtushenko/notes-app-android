package com.vadim.notes.fragment;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.vadim.notes.R;
import com.vadim.notes.fragment.adapter.NotesRVAdapter;
import com.vadim.notes.model.Note;
import com.vadim.notes.model.NoteTag;
import com.vadim.notes.repo.NoteDB;

import java.util.List;

public class NoteListFragment extends Fragment {

    private NoteDB noteDb;
    private NotesRVAdapter adapter;
    private EditText etSearch;
    private TextView tvEmpty;
    private NoteTag selectedTag = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_note_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        noteDb = new NoteDB(requireContext());
        etSearch = view.findViewById(R.id.etSearch);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        ChipGroup chipGroup = view.findViewById(R.id.chipGroupFilter);
        RecyclerView rvNotes = view.findViewById(R.id.rvNotes);
        FloatingActionButton fabAdd = view.findViewById(R.id.fabAddNote);

        adapter = new NotesRVAdapter(new NotesRVAdapter.OnNoteActionListener() {
            @Override
            public void onNoteClick(Note note) {
                NoteFragment fragment = NoteFragment.newInstanceForView(note.getId());
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .addToBackStack(null)
                        .commit();
            }

            @Override
            public void onNoteDelete(Note note) {
                confirmDeleteDialog(note);
            }
        });

        rvNotes.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvNotes.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshNotes();
            }
        });

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipBusiness) {
                selectedTag = NoteTag.BUSINESS;
            } else if (id == R.id.chipPersonal) {
                selectedTag = NoteTag.PERSONAL;
            } else if (id == R.id.chipImportant) {
                selectedTag = NoteTag.IMPORTANT;
            } else {
                selectedTag = null;
            }
            refreshNotes();
        });

        fabAdd.setOnClickListener(v -> {
            NoteFragment fragment = NoteFragment.newInstanceForCreate();
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshNotes();
    }

    private void refreshNotes() {
        String query = etSearch.getText().toString();
        List<Note> filteredNotes = noteDb.searchNotes(query, selectedTag);
        adapter.setNotes(filteredNotes);
        tvEmpty.setVisibility(filteredNotes.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void confirmDeleteDialog(Note note) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Видалення нотатки")
                .setMessage("Ви дійсно хочете видалити \"" + note.getTitle() + "\"?")
                .setPositiveButton("Видалити", (dialog, which) -> {
                    noteDb.deleteNote(note.getId());
                    refreshNotes();
                    Toast.makeText(requireContext(), "Нотатку видалено", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Скасувати", null)
                .show();
    }
}