package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * A synthesizer that simulates the sound of a triangle percussion instrument.
 *
 * The triangle sound is inharmonic
 *
 * This class is a Singleton.
 *
 * It implements {@link NoteSynthesizer}
 *
 * @author Léo Leconte
 *
 * @version 0.1.0
 */
public class TriangleSynthesizer implements NoteSynthesizer {

    /**
     * The number of inharmonic frequencies combined to produce     the sound.
     */
    private static final int HARMONICS_COUNT = 6;

    /**
     * Singleton instance of this synthesizer.
     */
    private static final TriangleSynthesizer INSTANCE=new TriangleSynthesizer();

    /**
     * Private constructor to prevent direct instantiation.
     */
    private TriangleSynthesizer() {
    }

    /**
     * Returns the single instance of the triangle synthesizer.
     *
     * @return The singleton instance.
     */
    public static TriangleSynthesizer getInstance() {
        return INSTANCE;
    }

    /**
     * Synthesizes the sound of a triangle percussion note.
     *
     * The sound is composed of several inharmonic frequencies with
     *
     * exponentially decreasing amplitude.
     *
     * Formula:
     * s(t) = Σ exp(-5 · (0.5 + 0.3 · i)) · sin(4π(2000 + 800 · i)t)
     *
     * @param note   The note to synthesize.
     * @param tempo  The tempo (in BPM).
     * @param volume The volume (0–1).
     * @return The synthesized sound as an array of samples.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        double duration = note.getDuration(tempo) / 1000.0;
        int sampleRate = NoteSynthesizer.SAMPLE_RATE;
        int length = (int) (duration * sampleRate);
        double[] result = new double[length];
        if (note.getFrequency()==0){
            return result;
        }
        for (int i = 0; i < length; i++) {
            double t = i / (double) sampleRate;
            double value = 0.0;

            // Combine several inharmonic components
            for (int j = 1; j <= HARMONICS_COUNT; j++) {
                double amplitude = Math.exp(-5 * (0.5 + 0.3 * j));
                double frequency = 2000 + 800 * j;
                value += amplitude * Math.sin(4 * Math.PI * frequency * t);
            }
            result[i] = value;
        }

        return result;
    }
}
