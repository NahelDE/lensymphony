package fr.univartois.butinfo.lensymphony.synthesizer;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import fr.univartois.butinfo.lensymphony.notes.Note;

class NoiseSynthesizerTests {

    // Stub NoteSynthesizer returning a constant signal
    private record ConstantSynthesizer(double value) implements NoteSynthesizer {
        @Override
        public double[] synthesize(Note note, int tempo, double volume) {
            return new double[]{value, value, value, value, value};
        }
    }

    @Test
    void testNoiseAdded() {
        double baseValue = 0.5;
        double noiseLevel = 0.1;
        NoteSynthesizer base = new ConstantSynthesizer(baseValue);
        NoteSynthesizer noisy = new NoiseSynthesizer(base, noiseLevel);
        Note fakeNote = null;

        double[] samples = noisy.synthesize(fakeNote, 120, 1.0);

        // Check the length remains the same
        assertEquals(5, samples.length, "Sample length should remain unchanged");

        boolean modified = false;
        for (double sample : samples) {
            // Check sample is within expected bounds
            assertTrue(sample >= baseValue - noiseLevel && sample <= baseValue + noiseLevel,
                    "Sample out of allowed range");
            if (sample != baseValue) modified = true;
        }
        assertTrue(modified, "At least one sample should be modified by the noise");

        double variance = computeVariance(samples, baseValue);
        assertTrue(variance > 0, "Variance should be greater than zero after adding noise");
    }

    private double computeVariance(double[] samples, double mean) {
        double sum = 0;
        for (double s : samples) {
            double diff = s - mean;
            sum += diff * diff;
        }
        return sum / samples.length;
    }
}
