package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * An {@link AbstractSynthesizerDecorator} that applies an **ADSR (Attack, Decay, Sustain, Release)**
 * envelope to the synthesized sound signal to modulate its volume over time.
 * <p>
 * The ADSR envelope consists of four phases, each defined by a value:
 * <ul>
 * <li>**Attack ($a$)**: The time (in seconds) it takes for the volume to rise from zero to its maximum level.</li>
 * <li>**Decay ($d$)**: The time (in seconds) it takes for the volume to fall from the maximum level to the sustain level.</li>
 * <li>**Sustain ($s$)**: The volume level (0.0 to 1.0) maintained during the middle of the note.</li>
 * <li>**Release ($r$)**: The time (in seconds) it takes for the volume to fall from the sustain level to zero after the note is released.</li>
 * </ul>
 *
 * @author Gemini
 * @version 0.1.0
 */
public class ADSRSynthesizer extends AbstractSynthesizerDecorator {

    /**
     * The duration of the Attack phase in seconds.
     */
    private final double attackDuration;

    /**
     * The duration of the Decay phase in seconds.
     */
    private final double decayDuration;

    /**
     * The volume level of the Sustain phase (0.0 to 1.0).
     */
    private final double sustainLevel;

    /**
     * The duration of the Release phase in seconds.
     */
    private final double releaseDuration;

    /**
     * Creates a new ADSR decorator for a {@link NoteSynthesizer}.
     *
     * @param inner The synthesizer being decorated.
     * @param attackDuration The duration of the attack phase (in seconds).
     * @param decayDuration The duration of the decay phase (in seconds).
     * @param sustainLevel The volume level of the sustain phase (0.0 to 1.0).
     * @param releaseDuration The duration of the release phase (in seconds).
     */
    public ADSRSynthesizer(NoteSynthesizer inner, double attackDuration, double decayDuration, double sustainLevel, double releaseDuration) {
        super(inner);
        this.attackDuration = attackDuration;
        this.decayDuration = decayDuration;
        this.sustainLevel = sustainLevel;
        this.releaseDuration = releaseDuration;
    }

    /**
     * Computes the audio samples for a given note and applies the ADSR envelope
     * to modulate the volume of the signal over time.
     *
     * @param note The note to synthesize.
     * @param tempo The tempo in beats per minute (BPM).
     * @param volume The maximum volume level for the note (0.0 to 1.0).
     *
     * @return An array of audio samples representing the synthesized and ADSR-enveloped note.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {

        // First, generate the raw sound from the inner synthesizer.
        double[] samples = super.synthesize(note, tempo, volume);
        int sampleCount = samples.length;
        double sampleRate = NoteSynthesizer.SAMPLE_RATE;

        // Convert the ADSR time parameters (in seconds) into sample counts.
        // CORRECTION: C'est correct de faire un Math.round ici.
        int attackSamples = (int) Math.round(attackDuration * sampleRate);
        int decaySamples = (int) Math.round(decayDuration * sampleRate);
        int releaseSamples = (int) Math.round(releaseDuration * sampleRate);

        // This is the index where the sound starts fading out (Release phase).
        int releaseStart = sampleCount - releaseSamples;

        // This is the index where the volume should have finished the Attack and Decay phases.
        int decayEnd = attackSamples + decaySamples;

        // Safety check: Ensure the Release phase doesn't start before the Attack and Decay are over.
        if (decayEnd > releaseStart) {
            releaseStart = Math.max(decayEnd, 0);
        }

        // Process every single audio sample to adjust its volume based on the ADSR curve.
        for (int i = 0; i < sampleCount; i++) {
            double currentVolumeFactor = 1.0;

            // --- ATTACK Phase: Volume goes from 0 up to 1.0 ---
            if (i < attackSamples) {
                // CORRECTION: Pour l'échantillon 'attackSamples - 1', nous voulons exactement 1.0
                // donc on divise par 'attackSamples' et non par 'attackSamples - 1' si attackSamples > 0.
                if (attackSamples > 0) {
                    currentVolumeFactor = (double) i / attackSamples;
                } else {
                    currentVolumeFactor = 1.0; // Instant attack (skip to max volume)
                }
            }

            // --- DECAY Phase: Volume drops from 1.0 down to the Sustain level ---
            else if (i < decayEnd) {
                int decayIndex = i - attackSamples;
                // CORRECTION: La division doit atteindre le sustainLevel exactement au dernier échantillon de decay.
                if (decaySamples > 0) {
                    double ratio = (double) decayIndex / decaySamples;
                    // ratio = 0 au début, ratio = 1 à la fin.
                    currentVolumeFactor = 1.0 - ratio * (1.0 - sustainLevel);
                } else {
                    currentVolumeFactor = sustainLevel; // Instant decay to sustain
                }
            }

            // --- RELEASE Phase: Volume fades from the current level down to 0 ---
            else if (i >= releaseStart) {

                int releaseIndex = i - releaseStart;

                // Figure out the volume level right before the fade-out starts.
                double startVolume = sustainLevel;

                // Handle the edge case where the note is cut short during Decay.
                if(releaseStart < decayEnd) {
                    int decayIndex = releaseStart - attackSamples;
                    if (decaySamples > 0) {
                        double ratio = (double) decayIndex / decaySamples;
                        startVolume = 1.0 - ratio * (1.0 - sustainLevel);
                    }
                    // else: decaySamples == 0, startVolume remains sustainLevel
                }

                // Volume fades out linearly over the release time.
                if (releaseSamples > 0) {
                    double ratio = (double) releaseIndex / releaseSamples;

                    if (releaseIndex < releaseSamples) {
                        currentVolumeFactor = startVolume * (1.0 - ratio);

                    } else {
                        currentVolumeFactor = 0.0;
                    }

                } else {
                    currentVolumeFactor = 0.0; // Instant release (fade to zero)
                }

                // Volume can't be negative.
                currentVolumeFactor = Math.max(0.0, currentVolumeFactor);

                if (i == sampleCount - 1) {
                    currentVolumeFactor = 0.0;
                }
            }

            // --- SUSTAIN Phase: Volume is held constant ---
            else {
                currentVolumeFactor = sustainLevel;
            }

            // Apply the calculated volume adjustment to the audio sample.
            samples[i] *= currentVolumeFactor;
        }

        return samples;
    }
}