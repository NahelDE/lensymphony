package fr.univartois.butinfo.lensymphony.notes;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link Rest} class.
 *
 * These tests ensure that a Rest behaves correctly: it always has a frequency of 0 Hz,
 * and its duration depends on its rhythmic value and the given tempo.
 *
 * Coverage goal: ≥ 80% (checked via SonarQube)
 *
 * @author Léo Leconte
 * @version 0.1.0
 */
class RestTests {

    @Test
    @DisplayName("Frequency of a Rest should always be 0.0 Hz")
    void testGetFrequencyReturnsZero() {
        Rest rest = new Rest(NoteValue.QUARTER);
        assertEquals(0.0, rest.getFrequency(),
                "A Rest must always have a frequency of 0.0 Hz.");
    }

    @Test
    @DisplayName("Duration should depend on NoteValue and tempo")
    void testGetDurationCalculatesCorrectly() {
        Rest wholeRest = new Rest(NoteValue.WHOLE);
        Rest halfRest = new Rest(NoteValue.HALF);
        Rest quarterRest = new Rest(NoteValue.QUARTER);

        int tempo = 120; // 120 BPM

        assertTrue(wholeRest.getDuration(tempo) > halfRest.getDuration(tempo),
                "A whole rest should last longer than a half rest at the same tempo.");
        assertTrue(halfRest.getDuration(tempo) > quarterRest.getDuration(tempo),
                "A half rest should last longer than a quarter rest at the same tempo.");
    }

    @Test
    @DisplayName("Duration should decrease when tempo increases")
    void testRestDurationChangesWithTempo() {
        Rest rest = new Rest(NoteValue.QUARTER);
        int slowTempoDuration = rest.getDuration(60);   // 60 BPM
        int fastTempoDuration = rest.getDuration(120);  // 120 BPM

        assertTrue(slowTempoDuration > fastTempoDuration,
                "At a slower tempo, the same rest should last longer.");
    }
}
