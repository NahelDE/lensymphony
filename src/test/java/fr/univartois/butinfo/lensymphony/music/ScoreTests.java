package fr.univartois.butinfo.lensymphony.music;

import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.Instrument;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Unit tests for the {@link Score} class, verifying proper initialization and note aggregation logic.
 * <p>
 * This test class uses minimal, self-contained fake implementations ({@link FakeNote} and
 * {@link FakeStaff}) to isolate and test the business logic of the {@code Score} class
 * without external dependencies like Mockito.
 * </p>
 */
class ScoreTests {
    /**
     * Fake implementation of the {@link Note} interface for testing purposes.
     * This class primarily serves as a verifiable object to ensure notes are correctly
     * collected and ordered.
     */
    // Fake dependencies to avoid mockito use
    private static class FakeNote implements Note {
        private final String id;

        public FakeNote(String id) {
            this.id = id;
        }

        @Override
        public double getFrequency() { return 0.0; }

        @Override
        public int getDuration(int tempo) { return 0; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            FakeNote fakeNote = (FakeNote) o;
            return id.equals(fakeNote.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }
    }

    /**
     * Fake implementation of the {@link Staff} class, which must be {@code Iterable<Note>}
     * to satisfy the requirement in {@link Score#getAllNotes()}.
     */
    private static class FakeStaff extends Staff implements Iterable<Note> {
        private final List<Note> notes = new ArrayList<>();

        public FakeStaff(Instrument instrument, Note... initialNotes) {
            super(instrument);
            this.notes.addAll(Arrays.asList(initialNotes));
        }

        @Override
        public void addNote(Note note) {
            this.notes.add(note);
        }

        @Override
        public Iterator<Note> iterator() {
            return notes.iterator();
        }

        public List<Note> getNotes() {
            return notes;
        }
    }

    private FakeNote note1;
    private FakeNote note2;
    private FakeNote note3;

    private List<Staff> testStaves;
    private int testTempo = 90;

    /**
     * Sets up real fake objects before each test.
     */
    @BeforeEach
    void setUp() {
        note1 = new FakeNote("A4");
        note2 = new FakeNote("B4");
        note3 = new FakeNote("C5");

        Staff staff1 = new FakeStaff(Instrument.PIANO, note1, note2);
        Staff staff2 = new FakeStaff(Instrument.VIOLIN, note3);

        testStaves = Arrays.asList(staff1, staff2);
    }

    /**
     * Tests that the constructor initializes the tempo and staves correctly,
     * and that getters return the initialized values.
     */
    @Test
    void testConstructorAndGetters() {
        Score score = new Score(testTempo, testStaves);

        assertNotNull(score, "The Score object should be instantiated.");
        assertEquals(testTempo, score.getTempo(), "getTempo() should return the initialized tempo.");
        assertEquals(2, score.getStaves().size(), "getStaves() should return the correct number of staves.");

        assertSame(testStaves, score.getStaves(), "getStaves() should return the original list reference.");
    }

    /**
     * Tests that the Score handles an empty list of staves gracefully.
     */
    @Test
    void testEmptyStavesList() {
        List<Staff> emptyStaves = Collections.emptyList();
        Score score = new Score(testTempo, emptyStaves);
        assertNotNull(score, "Score should still be instantiated with an empty list.");
        assertTrue(score.getStaves().isEmpty(), "getStaves() should return an empty list.");
    }

    /**
     * Tests that {@link Score#getAllNotes()} correctly combines notes from multiple staves
     * in the correct sequence (Staff1 notes, then Staff2 notes, etc.).
     * Expected sequence: [Note1, Note2, Note3]
     */
    @Test
    void testGetAllNotes_multipleStaves() {
        Score score = new Score(testTempo, testStaves);

        List<Note> allNotes = score.getAllNotes();

        assertEquals(3, allNotes.size(), "The total number of notes should be 3.");

        assertSame(note1, allNotes.get(0), "First note must be the first note of Staff 1.");
        assertSame(note2, allNotes.get(1), "Second note must be the second note of Staff 1.");
        assertSame(note3, allNotes.get(2), "Third note must be the first note of Staff 2.");
    }

    /**
     * Tests that {@link Score#getAllNotes()} returns an empty list when all staves are empty.
     */
    @Test
    void testGetAllNotes_stavesAreEmpty() {
        Staff staff1 = new FakeStaff(Instrument.PIANO);
        Staff staff2 = new FakeStaff(Instrument.VIOLIN);
        List<Staff> staves = Arrays.asList(staff1, staff2);

        Score score = new Score(testTempo, staves);

        List<Note> allNotes = score.getAllNotes();

        assertTrue(allNotes.isEmpty(), "The list of notes should be empty when staves contain no notes.");
    }

    /**
     * Tests that {@link Score#getAllNotes()} handles the scenario where the Score itself contains no staves.
     */
    @Test
    void testGetAllNotes_noStaves() {
        List<Staff> emptyStaves = Collections.emptyList();
        Score score = new Score(testTempo, emptyStaves);

        List<Note> allNotes = score.getAllNotes();

        assertTrue(allNotes.isEmpty(), "The list of notes should be empty when no staves exist.");
    }
}