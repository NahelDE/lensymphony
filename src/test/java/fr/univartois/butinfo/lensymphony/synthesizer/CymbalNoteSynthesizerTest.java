package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CymbalNoteSynthesizerTest {

    /** Tiny inline Note stub for tests. */
    private static Note note(double frequencyHz, int durationMs) {
        return new Note() {
            @Override public double getFrequency() { return frequencyHz; }
            @Override public int getDuration(int tempo) { return durationMs; }
        };
    }

    @Test
    void restProducesZeroFilledArrayWithExpectedLength() {
        var synth = CymbalNoteSynthesizer.getInstance();

        int tempo = 120;
        int durationMs = 300;
        var rest = note(0.0, durationMs);

        double[] samples = synth.synthesize(rest, tempo, 1.0);

        int expected = (int) (NoteSynthesizer.SAMPLE_RATE * (durationMs / 1000.0));
        assertNotNull(samples);
        assertEquals(expected, samples.length, "Rest should return a zero-filled array of expected length.");

        for (double s : samples) {
            assertEquals(0.0, s, 0.0, "All samples must be exactly zero for a rest.");
        }
    }

    @Test
    void nonRestProducesSamplesOfExpectedLength() {
        var synth = CymbalNoteSynthesizer.getInstance();

        int tempo = 100;
        int durationMs = 250;
        var n = note(440.0, durationMs);

        double[] samples = synth.synthesize(n, tempo, 0.8);

        int expected = (int) (NoteSynthesizer.SAMPLE_RATE * (durationMs / 1000.0));
        assertNotNull(samples);
        assertEquals(expected, samples.length, "Length should match duration at SAMPLE_RATE.");
    }

    @Test
    void samplesAreFiniteAndWithinRange() {
        var synth = CymbalNoteSynthesizer.getInstance();
        var n = note(440.0, 200);

        double[] samples = synth.synthesize(n, 120, 1.0);
        assertTrue(samples.length > 0);

        for (double s : samples) {
            assertTrue(Double.isFinite(s), "Samples must be finite numbers.");
            // Allow tiny numerical wiggle
            assertTrue(s >= -1.0001 && s <= 1.0001, "Samples should lie in [-1, 1].");
        }
    }

    @Test
    void envelopeDecaysOnAverage() {
        var synth = CymbalNoteSynthesizer.getInstance();
        var n = note(440.0, 400);

        double[] samples = synth.synthesize(n, 120, 1.0);
        assertTrue(samples.length > 0);

        int sr = NoteSynthesizer.SAMPLE_RATE;
        int win = (int) (0.05 * sr); // 50 ms window

        // Need enough length for two windows
        assertTrue(samples.length > 3 * win, "Sample too short for decay check.");

        double early = avgAbs(samples, win, 2 * win);                                  // around 50–100 ms
        double late  = avgAbs(samples, samples.length - 2 * win, samples.length - win); // last 100–50 ms

        // Late average amplitude should be clearly lower than early (envelope decay)
        assertTrue(late < early * 0.8, "Amplitude envelope should decay over time.");
    }

    private static double avgAbs(double[] a, int from, int to) {
        from = Math.max(0, from);
        to = Math.min(a.length, to);
        double sum = 0;
        for (int i = from; i < to; i++) sum += Math.abs(a[i]);
        return sum / Math.max(1, (to - from));
    }
}
