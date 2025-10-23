package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * KickDrumSynthesizer is a singleton class that implements the NoteSynthesizer interface
 * to generate the sound of a kick drum (bass drum) with a low-pitched, exponentially
 * decaying signal.
 *
 * @author Nahel Delille
 */
public class KickDrumSynthesizer implements NoteSynthesizer {

    /** The single instance of KickDrumSynthesizer (Singleton pattern). */
    private static final KickDrumSynthesizer INSTANCE = new KickDrumSynthesizer();

    /** Private constructor for Singleton. */
    private KickDrumSynthesizer() {}

    /**
     * Returns the single instance of KickDrumSynthesizer.
     *
     * @return the singleton instance
     */
    public static KickDrumSynthesizer getInstance() {
        return INSTANCE;
    }

    /** Starting frequency of the kick drum in Hz. */
    private static final double F_START = 60.0;

    /** Ending frequency of the kick drum in Hz. */
    private static final double F_END = 40.0;

    /** Exponential decay factor. */
    private static final double DECAY = 5.0;

    /**
     * Synthesizes the audio signal for the given note using a low-frequency kick drum model.
     * The signal is sampled at NoteSynthesizer.SAMPLE_RATE, with an exponential decay and
     * a linearly decreasing frequency from F_START to F_END over the note duration.
     *
     * @param note the note to synthesize
     * @param tempo the tempo in beats per minute, used to calculate note duration
     * @param volume the amplitude of the generated sound
     * @return an array of double representing the audio samples of the kick drum
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        if (note.getFrequency() == 0){
            return new double[0];
        }

        int durationMs = note.getDuration(tempo);
        double durationSec = durationMs / 1000.0;

        int sampleRate = NoteSynthesizer.SAMPLE_RATE;
        int totalSamples = (int) (durationSec * sampleRate);
        double[] samples = new double[totalSamples];

        for (int i = 0; i < totalSamples; i++) {
            double t = i / (double) sampleRate;
            double f_t = F_START + (t * (F_END - F_START)) / durationMs;
            double env = Math.exp(-DECAY * t);
            samples[i] = volume * env * Math.sin(2 * Math.PI * f_t * t);
        }

        return samples;
    }
}
