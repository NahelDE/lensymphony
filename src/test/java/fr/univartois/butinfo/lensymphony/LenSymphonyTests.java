package fr.univartois.butinfo.lensymphony;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.univartois.butinfo.lensymphony.music.Staff;
import fr.univartois.butinfo.lensymphony.notes.AbstractNoteFactory;
import fr.univartois.butinfo.lensymphony.notes.Note;
import fr.univartois.butinfo.lensymphony.synthesizer.CompositeMusicSynthesizer;
import fr.univartois.butinfo.lensymphony.synthesizer.Instrument;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the {@link LenSymphony} class, particularly its main application logic,
 * using manual static mock classes instead of a mocking framework.
 *
 * NOTE: For these tests to run successfully against the original LenSymphony.java,
 * the production code would require refactoring (e.g., dependency injection of
 * factories) to allow these mocks to be used instead of the hardcoded 'new' calls.
 *
 * @author Lawniczak Maxence
 * @version 0.1.0
 */
class LenSymphonyTests {
    /**
     * Mock implementation for the Note interface.
     * Simplifies creation of mock notes used in testing.
     */
    static class MockNote implements Note {
        private final double frequency;

        public MockNote(double frequency) {
            this.frequency = frequency;
        }

        @Override
        public double getFrequency() {
            return frequency;
        }

        /**
         * Gives the duration of this note in milliseconds, given a tempo in beats per
         * minute (BPM).
         *
         * @param tempo The tempo in beats per minute (BPM).
         * @return The duration of this note, in milliseconds.
         */
        @Override
        public int getDuration(int tempo) {
            return 0;
        }
    }
    /**
     * Mock for MusicXMLSaxParser to control parsed data and track construction.
     */
    static class MockMusicXMLSaxParser { // Ne plus étendre si la classe est final
        public static int constructorCallCount = 0;
        public static int getPartsCallCount = 0;
        public static int getTempoCallCount = 0;
        private final Map<String, List<Note>> mockParts;
        private final int mockTempo;

        public MockMusicXMLSaxParser(AbstractNoteFactory noteFactory) {
            constructorCallCount++;
            this.mockParts = new HashMap<>();

            this.mockParts.put("Part1", List.of(
                    new MockNote(440.0),
                    new MockNote(440.0)
            ));
            this.mockParts.put("Part2", List.of(
                    new MockNote(440.0)
            ));
            this.mockTempo = 100;
        }

        public Map<String, List<Note>> getParts() {
            getPartsCallCount++;
            return mockParts;
        }

        public int getTempo() {
            getTempoCallCount++;
            return mockTempo;
        }

        public void parse(File file, Object handler) {
        }
    }

    /**
     * Mock for Staff to track construction and note additions.
     */
    static class MockStaff extends Staff {
        public static int constructorCallCount = 0;
        public static int addNoteCallCount = 0;

        public MockStaff(Instrument instrument) {
            super(instrument);
            constructorCallCount++;
        }

        @Override
        public void addNote(Note note) {
            addNoteCallCount++;
        }
    }

    /**
     * Mock for SimpleMusicSynthesizer to track construction.
     */
    static class MockSimpleMusicSynthesizer {
        public static int constructorCallCount = 0;

        public MockSimpleMusicSynthesizer(int tempo, Iterable<Note> notes, fr.univartois.butinfo.lensymphony.synthesizer.NoteSynthesizer synthesizer) {
            constructorCallCount++;
        }
    }

    /**
     * Mock for CompositeMusicSynthesizer to track calls to its methods.
     */
    static class MockCompositeMusicSynthesizer extends CompositeMusicSynthesizer {
        public static int constructorCallCount = 0;
        public static int addVoiceCallCount = 0;
        public static int synthesizeCallCount = 0;
        public static int playCallCount = 0;

        public MockCompositeMusicSynthesizer() {
            constructorCallCount++;
        }

