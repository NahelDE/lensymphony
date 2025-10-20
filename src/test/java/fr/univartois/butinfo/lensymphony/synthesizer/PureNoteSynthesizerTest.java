package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Simple unit tests for the PureNoteSynthesizer class.
 */
class PureNoteSynthesizerTest {

    /**
     * A simple note implementation used only for testing.
     * This class implements the Note interface with fixed frequency and duration.
     */
    static class TestNote implements Note {
        private final double frequency;
        private final int durationMs;

        public TestNote(double frequency, int durationMs) {
            this.frequency = frequency;
            this.durationMs = durationMs;
        }

        /**
         * Returns the frequency of the note in Hz.
         */
        @Override
        public double getFrequency() {
            return frequency;
        }

        /**
         * Returns the duration of the note in milliseconds.
         * The tempo parameter is ignored in this simple test implementation.
         */
        @Override
        public int getDuration(int tempo) {
            return durationMs;
        }
    }

    /**
     * Test that the synthesizer produces a non-empty array of samples.
     */
    @Test
    void testSynthesizeCreatesSamples() {
        Note note = new TestNote(440.0, 500); // A4, 0.5 second
        PureNoteSynthesizer synth = new PureNoteSynthesizer();

        double[] samples = synth.synthesize(note, 120, 0.8);

        // Check that some samples were generated
        assertTrue(samples.length > 0, "The generated samples should not be empty.");
    }

    /**
     * Test that all generated samples are within the expected volume range.
     */
    @Test
    void testSamplesAreWithinVolumeRange() {
        Note note = new TestNote(440.0, 500);
        PureNoteSynthesizer synth = new PureNoteSynthesizer();

        double[] samples = synth.synthesize(note, 120, 0.5);

        // Ensure each sample is between -volume and +volume
        for (double s : samples) {
            assertTrue(s >= -0.5 && s <= 0.5, "Sample out of range: " + s);
        }
    }

    /**
     * Test that setting volume to zero produces silence.
     */
    @Test
    void testVolumeZeroProducesSilence() {
        Note note = new TestNote(440.0, 500);
        PureNoteSynthesizer synth = new PureNoteSynthesizer();

        double[] samples = synth.synthesize(note, 120, 0.0);

        // Check that all samples are exactly zero
        for (double s : samples) {
            assertEquals(0.0, s, 1e-9, "Samples should be 0 when volume = 0");
        }
    }
}
