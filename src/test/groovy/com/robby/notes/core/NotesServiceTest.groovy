package com.robby.notes.core

import com.robby.notes.model.Note
import com.robby.notes.repository.NotesRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.access.AccessDeniedException
import spock.lang.Specification

@SpringBootTest
class NotesServiceTest extends Specification {

    @Autowired
    NotesRepository notesRepository

    NotesService notesService

    def setup() {
        notesService = new NotesService(notesRepository)
    }

    def cleanup() {
        notesRepository.deleteAll()
    }

    def "test hello method"() {
        when:
        def result = notesService.hello()

        then:
        result == "Hello, Notes API!"
    }

    def "should be able to save a note"() {
        given:
        def note = new Note(content: "Test Note")

        when:
        def actualNote = notesService.save(note)
        def saveNotes = notesRepository.findAll()

        then:
        actualNote != null
        actualNote.id != null
        actualNote.content == "Test Note"
        1 == saveNotes.size()
        saveNotes[0].id != null
        saveNotes[0].content == "Test Note"
    }

    def "should be able to save an encrypted note"() {
        given:
        def note = new Note(content: "Test Note", encrypted: true)

        when:
        def actualNote = notesService.save(note)
        def saveNotes = notesRepository.findAll()

        then:
        actualNote != null
        actualNote.id != null
        actualNote.content != "Test Note" // Content should be encrypted
        actualNote.encrypted == true
        1 == saveNotes.size()
        saveNotes[0].id != null
        saveNotes[0].content != "Test Note" // Content should be encrypted
        saveNotes[0].encrypted == true
    }

    def "should be able to retrieve a note by id"() {
        given:
        def note = new Note(content: "Test Note", author: "user")
        def savedNote = notesService.save(note)

        when:
        def retrievedNote = notesService.getById(savedNote.id, "user")

        then:
        retrievedNote != null
        retrievedNote.id == savedNote.id
        retrievedNote.content == "Test Note"
    }

    def "should be able to retrieve an encrypted note by id"() {
        given:
        def note = new Note(content: "Test Note", encrypted: true, author: "user")
        def savedNote = notesService.save(note)

        when:
        def retrievedNote = notesService.getById(savedNote.id, "user")

        then:
        retrievedNote != null
        retrievedNote.id == savedNote.id
        retrievedNote.content == "Test Note" // Content should be decrypted
        retrievedNote.encrypted == true
    }

    def "should throw an exception when retrieving a note with wrong author"() {
        given:
        def note = new Note(content: "Test Note", author: "user1")
        def savedNote = notesService.save(note)

        when:
        notesService.getById(savedNote.id, "user2")

        then:
        def e = thrown(AccessDeniedException)
        e.message == "Access denied"
    }

    def "should be able to retrieve an encrypted note by key"() {
        given:
        def note = new Note(content: "Test Note", encrypted: true)
        def savedNote = notesService.save(note)

        when:
        def retrievedNote = notesService.getByIdAndKey(savedNote.id, savedNote.encryptionKey)

        then:
        retrievedNote != null
        retrievedNote.id == savedNote.id
        retrievedNote.content == "Test Note" // Content should be decrypted
        retrievedNote.encrypted == true
    }
}
