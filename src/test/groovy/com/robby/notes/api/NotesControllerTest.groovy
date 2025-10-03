package com.robby.notes.api


import com.robby.notes.model.Note
import com.robby.notes.repository.NotesRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import spock.lang.Specification

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NotesControllerTest extends Specification {

    @Autowired
    TestRestTemplate restTemplate

    @Autowired
    NotesRepository notesRepository

    def cleanup() {
        notesRepository.deleteAll()
    }

    def "test hello endpoint"() {
        expect:
        "Hello, Notes API!" == restTemplate
                .withBasicAuth("notesuser", "secret")
                .getForObject("/notes/hello", String.class)
    }

    def "should be able to save a note"() {
        given:
        def note = [title: "Test Note", content: "This is a test note."]

        when:
        def response = restTemplate
                .withBasicAuth("notesuser", "secret")
                .postForEntity("/notes", note, Note)
        def savedNote = notesRepository.findAll()[0]

        then:
        response.statusCode.value() == 201
        savedNote.title == "Test Note"
        savedNote.content == "This is a test note."
        savedNote.id != null
    }

    def "should be able to save an encrypted note"() {
        given:
        def note = [title: "Test Note", content: "This is a test note.", encrypted: true]

        when:
        def response = restTemplate
                .withBasicAuth("notesuser", "secret")
                .postForEntity("/notes", note, Note)
        def savedNote = notesRepository.findAll()[0]

        then:
        response.statusCode.value() == 201
        savedNote.title == "Test Note"
        savedNote.content != "This is a test note."
        savedNote.id != null
    }

    def "should be able to retrieve a note by id"() {
        given:
        def note = [title: "Test Note", content: "This is a test note."]
        def savedNote = restTemplate
                .withBasicAuth("notesuser", "secret")
                .postForEntity("/notes", note, Note)
        def noteId = savedNote.body.id

        when:
        def response = restTemplate
                .withBasicAuth("notesuser", "secret")
                .getForEntity("/notes/${noteId}", Note)

        then:
        response.statusCode.value() == 200
        response.body.title == "Test Note"
        response.body.content == "This is a test note."
    }

    def "should be able to retrieve an encrypted note by id"() {
        given:
        def note = [title: "Test Note", content: "This is a test note.", encrypted: true]
        def savedNote = restTemplate
                .withBasicAuth("notesuser", "secret")
                .postForEntity("/notes", note, Note)
        def noteId = savedNote.body.id

        when:
        def response = restTemplate
                .withBasicAuth("notesuser", "secret")
                .getForEntity("/notes/${noteId}", Note)

        then:
        savedNote.body.content != "This is a test note."
        response.statusCode.value() == 200
        response.body.title == "Test Note"
        response.body.content == "This is a test note."
    }

    def "should return 403 when accessing with wrong credentials"() {
        given:
        def note = [title: "Test Note", content: "This is a test note."]
        def savedNote = restTemplate
                .withBasicAuth("notesuser", "secret")
                .postForEntity("/notes", note, Note)
        def noteId = savedNote.body.id

        when:
        def response = restTemplate
                .withBasicAuth("notesuser2", "secret")
                .getForEntity("/notes/${noteId}", Note)

        then:
        response.statusCode.value() == 403
    }

    def "should return 401 when credentials are wrong"() {
        when:
        def response = restTemplate.getForEntity("/notes/1", Note)
        def response2 = restTemplate.postForEntity("/notes/", [], Note)

        then:
        response.statusCode.value() == 401
        response2.statusCode.value() == 401
    }

    def "should be able to retrieve an encrypted note by key"() {
        given:
        def note = [title: "Test Note", content: "This is a test note.", encrypted: true]
        def savedNote = restTemplate
                .withBasicAuth("notesuser", "secret")
                .postForEntity("/notes", note, Note)
        def noteId = savedNote.body.id
        def encryptionKey = savedNote.body.encryptionKey

        when:
        def headers = new HttpHeaders()
        headers.add("enc-key", encryptionKey)
        def response = restTemplate
                .exchange(
                        "/notes/shared/" + noteId,
                        HttpMethod.GET,
                        new HttpEntity<>(headers),
                        Note)

        then:
        savedNote.body.content != "This is a test note."
        response.statusCode.value() == 200
        response.body.title == "Test Note"
        response.body.content == "This is a test note."
    }

    def "should return 403 when accessing with wrong key"() {
        given:
        def note = [title: "Test Note", content: "This is a test note.", encrypted: true]
        def savedNote = restTemplate
                .withBasicAuth("notesuser", "secret")
                .postForEntity("/notes", note, Note)
        def noteId = savedNote.body.id
        def encryptionKey = savedNote.body.encryptionKey

        when:
        def headers = new HttpHeaders()
        headers.add("enc-key", encryptionKey + "wrong")
        def response = restTemplate
                .exchange(
                        "/notes/shared/" + noteId,
                        HttpMethod.GET,
                        new HttpEntity<>(headers),
                        Note)

        then:
        response.statusCode.value() == 401
    }
}