package fr.univartois.butinfo.lensymphony.notes;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for the NotesCreator singleton, an implementation of AbstractNoteFactory.
 * Validates that the factory methods correctly create the intended note types.
 */
class NotesCreatorTest {

    private NotesCreator factory;

    private NoteValue quarterNoteValue;
    private NotePitch c4Pitch;

    /**
     * Set up the factory and common dependencies before each test.
     */
    @BeforeEach
    void setUp() {
        this.factory = NotesCreator.getInstance(); // Utilisation du singleton
        this.quarterNoteValue = NoteValue.QUARTER;
        this.c4Pitch = NotePitch.of(PitchClass.C, 4);
    }

    /**
     * Tests the creation of a Rest object.
     */
    @Test
    void testCreateRest() {
        Note rest = this.factory.createRest(this.quarterNoteValue);

        assertNotNull(rest, "Created rest should not be null.");
        assertInstanceOf(Rest.class, rest, "Object should be an instance of Rest.");
    }

    /**
     * Tests the creation of a standard MusicalNote object.
     */
    @Test
    void testCreateNote() {
        Note note = this.factory.createNote(this.c4Pitch, this.quarterNoteValue);

        assertNotNull(note, "Created note should not be null.");
        assertInstanceOf(MusicalNote.class, note, "Object should be an instance of MusicalNote.");
    }
}
