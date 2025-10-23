package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import java.util.Random;

/**
 * A specific {@link NoteSynthesizer} for synthesizing a Snare Drum sound.
 * This synthesizer uses a noise-based approach combined with a custom
 * Attack/Decay exponential envelope, following the formula:
 * @code s(t) = V * e(t) * random(-1, 1)
 * The envelope @code e(t) is defined as:
 * Attack**: If @code t < a then @code e(t) = t/a
 * Decay: If @code t >= a then @code e(t) = exp(15 * (a - t))
 * where 'a' is the attack duration @value ATTACK_DURATION.
 * * @author Based on the provided formula
 * @version 0.1.0
 */
public class SnareDrumSynthesizer implements NoteSynthesizer {

    /**
     * Singleton instance of the synthesizer.
     */
    private static final SnareDrumSynthesizer instance = new SnareDrumSynthesizer();

    /**
     * The duration of the Attack phase in seconds (the 'a' in the formula).
     */
    private static final double ATTACK = 0.005;

    /**
     * The factor used in the exponential Decay phase (15.0 in the formula).
     */
    private static final double DECAY = 15.0;

    /**
     * A random number generator used to create the noise component.
     */
    private final Random random = new Random();

    /**
     * Private constructor to enforce the Singleton pattern.
     */
    private SnareDrumSynthesizer() {
        // Singleton
    }

    /**
     * Retrieves the single instance of the SnareDrumSynthesizer.
     * * @return The instance of the SnareDrumSynthesizer.
     */
    public static SnareDrumSynthesizer getInstance() {
        return instance;
    }

    /**
     * Computes the audio samples for a given note using noise and the specific
     * Attack/Decay envelope.
     *
     * @param note The note to synthesize (used mainly for duration).
     * @param tempo The tempo in beats per minute (BPM).
     * @param volume The maximum volume level for the note (V in the formula).
     *
     * @return An array of audio samples representing the synthesized snare drum hit.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {

        // Get the total duration of the note.
        double durationSeconds = note.getDuration(tempo) / 1000.0;
        int sampleCount = (int) Math.round(durationSeconds * NoteSynthesizer.SAMPLE_RATE);
        double[] samples = new double[sampleCount];

        double attackDuration = ATTACK;

        if(note.getFrequency() > 0.0){
            // Process every single audio sample.
            for (int i = 0; i < sampleCount; i++) {

                // Time 't' in seconds for the current sample.
                double t = (double) i / NoteSynthesizer.SAMPLE_RATE;
                double envelope;

                // 1. Calculate the envelope e(t)
                if (t < attackDuration) {
                    // Attack: e(t) = t / a
                    if (attackDuration > 0.0) {
                        envelope = t / attackDuration;
                    } else {
                        envelope = 1.0; // Instant attack
                    }
                } else {
                    // Decay: e(t) = exp(15 * (a - t))
                    // Since t >= a, (a - t) is negative, ensuring decay.
                    envelope = Math.exp(DECAY * (attackDuration - t));
                }

                // 2. Generate noise: random(-1, 1)
                double noise = random.nextDouble(-1.0, 1.0);

                // 3. Apply the full formula: s(t) = V * e(t) * noise
                samples[i] = volume * envelope * noise;

                // Ensure the very last sample of the array is exactly 0.0 to prevent clicks.
                if (i == sampleCount - 1) {
                    samples[i] = 0.0;
                }
            }
        }
        return samples;
    }
}