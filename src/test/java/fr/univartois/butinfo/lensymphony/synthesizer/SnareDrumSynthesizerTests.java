package fr.univartois.butinfo.lensymphony.synthesizer;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * Provides unit tests for the {@link SnareDrumSynthesizer} class.
 * These tests ensure the correct implementation of the Singleton pattern,
 * the custom Attack/Decay exponential envelope, and the noise generation.
 */
public class SnareDrumSynthesizerTests {

    // Tolerance constant for floating-point comparisons
    private static final double DELTA = 1e-4;

    // Test constants based on the SnareDrumSynthesizer implementation
    private static final double ATTACK_DURATION = 0.005; // 5 ms
    private static final double SAMPLE_RATE = 44100.0;
    private static final int TEMPO = 60; // 60 BPM -> 1 beat = 1000 ms

    /**
     * Helper class to simulate a {@link Note} with a known duration.
     * The getDuration(tempo) method returns the duration in milliseconds.
     */
    private static class TestNote implements Note {
        private final long durationMs;
        private final double frequency;

        public TestNote(long durationMs, double frequency) {
            this.durationMs = durationMs;
            this.frequency = frequency;
        }

        @Override
        public double getFrequency() {
            return this.frequency;
        }

        @Override
        public int getDuration(int tempo) {
            // In this context, ignore the tempo and return the fixed duration
            return Math.toIntExact(this.durationMs);
        }
        // NOTE: Other methods from Note interface may need default implementations if not shown here.
    }

    /**
     * Tests that the class correctly implements the Singleton pattern.
     */
    @Test
    void testIsSingleton() {
        SnareDrumSynthesizer instance1 = SnareDrumSynthesizer.getInstance();
        SnareDrumSynthesizer instance2 = SnareDrumSynthesizer.getInstance();
        assertSame(instance1, instance2, "getInstance() must return the same instance (Singleton).");
    }

    /**
     * Tests that the synthesize() method returns a valid sample array.
     */
    @Test
    void testSynthesizeReturnsValidArray() {
        Note note = new TestNote(500, 440.0); // 0.5s
        SnareDrumSynthesizer synthesizer = SnareDrumSynthesizer.getInstance();
        double[] samples = synthesizer.synthesize(note, TEMPO, 1.0);

        assertNotNull(samples, "The sample array must not be null.");
        assertTrue(samples.length > 0, "The sample array must not be empty.");

        int expectedLength = (int) Math.round(0.5 * SAMPLE_RATE);
        assertEquals(expectedLength, samples.length, "The array length must match the 0.5s duration.");
    }

    /**
     * Tests the envelope boundary conditions (Attack and Decay phases).
     */
    @Test
    void testEnvelopeBoundaries() {
        // 1-second note (1000 ms)
        Note note = new TestNote(1000, 440.0);
        SnareDrumSynthesizer synthesizer = SnareDrumSynthesizer.getInstance();
        double volume = 1.0;
        double[] samples = synthesizer.synthesize(note, TEMPO, volume);

        // 1. Start of Attack (t=0, i=0)
        // Envelope e(t) = t/a, so e(0) = 0.
        assertEquals(0.0, samples[0], DELTA, "The first sample (t=0) must be 0.");

        // 2. End of sample (anti-click guarantee)
        // The last value must be forced to 0.0.
        assertEquals(0.0, samples[samples.length - 1], DELTA, "The last sample must be 0.0.");

        // 3. End of Attack / Start of Decay (t ≈ a)
        int attackSamples = (int) Math.round(ATTACK_DURATION * SAMPLE_RATE);

        // Test the sample just BEFORE the peak (i = I_a - 1)
        int prePeakIndex = attackSamples - 1;
        double t_prePeak = (double) prePeakIndex / SAMPLE_RATE;
        double expected_prePeak_envelope = t_prePeak / ATTACK_DURATION; // t/a

        // Assert that the max amplitude is correctly bounded by the envelope
        assertTrue(Math.abs(samples[prePeakIndex]) <= volume * expected_prePeak_envelope + DELTA,
                "Amplitude at the pre-peak index must be <= e(t) * V.");

        // Test the sample at the START of Decay (i = I_a)
        int peakIndex = attackSamples;
        double t_peak = (double) peakIndex / SAMPLE_RATE;
        double expected_peak_envelope = Math.exp(15.0 * (ATTACK_DURATION - t_peak)); // exp(15 * (a-t))

        // Assert that the max amplitude is correctly bounded by the envelope
        assertTrue(Math.abs(samples[peakIndex]) <= volume * expected_peak_envelope + DELTA,
                "Amplitude at the start of Decay must be <= e(t) * V.");
    }

    /**
     * Tests the presence of noise (checks that samples are not all zero
     * and that there are random variations).
     */
    @Test
    void testContainsNoiseAndIsBounded() {
        Note note = new TestNote(50, 440.0); // Short note (50 ms)
        SnareDrumSynthesizer synthesizer = SnareDrumSynthesizer.getInstance();
        double volume = 0.8;
        double[] samples1 = synthesizer.synthesize(note, TEMPO, volume);
        double[] samples2 = synthesizer.synthesize(note, TEMPO, volume); // Second run to check for noise

        boolean allZero = true;
        for (double sample : samples1) {
            if (Math.abs(sample) > 0.0) {
                allZero = false;
                break;
            }
        }
        assertFalse(allZero, "Samples should not all be zero.");

        // Check that amplitude is bounded by volume (V * e(t) <= V)
        for (double sample : samples1) {
            assertTrue(Math.abs(sample) <= volume + DELTA, "Max amplitude must not exceed the volume.");
        }

        // Check for significant differences between two runs (proof of randomness/noise)
        int diffCount = 0;
        for (int i = 0; i < samples1.length; i++) {
            if (Math.abs(samples1[i] - samples2[i]) > DELTA) {
                diffCount++;
            }
        }
        // Assert that more than half of the samples are different
        assertTrue(diffCount > samples1.length / 2, "The two syntheses must be different (presence of noise).");
    }

    /**
     * Tests the case where the frequency is 0.0 (percussion without tonal pitch).
     * The implementation returns a zero-filled array if frequency <= 0.
     */
    @Test
    void testZeroFrequency() {
        Note note = new TestNote(500, 0.0);
        SnareDrumSynthesizer synthesizer = SnareDrumSynthesizer.getInstance();
        double[] samples = synthesizer.synthesize(note, TEMPO, 1.0);

        // Current implementation returns a zero-filled array if frequency <= 0.
        boolean allZero = true;
        for (double sample : samples) {
            if (Math.abs(sample) > 0.0) {
                allZero = false;
                break;
            }
        }
        assertTrue(allZero, "If frequency is 0, the array must contain only zeros.");
        // Should return the correct length, though it's filled with zeros.
        assertTrue(samples.length > 0, "The array must have the correct length even if frequency is 0.");
    }
}