package com.robby.notes.api;

import com.robby.notes.core.NotesService;
import com.robby.notes.model.Note;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notes")
@RequiredArgsConstructor
public class NotesController {

    public final NotesService notesService;

    @GetMapping("/hello")
    public String hello() {
        return notesService.hello();
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public Note createNote(
        @RequestBody Note note,
        @AuthenticationPrincipal User user
    ) {
        note.setAuthor(user.getUsername());
        return notesService.save(note);
    }

    @GetMapping("/{id}")
    public Note getNote(
        @PathVariable Long id,
        @AuthenticationPrincipal User user
    ) {
        return notesService.getById(id, user.getUsername());
    }

    @GetMapping("/shared/{shareId}")
    public Note getSharedNote(
        @PathVariable Long shareId,
        @RequestHeader(name = "enc-key") String key
    ) {
        return notesService.getByIdAndKey(shareId, key);
    }
}
