package fr.univartois.butinfo.lensymphony.notes;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TiedNoteTests {

    @Test
    void testConstructorRejectsNullOrEmptyList() {
        assertThrows(IllegalArgumentException.class, () -> new TiedNote(null));
        assertThrows(IllegalArgumentException.class, () -> new TiedNote(Collections.emptyList()));
    }

    @Test
    void testGetFrequencyReturnsFirstNoteFrequency() {
        NotePitch pitch = NotePitch.of(PitchClass.C, 4);
        Note n1 = new MusicalNote(pitch, NoteValue.QUARTER);
        Note n2 = new MusicalNote(pitch, NoteValue.EIGHTH);

        TiedNote tied = new TiedNote(Arrays.asList(n1, n2));

        assertEquals(n1.getFrequency(), tied.getFrequency(), 0.01);
    }

    @Test
    void testGetDurationSumsAllNotesDurations() {
        NotePitch pitch = NotePitch.of(PitchClass.D, 4);
        Note n1 = new MusicalNote(pitch, NoteValue.QUARTER); // 500 ms at 120 bpm
        Note n2 = new MusicalNote(pitch, NoteValue.EIGHTH);  // 250 ms at 120 bpm
        Note n3 = new MusicalNote(pitch, NoteValue.SIXTEENTH); // 125 ms at 120 bpm

        TiedNote tied = new TiedNote(Arrays.asList(n1, n2, n3));

        int total = n1.getDuration(120) + n2.getDuration(120) + n3.getDuration(120);
        assertEquals(total, tied.getDuration(120));
    }

    @Test
    void testAddAndRemoveNotes() {
        NotePitch pitch = NotePitch.of(PitchClass.F, 4);
        Note n1 = new MusicalNote(pitch, NoteValue.QUARTER);
        Note n2 = new MusicalNote(pitch, NoteValue.EIGHTH);

        TiedNote tied = new TiedNote(List.of(n1));
        tied.add(n2);

        assertEquals(2, tied.getTiedNotes().size());
        assertTrue(tied.getTiedNotes().contains(n1));
        assertTrue(tied.getTiedNotes().contains(n2));

        tied.remove(n1);
        assertEquals(1, tied.getTiedNotes().size());
        assertFalse(tied.getTiedNotes().contains(n1));
    }

    @Test
    void testGetFrequencyThrowsExceptionWhenEmpty() {
        TiedNote tied = new TiedNote(List.of(new MusicalNote(NotePitch.of(PitchClass.C, 4), NoteValue.QUARTER)));
        tied.remove(tied.getTiedNotes().get(0));
        assertThrows(IllegalStateException.class, tied::getFrequency);
    }

    @Test
    void testAddRejectsNullNote() {
        NotePitch pitch = NotePitch.of(PitchClass.C, 4);
        Note n1 = new MusicalNote(pitch, NoteValue.QUARTER);
        TiedNote tied = new TiedNote(List.of(n1));

        assertThrows(IllegalArgumentException.class, () -> tied.add(null),
                "Adding a null note should throw an IllegalArgumentException");
    }

}
