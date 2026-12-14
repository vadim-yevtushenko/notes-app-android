package com.vadim.notes.model;
import android.graphics.Color;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NoteTag {
    BUSINESS("Бізнес", Color.parseColor("#1976D2")),
    PERSONAL("Особисте", Color.parseColor("#388E3C")),
    IMPORTANT("Важливе", Color.parseColor("#D32F2F"));

    private final String displayName;
    private final int color;

}