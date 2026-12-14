package com.vadim.notes.model;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Note {
    private long id;
    private String title;
    private String content;
    private NoteTag tag;
    private Date createdAt;
}
