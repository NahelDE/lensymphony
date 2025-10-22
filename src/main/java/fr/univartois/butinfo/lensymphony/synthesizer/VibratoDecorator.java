package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * @author Abderahmane Bouzara
 * @version 0.1.0
 **/

public class VibratoDecorator extends AbstractSynthesizerDecorator {

    /** The amplitude of the vibrato effect. */
    private final double depth;

    /** The frequency of the vibrato effect in Hz. */
    private final double speed;

    /**
     * Constructs a VibratoDecorator wrapping another NoteSynthesizer.
     *
     * @param inner the underlying synthesizer to decorate
     * @param depth the vibrato amplitude
     * @param speed the vibrato frequency in Hz
     */
    public VibratoDecorator(NoteSynthesizer inner, double depth, double speed) {
        super(inner);
        this.depth = depth;
        this.speed = speed;
    }

    /**
     * Synthesizes the note while applying the vibrato effect.
     *
     * @param note the musical note to synthesize
     * @param tempo the tempo in beats per minute
     * @param volume the volume of the note (0.0 to 1.0)
     * @return an array of audio samples with vibrato applied
     */
    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        // First, synthesize the note using the inner synthesizer
        double[] samples = getInner().synthesize(note, tempo, volume);
        double[] result = new double[samples.length];

        // Apply the vibrato effect to each sample
        for (int i = 0; i < samples.length; i++) {
            double t = i / (double) SAMPLE_RATE; // Time in seconds
            double vibrato = depth * Math.sin(2 * Math.PI * speed * t);
            result[i] = samples[i] + vibrato;
        }

        return result;
    }
}
