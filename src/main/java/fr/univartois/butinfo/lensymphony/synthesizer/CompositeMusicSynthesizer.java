/**
 * @author Abderahmane Bouzara
 * @version 0.1.0
 */
package fr.univartois.butinfo.lensymphony.synthesizer;

import java.util.ArrayList;
import java.util.List;

/**
 * A composite synthesizer that combines multiple voices into one.
 * Each voice is a {@link MusicSynthesizer} that produces its own samples.
 */
public class CompositeMusicSynthesizer implements MusicSynthesizer {

    private final List<MusicSynthesizer> voices;
    private double[] combinedSamples;

    public CompositeMusicSynthesizer() {
        this.voices = new ArrayList<>();
    }

    /**
     * Adds a voice to the composite synthesizer.
     */
    public void addVoice(MusicSynthesizer voice) {
        voices.add(voice);
    }

    /**
     * Synthesizes all voices and merges their samples together.
     */
    @Override
    public void synthesize() {
        int maxLength = voices.stream()
                .mapToInt(v -> {
                    v.synthesize();
                    return v.getSamples().length;
                })
                .max()
                .orElse(0);

        combinedSamples = new double[maxLength];

        for (MusicSynthesizer v : voices) {
            double[] samples = v.getSamples();
            for (int i = 0; i < samples.length; i++) {
                combinedSamples[i] += samples[i];
            }
        }

        int numVoices = voices.size();
        if (numVoices > 0) {
            for (int i = 0; i < combinedSamples.length; i++) {
                combinedSamples[i] /= numVoices;
            }
        }
    }

    /**
     * Returns the combined audio samples.
     */
    @Override
    public double[] getSamples() {
        return combinedSamples != null ? combinedSamples : new double[0];
    }
}
