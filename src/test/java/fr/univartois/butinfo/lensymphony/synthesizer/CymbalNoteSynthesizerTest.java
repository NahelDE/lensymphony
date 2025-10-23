package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CymbalNoteSynthesizerTest {

    /** Minimal test note (lets us choose frequency & duration). */
    private static Note note(double frequencyHz, int durationMs) {
        return new Note() {
            @Override public double getFrequency() { return frequencyHz; }
            @Override public int getDuration(int tempo) { return durationMs; }
        };
    }

    @Test
    void restProducesEmptyArray() {
        var synth = CymbalNoteSynthesizer.getInstance();
        var rest = note(0.0, 500); // frequency = 0 => rest
        double[] samples = synth.synthesize(rest, 120, 1.0);
        assertNotNull(samples);
        assertEquals(0, samples.length, "A rest must produce no samples.");
    }

    @Test
    void nonRestProducesSamplesOfExpectedLength() {
        var synth = CymbalNoteSynthesizer.getInstance();
        var n = note(440.0, 250); // 250 ms
        double[] samples = synth.synthesize(n, 120, 0.8);

        assertNotNull(samples);
        int expectedLen = (int) (NoteSynthesizer.SAMPLE_RATE * (250 / 1000.0));
        // Allow a 1-sample rounding tolerance
        assertTrue(Math.abs(samples.length - expectedLen) <= 1,
                "Length should match duration at SAMPLE_RATE.");
    }

    @Test
    void samplesAreWithinRange() {
        var synth = CymbalNoteSynthesizer.getInstance();
        var n = note(440.0, 200);
        double[] samples = synth.synthesize(n, 120, 1.0);

        // Cymbal has noise; ensure values are finite and inside [-1, 1] (with tiny epsilon).
        for (double s : samples) {
            assertTrue(Double.isFinite(s), "Samples must be finite numbers.");
            assertTrue(s <= 1.0001 && s >= -1.0001, "Samples should be in [-1, 1].");
        }
    }

    @Test
    void envelopeRoughlyDecaysOverTime() {
        var synth = CymbalNoteSynthesizer.getInstance();
        var n = note(440.0, 400); // 400 ms
        double[] samples = synth.synthesize(n, 120, 1.0);

        // Compare absolute average of the first 50 ms vs last 50 ms; last should be lower.
        int sr = NoteSynthesizer.SAMPLE_RATE;
        int window = (int)(0.05 * sr); // 50 ms
        assertTrue(samples.length > 2 * window, "Sample too short for decay check.");

        double earlyAvg = averageAbs(samples, 0, window);
        double lateAvg  = averageAbs(samples, samples.length - window, samples.length);

        assertTrue(lateAvg < earlyAvg * 0.8,
                "Amplitude envelope should decay (late amplitude << early amplitude).");
    }

    private static double averageAbs(double[] a, int from, int to) {
        double sum = 0;
        for (int i = from; i < to; i++) sum += Math.abs(a[i]);
        return sum / (to - from);
    }
}