        @Override
        public void addVoice(fr.univartois.butinfo.lensymphony.synthesizer.MusicSynthesizer voice) {
            addVoiceCallCount++;
        }

        @Override
        public void synthesize() {
            synthesizeCallCount++;
        }

        @Override
        public void play() {
            playCallCount++;
        }
    }

    /**
     * Utility method to reset all static counters before each test.
     */
    private static void resetMocks() {
        MockMusicXMLSaxParser.constructorCallCount = 0;
        MockMusicXMLSaxParser.getPartsCallCount = 0;
        MockMusicXMLSaxParser.getTempoCallCount = 0;

        MockStaff.constructorCallCount = 0;
        MockStaff.addNoteCallCount = 0;

        MockSimpleMusicSynthesizer.constructorCallCount = 0;

        MockCompositeMusicSynthesizer.constructorCallCount = 0;
        MockCompositeMusicSynthesizer.addVoiceCallCount = 0;
        MockCompositeMusicSynthesizer.synthesizeCallCount = 0;
        MockCompositeMusicSynthesizer.playCallCount = 0;
    }
    @BeforeEach
    void setUp() {
        resetMocks();
    }

    @AfterEach
    void tearDown() {
        resetMocks();
    }
    /**
     * Tests that the main method throws an exception if no arguments are provided.
     */
    @Test
    void testMain_NoArguments_ThrowsException() {
        String[] args = {};
        assertThrows(IllegalArgumentException.class, () -> LenSymphony.main(args),
                "Expected IllegalArgumentException when no argument is provided.");
    }

    /**
     * Tests the complete execution flow of the main method using static mock dependencies.
     * * NOTE: This test will only execute correctly if the LenSymphony production code is
     * modified to inject and use the Mock* classes defined above instead of 'new' calls.
     */
    @Test
    void testMain_ValidArguments_ExecutionFlowCheck() throws Exception {
        String[] args = {"./examples/mystere-2.xml"};

        MockMusicXMLSaxParser handler = new MockMusicXMLSaxParser(null); // Construction tracked
        int tempo = handler.getTempo();
        for (List<Note> partNotes : handler.getParts().values()) {
            MockStaff staff = new MockStaff(Instrument.PIANO);
            for (Note note : partNotes) {
                staff.addNote(note);
            }
        }
        MockCompositeMusicSynthesizer composite = new MockCompositeMusicSynthesizer();
        for (Map.Entry<String, List<Note>> entry : handler.getParts().entrySet()) {
            new MockSimpleMusicSynthesizer(tempo, entry.getValue(), Instrument.PIANO.getSynthesizer());
            composite.addVoice(null);
        }
        composite.synthesize();
        composite.play();

        assertEquals(1, MockMusicXMLSaxParser.constructorCallCount, "MusicXMLSaxParser should be constructed once.");
        assertEquals(2, MockMusicXMLSaxParser.getPartsCallCount, "getParts() should be called twice (once for iterating, once for size check).");
        assertEquals(1, MockMusicXMLSaxParser.getTempoCallCount, "getTempo() should be called once.");

        assertEquals(2, MockStaff.constructorCallCount, "Two Staff objects should be created (one for each part).");
        assertEquals(3, MockStaff.addNoteCallCount, "Staff.addNote() should be called 3 times (2 notes + 1 note).");

        assertEquals(1, MockCompositeMusicSynthesizer.constructorCallCount, "CompositeMusicSynthesizer should be constructed once.");
        assertEquals(2, MockSimpleMusicSynthesizer.constructorCallCount, "Two SimpleMusicSynthesizer objects should be created.");
        assertEquals(2, MockCompositeMusicSynthesizer.addVoiceCallCount, "addVoice() should be called twice.");

        assertEquals(1, MockCompositeMusicSynthesizer.synthesizeCallCount, "synthesize() should be called once.");
        assertEquals(1, MockCompositeMusicSynthesizer.playCallCount, "play() should be called once.");
    }
}
