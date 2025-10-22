package fr.univartois.butinfo.lensymphony.notes;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@link FermataNote} class.
 *
 * These tests verify that the fermata correctly multiplies
 * the base note’s duration by 1.8 and preserves its frequency.
 *
 * @author Nahel
 */
public class FermataNoteTests {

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
        Note fermata = new FermataNote(base);
        assertEquals(440.0, fermata.getFrequency(),
                "The fermata note should keep the same frequency as the base note");
    }

    @Test
    void testDurationIsEightyPercentLonger() {
        Note base = new MockNote(440.0, 1000);
        Note fermata = new FermataNote(base);
        assertEquals(1800, fermata.getDuration(120),
                "The fermata note should last 1.8 times longer than the base note");
    }

    @Test
    void testDurationRounding() {
        // 333 * 1.8 = 599.4 → should round to 599
        Note base = new MockNote(440.0, 333);
        Note fermata = new FermataNote(base);
        assertEquals(599, fermata.getDuration(100),
                "The duration should be correctly rounded using Math.round()");
    }

    @Test
    void testMultipleDurations() {
        assertEquals(180, new FermataNote(new MockNote(440.0, 100)).getDuration(90));
        assertEquals(270, new FermataNote(new MockNote(440.0, 150)).getDuration(90));
        assertEquals(900, new FermataNote(new MockNote(440.0, 500)).getDuration(90));
    }

    @Test
    void testInnerNoteCannotBeNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            new FermataNote(null);
        }, "Creating a FermataNote with null should throw an exception");
    }
}
