package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import java.util.Random;

/**
 * A synthesizer that generates the sound of a cymbal.
 *
 * The cymbal sound is created using high-frequency noise combined
 * with an exponential amplitude envelope.
 *
 * @author Abderahmane Bouzara
 * @version 0.1.0
 */
public final class CymbalNoteSynthesizer implements NoteSynthesizer {

    // Attack duration in seconds (how fast the sound reaches full volume).
    private static final double ATTACK = 0.01;

    // Decay duration in seconds (how quickly the sound fades away).
    private static final double DECAY = 0.3;

    // Angular frequency constant for the cymbal tone (4000π radians/s).
    private static final double OMEGA = 4000 * Math.PI;

    // Singleton instance of the synthesizer.
    private static final CymbalNoteSynthesizer INSTANCE = new CymbalNoteSynthesizer();

    // Random number generator for white noise.
    private final Random random = new Random();

    // Private constructor (singleton pattern).
    private CymbalNoteSynthesizer() {}

    /**
     * Returns the single instance of the CymbalNoteSynthesizer.
     *
     * @return the singleton instance
     */
    public static CymbalNoteSynthesizer getInstance() {
        return INSTANCE;
    }

    /**
     * Synthesizes the cymbal sound for a given note.
     *
     * @param note   the musical note (ignored if it is a rest)
     * @param tempo  the tempo in beats per minute
     * @param volume the volume of the sound (0.0 to 1.0)
     * @return an array of audio samples representing the cymbal sound
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {

        // Calculate total duration of the note in seconds
        int durationMs = note.getDuration(tempo);
        int length = (int) (SAMPLE_RATE * (durationMs / 1000.0));
        double[] samples = new double[length];
        if (note.getFrequency() == 0) {
            return samples;
        }
        for (int i = 0; i < length; i++) {
            double t = i / (double) SAMPLE_RATE;

            // Amplitude envelope e(t)
            double envelope;
            if (t < ATTACK) {
                envelope = t / ATTACK; // Attack phase
            } else {
                envelope = Math.exp((ATTACK - t) / DECAY); // Decay phase
            }
            // White noise in range [-1, 1]
            double noise = (random.nextDouble(-1,1) );

            // Final sample value
            samples[i] = volume * envelope * noise * Math.sin(OMEGA * t);
        }

        return samples;
    }
}
