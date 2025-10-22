package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * A decorator for a {@link NoteSynthesizer} that adds harmonics to the base sound.
 * Each harmonic is a multiple of the base frequency with decreasing amplitude.
 * <p>
 * This class extends {@link AbstractSynthesizerDecorator} to implement
 * the basic harmonic generation logic.
 *
 * @author Léo Leconte
 * @version 0.1.0
 */
public class HarmonicSynthesizer extends AbstractSynthesizerDecorator {

    /**
     * The number of harmonics to add to the fundamental sound.
     */
    private final int harmonicsCount;

    /**
     * Creates a new HarmonicSynthesizer.
     *
     * @param inner          The synthesizer being decorated.
     * @param harmonicsCount The number of harmonics to add to the fundamental sound.
     */
    public HarmonicSynthesizer(NoteSynthesizer inner, int harmonicsCount) {
        super(inner);
        this.harmonicsCount = harmonicsCount;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        // Get the base from the inner synthesizer
        double[] result = getInner().synthesize(note, tempo, volume);
        int length = result.length;
        double frequency = note.getFrequency(); // frequency of the note

        // Add harmonics (starting from 2 cuz 1 is alr taken)
        for (int i = 2; i <= harmonicsCount; i++) {
            double harmonicFreq = frequency * i;
            for (int j = 0; j < length; j++) {
                double time = j / (double) NoteSynthesizer.SAMPLE_RATE; // Calculate the time in seconds for the current sample (j) by dividing the sample index by the Sample Rate.
                result[j] += (volume / Math.sqrt(i)) * Math.sin(2 * Math.PI * harmonicFreq * time);
            }
        }

        // Normalize the result once (not in the loop!)
        for (int j = 0; j < length; j++) {
            result[j] /= harmonicsCount;
        }

        return result;
    }
}
