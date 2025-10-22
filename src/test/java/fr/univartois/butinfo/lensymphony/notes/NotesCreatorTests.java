package fr.univartois.butinfo.lensymphony.notes;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;

/**
 * Tests for the NotesCreator singleton, an implementation of AbstractNoteFactory.
 * Validates that the factory methods correctly create the intended note types,
 * implementing the Decorator and Composite patterns.
 */
class NotesCreatorTests {

    private NotesCreator factory;

    private NoteValue quarterNoteValue;
    private NotePitch c4Pitch;
    private Note baseNote;

    /**
     * Set up the factory and common dependencies before each test.
     */
    @BeforeEach
    void setUp() {
        this.factory = NotesCreator.getInstance(); // Uses the singleton
        this.quarterNoteValue = NoteValue.QUARTER;
        this.c4Pitch = NotePitch.of(PitchClass.C, 4);
        // Create a base note for decorator/composite tests
        this.baseNote = this.factory.createNote(this.c4Pitch, this.quarterNoteValue);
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
    /**
     * Tests the creation of a DottedNote decorator.
     */
    @Test
    void testCreateDottedNote() {
        Note dottedNote = this.factory.createDottedNote(this.baseNote);

        assertNotNull(dottedNote, "Created dotted note should not be null.");
        assertInstanceOf(DottedNote.class, dottedNote, "Object should be an instance of DottedNote.");
    }

    /**
     * Tests the creation of a TiedNote composite object.
     */
    @Test
    void testCreateTiedNotes() {
        List<Note> notesToTie = List.of(this.baseNote, this.baseNote);

        Note tiedNote = this.factory.createTiedNotes(notesToTie);
        assertNotNull(tiedNote, "Created tied note should not be null.");
        assertInstanceOf(TiedNote.class, tiedNote, "Object should be an instance of TiedNote (Composite).");
    }

    /**
     * Tests the creation of a FermataNote decorator.
     */
    @Test
    void testCreateFermataOn() {
        Note fermataNote = this.factory.createFermataOn(this.baseNote);


        assertNotNull(fermataNote, "Created fermata note should not be null.");
        assertInstanceOf(FermataNote.class, fermataNote, "Object should be an instance of FermataNote.");
    }

}
