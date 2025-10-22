package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Simple unit tests for the PureNoteSynthesizer singleton.
 */
class PureNoteSynthesizerTests {

    /**
     * A simple note implementation used only for testing.
     */
    static class TestNote implements Note {
        private final double frequency;
        private final int durationMs;

        public TestNote(double frequency, int durationMs) {
            this.frequency = frequency;
            this.durationMs = durationMs;
        }

        @Override
        public double getFrequency() {
            return frequency;
        }

        @Override
        public int getDuration(int tempo) {
            return durationMs;
        }
    }

    @Test
    void testSynthesizeCreatesSamples() {
        Note note = new TestNote(440.0, 500); // A4, 0.5 second
        PureNoteSynthesizer synth = PureNoteSynthesizer.getInstance();

        double[] samples = synth.synthesize(note, 120, 0.8);

        assertTrue(samples.length > 0, "The generated samples should not be empty.");
    }

    @Test
    void testSamplesAreWithinVolumeRange() {
        Note note = new TestNote(440.0, 500);
        PureNoteSynthesizer synth = PureNoteSynthesizer.getInstance();

        double[] samples = synth.synthesize(note, 120, 0.5);

        for (double s : samples) {
            assertTrue(s >= -0.5 && s <= 0.5, "Sample out of range: " + s);
        }
    }

    @Test
    void testVolumeZeroProducesSilence() {
        Note note = new TestNote(440.0, 500);
        PureNoteSynthesizer synth = PureNoteSynthesizer.getInstance();

        double[] samples = synth.synthesize(note, 120, 0.0);

        for (double s : samples) {
            assertEquals(0.0, s, 1e-9, "Samples should be 0 when volume = 0");
        }
    }
}
