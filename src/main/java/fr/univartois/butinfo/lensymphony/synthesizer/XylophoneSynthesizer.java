package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * XylophoneSynthesizer generates a bright, percussive sound
 * using exponentially decaying harmonics.
 *
 * @author Nahel Delille
 */
public class XylophoneSynthesizer implements NoteSynthesizer {

    /** Number of harmonics. */
    private static final int N_HARMONICS = 5;

    /** Global decay factor. */
    private static final double GLOBAL_DECAY = 3.0;

    /** Singleton instance. */
    private static final XylophoneSynthesizer INSTANCE = new XylophoneSynthesizer();

    /** Private constructor (Singleton). */
    private XylophoneSynthesizer() {}

    /** Returns the singleton instance. */
    public static XylophoneSynthesizer getInstance() {
        return INSTANCE;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double frequency = note.getFrequency();

        int durationMs = note.getDuration(tempo);
        double durationSec = durationMs / 1000.0;
        int sampleRate = NoteSynthesizer.SAMPLE_RATE;
        int totalSamples = (int) (durationSec * sampleRate);
        double[] samples = new double[totalSamples];

        if (frequency == 0) {
            return samples;
        }

        for (int i = 0; i < totalSamples; i++) {
            double t = i / (double) sampleRate;

            // Envelope decay
            double env = Math.exp(-GLOBAL_DECAY * t);

            // Sum of harmonics
            double sum = 0;
            for (int k = 0; k < N_HARMONICS; k++) {
                double harmonicFreq = Math.pow(2, k) * frequency;
                sum += Math.sin(2 * Math.PI * harmonicFreq * t) * Math.exp(-(2 * k + 1));
            }

            samples[i] = volume * env * sum;
        }

        return samples;
    }
}
