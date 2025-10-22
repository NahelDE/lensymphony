package fr.univartois.butinfo.lensymphony.synthesizer;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import fr.univartois.butinfo.lensymphony.notes.Note;

class NoiseSynthesizerTests {

    // Stub de NoteSynthesizer renvoyant un signal constant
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
        assertEquals(5, samples.length, "La longueur du signal doit rester inchangée");
        boolean modified = false;
        for (double sample : samples) {
            assertTrue(sample >= baseValue - noiseLevel && sample <= baseValue + noiseLevel,
                    "Échantillon hors des bornes autorisées");
            if (sample != baseValue) modified = true;
        }
        assertTrue(modified, "Au moins un échantillon doit être modifié par le bruit");
        double variance = computeVariance(samples, baseValue);
        assertTrue(variance > 0, "La variance doit être supérieure à zéro après ajout de bruit");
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
