package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * Generates the sound of timpani (kettledrums).
 *
 * @author Abderahmane Bouzara
 * @version 0.1.0
 *
 */
public final class TimpaniSynthesizer implements NoteSynthesizer {

    // Exponential decay factor
    private static final double DECAY = 5.0;

    // Final frequency is 60% of the initial one
    private static final double END_RATIO = 0.6;

    // Singleton instance
    private static final TimpaniSynthesizer INSTANCE = new TimpaniSynthesizer();

    // Private constructor for singleton
    private TimpaniSynthesizer() {}

    // Access to the single instance
    public static TimpaniSynthesizer getInstance() {
        return INSTANCE;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double f = note.getFrequency();
        if (f <= 0) return new double[0];

        int durationMs = note.getDuration(tempo);
        double D = durationMs / 1000.0;
        int length = (int) (SAMPLE_RATE * D);

        double fend = END_RATIO * f;
        double df = (fend - f) / D;

        double[] out = new double[length];

        // Generate timpani sound
        for (int i = 0; i < length; i++) {
            double t = i / (double) SAMPLE_RATE;
            double ft = f + t * df;
            out[i] = volume * Math.exp(-DECAY * t)
                    * Math.sin(2 * Math.PI * ft * t);
        }

        return out;
    }
}
