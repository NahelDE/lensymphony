package fr.univartois.butinfo.lensymphony.synthesizer;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * Unit tests for VibratoDecorator.
 */
public class VibratoDecoratorTests {

    // Simple concrete Note class for testing
    static class TestNote implements Note {
        public TestNote(double frequency, double duration) {
            super();
        }

        /**
         * Gives the frequency of this note, as a frequency in Hertz (Hz).
         *
         * @return The frequency of this note.
         */
        @Override
        public double getFrequency() {
            return 0;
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

    @Test
    void testVibratoEffectChangesSamples() {
        // Create a test note
        Note testNote = new TestNote(440.0, 1.0); // A4, 1 second

        // Create a simple NoteSynthesizer that generates constant samples
        NoteSynthesizer baseSynth = (note, tempo, volume) -> {
            double[] samples = new double[100];
            for (int i = 0; i < samples.length; i++) {
                samples[i] = 0.5; // constant value
            }
            return samples;
        };

        // Wrap it with VibratoDecorator
        double depth = 0.1;
        double speed = 5.0; // 5 Hz vibrato
        NoteSynthesizer vibratoSynth = new VibratoDecorator(baseSynth, depth, speed);

        double[] original = baseSynth.synthesize(testNote, 120, 1.0);
        double[] vibratoSamples = vibratoSynth.synthesize(testNote, 120, 1.0);

        // Verify the length is unchanged
        assertEquals(original.length, vibratoSamples.length, "Sample length should remain the same");

        // Verify that vibrato actually modifies the samples
        boolean changed = false;
        for (int i = 0; i < original.length; i++) {
            if (vibratoSamples[i] != original[i]) {
                changed = true;
                break;
            }
        }
        assertTrue(changed, "Vibrato should modify the original samples");
    }
}
