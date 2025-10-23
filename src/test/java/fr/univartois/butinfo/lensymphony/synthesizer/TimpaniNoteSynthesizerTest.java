package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimpaniNoteSynthesizerTest {

    private static Note note(double freqHz, int durMs) {
        return new Note() {
            @Override public double getFrequency() { return freqHz; }
            @Override public int getDuration(int tempo) { return durMs; }
        };
    }

    @Test
    void restProducesNoSamples() {
        var synth = TimpaniSynthesizer.getInstance();
        var rest = note(0.0, 500);
        assertEquals(0, synth.synthesize(rest, 120, 1.0).length);
    }

    @Test
    void nonRestProducesExpectedLength() {
        var synth = TimpaniSynthesizer.getInstance();
        var n = note(220.0, 300);
        var samples = synth.synthesize(n, 120, 0.8);
        int expected = (int) Math.round(NoteSynthesizer.SAMPLE_RATE * (300 / 1000.0));
        assertTrue(Math.abs(samples.length - expected) <= 1);
    }

    @Test
    void amplitudeDecaysOverTimeOnAverage() {
        var synth = TimpaniSynthesizer.getInstance();
        var n = note(220.0, 600);
        var s = synth.synthesize(n, 120, 1.0);

        int sr = NoteSynthesizer.SAMPLE_RATE;
        int win = (int)(0.08 * sr); // 80 ms
        assertTrue(s.length > 4 * win);

        double early = avgAbs(s, win, 2*win);
        double late  = avgAbs(s, s.length - 2*win, s.length - win);

        assertTrue(late < early * 0.6, "Late energy should be clearly lower (decay).");
    }

    private static double avgAbs(double[] a, int from, int to) {
        double sum = 0; for (int i = from; i < to; i++) sum += Math.abs(a[i]);
        return sum / Math.max(1, (to - from));
    }
}
