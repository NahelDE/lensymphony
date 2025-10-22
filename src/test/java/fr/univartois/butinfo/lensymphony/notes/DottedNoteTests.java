package fr.univartois.butinfo.lensymphony.notes;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@link DottedNote} class.
 */
public class DottedNoteTests {

    /**
     * A simple mock note used for testing purposes.
     */
    static class MockNote implements Note {
        private final double frequency;
        private final int duration;

        MockNote(double frequency, int duration) {
            this.frequency = frequency;
            this.duration = duration;
        }

        @Override
        public double getFrequency() {
            return frequency;
        }

        @Override
        public int getDuration(int tempo) {
            // tempo ignored for simplicity
            return duration;
        }
    }

    @Test
    void testFrequencyIsUnchanged() {
        Note base = new MockNote(440.0, 400);
        Note dotted = new DottedNote(base);
        assertEquals(440.0, dotted.getFrequency(),
                "The dotted note should keep the same frequency as the base note");
    }

    @Test
    void testDurationIsOneAndAHalfTimesBase() {
        Note base = new MockNote(440.0, 400);
        Note dotted = new DottedNote(base);
        assertEquals(600, dotted.getDuration(120),
                "The dotted note should last 1.5 times longer than the base note");
    }

    @Test
    void testDurationRounding() {
        // 333 * 1.5 = 499.5 → should round to 500
        Note base = new MockNote(440.0, 333);
        Note dotted = new DottedNote(base);
        assertEquals(500, dotted.getDuration(100),
                "The duration should be rounded correctly using Math.round()");
    }

    @Test
    void testMultipleDurations() {
        assertEquals(150, new DottedNote(new MockNote(440.0, 100)).getDuration(90));
        assertEquals(225, new DottedNote(new MockNote(440.0, 150)).getDuration(90));
        assertEquals(750, new DottedNote(new MockNote(440.0, 500)).getDuration(90));
    }
}
