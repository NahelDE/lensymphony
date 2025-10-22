package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import java.util.function.IntUnaryOperator;
import java.util.function.BiFunction;

/**
 * A decorator that adds complex harmonics to a base synthesized sound.
 *
 * Formula used:
 * s(t) = (V / n) * Σ [a(i, t) * sin(2π * h(i) * f * t)]
 *
 * @author Léo Leconte
 * @version 0.1.0
 */
public class ComplexHarmonicSynthesizer extends AbstractSynthesizerDecorator {

    /**
     * The number of harmonics to add to the fundamental sound.
     */
    private final int harmonicsCount;

    /**
     * The function defining how the harmonic frequencies evolve.
     * (e.g., h(i) = i for regular harmonics)
     */
    private final IntUnaryOperator h; // it's like the form of the thing

    /**
     * The function defining how the amplitude of each harmonic evolves over time.
     * (e.g., a(i, t) = 1 / sqrt(i) for a standard decrease)
     */
    private final BiFunction<Integer, Double, Double> a;

    /**
     * Creates a new ComplexHarmonicSynthesizer.
     *
     * @param inner The base note synthesizer to decorate.
     * @param harmonicsCount The number of harmonics to generate.
     * @param h The function defining harmonic frequencies.
     * @param a The function defining harmonic amplitudes.
     */
    public ComplexHarmonicSynthesizer(NoteSynthesizer inner, int harmonicsCount, IntUnaryOperator h, BiFunction<Integer, Double, Double> a) {
        super(inner);
        this.harmonicsCount = harmonicsCount;
        this.h = h;
        this.a = a;
    }

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        // Get the base waveform from the inner synthesizer
        double[] result = super.synthesize(note, tempo, volume);
        int length = result.length;
        double frequency = note.getFrequency();

        // Add the harmonics according to h(i) and a(i, t)
        for (int i = 2; i <= harmonicsCount; i++) {
            int harmonicFactor = h.applyAsInt(i);
            for (int j = 0; j < length; j++) {
                double time = j / (double) NoteSynthesizer.SAMPLE_RATE;
                double amplitude = a.apply(i, time);
                result[j] += (volume / harmonicsCount) *
                        amplitude * Math.sin(2 * Math.PI * harmonicFactor * frequency * time);
            }
        }

        return result;
    }
}
