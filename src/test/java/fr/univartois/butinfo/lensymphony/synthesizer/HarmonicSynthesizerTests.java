package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link HarmonicSynthesizer} class.
 *
 * These tests rely on dummy implementations of {@link Note} and {@link NoteSynthesizer}
 * to validate harmonic generation and normalization behavior.
 */
class HarmonicSynthesizerTests {

    private static final int SAMPLE_RATE = NoteSynthesizer.SAMPLE_RATE;

    /**
     * Simple dummy implementation of the {@link Note} interface for testing.
     * This version matches the interface in your project exactly (returns int duration).
     */
    private static class DummyNote implements Note {
        private final double frequency;

        DummyNote(double frequency) {
            this.frequency = frequency;
        }

        @Override
        public double getFrequency() {
            return frequency;
        }

        @Override
        public int getDuration(int tempo) {
            // Return a fixed duration of 1000 ms (1 second)
            return 1000;
        }
    }

    /**
     * Basic test synthesizer that produces a pure sine wave.
     */
    private static class DummySynthesizer implements NoteSynthesizer {
        @Override
        public double[] synthesize(Note note, int tempo, double volume) {
            int length = SAMPLE_RATE / 10; // 0.1 second of audio
            double[] buffer = new double[length];
            double freq = note.getFrequency();
            for (int i = 0; i < length; i++) {
                double t = i / (double) SAMPLE_RATE;
                buffer[i] = volume * Math.sin(2 * Math.PI * freq * t);
            }
            return buffer;
        }
    }

    private Note noteA;
    private NoteSynthesizer baseSynth;

    @BeforeEach
    void setUp() {
        noteA = new DummyNote(440.0); // A4 = 440 Hz
        baseSynth = new DummySynthesizer();
    }

    /**
     * Verifies that synthesis works properly when there is only the fundamental frequency (no added harmonics).
     */
    @Test
    void testSynthesize_NoHarmonics() {
        HarmonicSynthesizer synth = new HarmonicSynthesizer(baseSynth, 1);
        double[] result = synth.synthesize(noteA, 120, 1.0);

        assertNotNull(result, "Result should not be null.");
        assertTrue(result.length > 0, "Generated signal should contain samples.");
    }

    /**
     * Verifies that adding harmonics changes the resulting waveform (not identical to the base wave).
     */
    @Test
    void testSynthesize_WithHarmonicsChangesSignal() {
        HarmonicSynthesizer synth = new HarmonicSynthesizer(baseSynth, 5);
        double[] base = baseSynth.synthesize(noteA, 120, 1.0);
        double[] result = synth.synthesize(noteA, 120, 1.0);

        assertEquals(base.length, result.length, "Both signals should have the same length.");

        boolean different = false;
        for (int i = 0; i < base.length; i++) {
            if (Math.abs(base[i] - result[i]) > 1e-6) {
                different = true;
                break;
            }
        }

        assertTrue(different, "Harmonic signal must differ from the pure sine wave.");
    }

    /**
     * Verifies that the number of harmonics influences the resulting waveform.
     */
    @Test
    void testDifferentHarmonicCountsProduceDifferentSignals() {
        HarmonicSynthesizer synth2 = new HarmonicSynthesizer(baseSynth, 2);
        HarmonicSynthesizer synth8 = new HarmonicSynthesizer(baseSynth, 8);

        double[] result2 = synth2.synthesize(noteA, 120, 1.0);
        double[] result8 = synth8.synthesize(noteA, 120, 1.0);

        double diff = Math.abs(rms(result2) - rms(result8));
        assertTrue(diff > 1e-6, "Different harmonic counts should produce different signals.");
    }

    /**
     * Ensures that the synthesized signal remains within a safe amplitude range after normalization.
     */
    @Test
    void testSignalAmplitudeRemainsWithinRange() {
        HarmonicSynthesizer synth = new HarmonicSynthesizer(baseSynth, 6);
        double[] result = synth.synthesize(noteA, 120, 1.0);

        for (double v : result) {
            assertTrue(v <= 1.5 && v >= -1.5,
                    "Output signal should not exceed reasonable amplitude bounds (-1.5 to 1.5).");
        }
    }

    /**
     * Helper function to compute Root Mean Square (RMS) amplitude.
     */
    private double rms(double[] data) {
        double sum = 0;
        for (double v : data) {
            sum += v * v;
        }
        return Math.sqrt(sum / data.length);
    }
}
