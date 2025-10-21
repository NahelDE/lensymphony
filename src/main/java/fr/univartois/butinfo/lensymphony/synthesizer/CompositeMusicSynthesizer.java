/**
 * @author Abderahmane Bouzara
 *
 * @version 0.1.0
 */
package fr.univartois.butinfo.lensymphony.synthesizer;

import java.util.ArrayList;
import java.util.List;

/**
 * CompositeMusicSynthesizer allows to synthesize multiple voices simultaneously.
 */
public class CompositeMusicSynthesizer implements MusicSynthesizer {

    private final List<MusicSynthesizer> voices;
    private double[] combinedSamples;

    public CompositeMusicSynthesizer() {
        this.voices = new ArrayList<>();
    }

    /**
     * Add a voice to the composite synthesizer.
     */
    public void addVoice(MusicSynthesizer voice) {
        voices.add(voice);
    }

    /**
     * Synthesize all voices and combine their samples.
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

        // Average samples to avoid clipping
        int numVoices = voices.size();
        if (numVoices > 0) {
            for (int i = 0; i < combinedSamples.length; i++) {
                combinedSamples[i] /= numVoices;
            }
        }
    }

    /**
     * Get the combined samples of all voices.
     */
    @Override
    public double[] getSamples() {
        return combinedSamples != null ? combinedSamples : new double[0];
    }
}
