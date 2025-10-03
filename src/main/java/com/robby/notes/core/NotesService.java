package com.robby.notes.core;

import com.robby.notes.model.Note;
import com.robby.notes.repository.NotesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotesService {

    private final NotesRepository notesRepository;

    public String hello() {
        return "Hello, Notes API!";
    }

    public Note save(Note note) {
        log.info("Saving note: {}", note);

        if (isEncrypted(note)) {
            String key = generateRandomKey();
            note.setEncryptionKey(key);
            note.setContent(encryptString(note.getContent(), key));
        }

        log.info("Encrypted content: {}", note.getContent());

        notesRepository.save(note);
        return note;
    }

    public Note getById(Long id, String username) {
        log.info("Retrieving note with id: {}", id);

        final Note note = notesRepository.findById(id).orElse(null);

        if (note == null || !note.getAuthor().equals(username)) {
            throw new AccessDeniedException("Access denied");
        }

        if (isEncrypted(note)) {
            note.setContent(decryptString(note.getContent(), note.getEncryptionKey()));
        }

        return note;
    }

    public Note getByIdAndKey(Long id, String key) {
        log.info("Retrieving note with key");

        final Note note = notesRepository.findById(id).orElse(null);

        if (note == null || !note.getEncryptionKey().equals(key)) {
            log.error("key mismatch {} {}", note.getEncryptionKey(), key);
            throw new AccessDeniedException("Access denied");
        }

        if (isEncrypted(note)) {
            note.setContent(decryptString(note.getContent(), note.getEncryptionKey()));
        }

        return note;
    }

    private String encryptString(String input, String base64Key) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64Key);
            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            byte[] encryptedBytes = cipher.doFinal(input.getBytes());
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Encryption failed", e);
        }
    }

    private String decryptString(String input, String base64Key) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(base64Key);
            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            byte[] decodedBytes = Base64.getDecoder().decode(input);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            return new String(decryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Decryption failed", e);
        }
    }

    private String generateRandomKey() {
        byte[] key = new byte[16]; // 128-bit AES key
        new SecureRandom().nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }

    private static boolean isEncrypted(final Note note) {
        return note.getEncrypted() != null &&
            note.getEncrypted() &&
            note.getContent() != null;
    }
}
