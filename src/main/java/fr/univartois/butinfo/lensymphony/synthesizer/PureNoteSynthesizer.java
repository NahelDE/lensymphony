package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * A simple synthesizer that creates a pure sine wave for a musical note.
 */
public class PureNoteSynthesizer implements NoteSynthesizer {

    private static final PureNoteSynthesizer INSTANCE = new PureNoteSynthesizer();

    private PureNoteSynthesizer() {
    }

    /**
     *
     * @return the instance of the singleton purenotesynthetizer
     */
    public static PureNoteSynthesizer getInstance() {
        return INSTANCE;
    }

    /**
     * Computes the audio samples for a given note.
     *
     * @param note   The note to play.
     * @param tempo  The tempo in beats per minute (BPM).
     * @param volume The volume level (0.0 = silent, 1.0 = max).
     * @return An array of audio samples for this note.
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        // Get the frequency of the note (in Hz)
        double frequency = note.getFrequency();

        // Get the duration of the note (in milliseconds)
        int durationMs = note.getDuration(tempo);

        // Convert duration to seconds
        double durationSec = durationMs / 1000.0;

        // Calculate how many samples we need
        int totalSamples = (int) (SAMPLE_RATE * durationSec);

        // Create an array to store the samples
        double[] samples = new double[totalSamples];

        // Fill the array with a sine wave
        for (int i = 0; i < totalSamples; i++) {
            double t = i / (double) SAMPLE_RATE; // time in seconds
            samples[i] = volume * Math.sin(2 * Math.PI * frequency * t);
        }

        // Return the generated waveform
        return samples;
    }
}
