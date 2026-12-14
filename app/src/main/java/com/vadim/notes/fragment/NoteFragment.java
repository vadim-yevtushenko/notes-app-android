package com.vadim.notes.fragment;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.vadim.notes.R;
import com.vadim.notes.model.Note;
import com.vadim.notes.model.NoteTag;
import com.vadim.notes.repo.NoteDB;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class NoteFragment extends Fragment {

    private static final String ARG_NOTE_ID = "arg_note_id";
    private static final String ARG_EDIT_MODE = "arg_edit_mode";
    private static final String STATE_EDIT_MODE = "state_edit_mode";

    private NoteDB noteDB;
    private TextView tvDate;
    private EditText etTitle, etContent;
    private RadioGroup rgTags;
    private RadioButton rbBusiness, rbPersonal, rbImportant;
    private Button btnAction;

    private Drawable defaultTitleBg;
    private Drawable defaultContentBg;

    private long noteId = -1L;
    private boolean isEditMode = false;
    private Date currentCreatedAt;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

    public static NoteFragment newInstanceForView(long noteId) {
        NoteFragment fragment = new NoteFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_NOTE_ID, noteId);
        args.putBoolean(ARG_EDIT_MODE, false);
        fragment.setArguments(args);
        return fragment;
    }

    public static NoteFragment newInstanceForCreate() {
        NoteFragment fragment = new NoteFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_NOTE_ID, -1L);
        args.putBoolean(ARG_EDIT_MODE, true);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_note, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        noteDB = new NoteDB(requireContext());
        tvDate = view.findViewById(R.id.tvDate);
        etTitle = view.findViewById(R.id.etTitle);
        etContent = view.findViewById(R.id.etContent);
        rgTags = view.findViewById(R.id.rgTags);
        rbBusiness = view.findViewById(R.id.rbBusiness);
        rbPersonal = view.findViewById(R.id.rbPersonal);
        rbImportant = view.findViewById(R.id.rbImportant);
        btnAction = view.findViewById(R.id.btnAction);
        Button btnBack = view.findViewById(R.id.btnBack);

        defaultTitleBg = etTitle.getBackground();
        defaultContentBg = etContent.getBackground();

        if (getArguments() != null) {
            noteId = getArguments().getLong(ARG_NOTE_ID, -1L);
            isEditMode = getArguments().getBoolean(ARG_EDIT_MODE, false);
        }

        if (savedInstanceState != null) {
            isEditMode = savedInstanceState.getBoolean(STATE_EDIT_MODE, isEditMode);
        }

        if (noteId != -1L) {
            loadNoteData();
        } else {
            currentCreatedAt = Calendar.getInstance().getTime();
            tvDate.setText("Нова нотатка");
        }

        applyMode(isEditMode);

        btnAction.setOnClickListener(v -> {
            if (!isEditMode) {
                isEditMode = true;
                applyMode(true);
                etTitle.requestFocus();
            } else {
                saveNote();
            }
        });

        btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());
    }

    private void loadNoteData() {
        Note note = noteDB.getNoteById(noteId);
        if (note != null) {
            etTitle.setText(note.getTitle());
            etContent.setText(note.getContent());
            currentCreatedAt = note.getCreatedAt();
            if (currentCreatedAt != null) {
                tvDate.setText("Створено: " + dateFormat.format(currentCreatedAt));
            }

            switch (note.getTag()) {
                case BUSINESS:
                    rgTags.check(R.id.rbBusiness);
                    break;
                case IMPORTANT:
                    rgTags.check(R.id.rbImportant);
                    break;
                default:
                    rgTags.check(R.id.rbPersonal);
                    break;
            }
        }
    }

    private void applyMode(boolean editable) {
        etTitle.setEnabled(editable);
        etContent.setEnabled(editable);

        for (int i = 0; i < rgTags.getChildCount(); i++) {
            rgTags.getChildAt(i).setEnabled(editable);
        }

        if (editable) {
            btnAction.setText("Save");
            etTitle.setBackground(defaultTitleBg);
            etContent.setBackground(defaultContentBg);
        } else {
            btnAction.setText("Edit");
            etTitle.setBackgroundColor(Color.TRANSPARENT);
            etContent.setBackgroundColor(Color.TRANSPARENT);
        }
    }

    private void saveNote() {
        String title = etTitle.getText().toString().trim();
        String content = etContent.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Введіть заголовок");
            return;
        }

        NoteTag selectedTag = NoteTag.PERSONAL;
        int checkedId = rgTags.getCheckedRadioButtonId();
        if (checkedId == R.id.rbBusiness) {
            selectedTag = NoteTag.BUSINESS;
        } else if (checkedId == R.id.rbImportant) {
            selectedTag = NoteTag.IMPORTANT;
        }

        Note note = Note.builder()
                .id(noteId)
                .title(title)
                .content(content)
                .tag(selectedTag)
                .createdAt(currentCreatedAt != null ? currentCreatedAt : Calendar.getInstance().getTime())
                .build();

        if (noteId == -1L) {
            noteId = noteDB.insertNote(note);
            Toast.makeText(requireContext(), "Нотатку створено", Toast.LENGTH_SHORT).show();
        } else {
            noteDB.updateNote(note);
            Toast.makeText(requireContext(), "Зміни збережено", Toast.LENGTH_SHORT).show();
        }

        isEditMode = false;
        applyMode(false);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_EDIT_MODE, isEditMode);
    }
}