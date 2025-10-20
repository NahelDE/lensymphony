package fr.univartois.butinfo.lensymphony.notes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MusicalNoteTests {

    @Test
    void testConstructorRejectsNulls() {
        assertThrows(IllegalArgumentException.class, () -> new MusicalNote(null, NoteValue.QUARTER));
        assertThrows(IllegalArgumentException.class, () -> new MusicalNote(NotePitch.of(PitchClass.A, 4), null));
    }

    @Test
    void testGetFrequency() {
        NotePitch pitch = NotePitch.of(PitchClass.A, 4);
        MusicalNote note = new MusicalNote(pitch, NoteValue.QUARTER);

        assertEquals(440.0, note.getFrequency(), 0.01);
    }

    @Test
    void testGetDuration() {
        NotePitch pitch = NotePitch.of(PitchClass.C, 4);
        MusicalNote note = new MusicalNote(pitch, NoteValue.QUARTER);

        assertEquals(500, note.getDuration(120));
    }

    @Test
    void testGetters() {
        NotePitch pitch = NotePitch.of(PitchClass.E, 5);
        NoteValue value = NoteValue.EIGHTH;
        MusicalNote note = new MusicalNote(pitch, value);

        assertEquals(pitch, note.getPitch());
        assertEquals(value, note.getValue());
    }
}
