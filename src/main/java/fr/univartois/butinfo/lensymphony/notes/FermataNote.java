package fr.univartois.butinfo.lensymphony.notes;

/**
 * The {@code FermataNote} class is a decorator that adds a fermata to a note.
 * This class implements the {@link Note} interface and delegates the
 * frequency to the inner note while adjusting its duration by increasing it of 80%.
 *
 * @author Nahel Delille
 * @version 0.1.0
 */
public class FermataNote implements Note {

    /**
     * The note that is being decorated (the base note).
     */
    private final Note inner;

    /**
     * Creates a new fermata note that decorates the given base note.
     *
     * @param inner The note to decorate. Must not be {@code null}.
     */
    public FermataNote(Note inner) {
        if (inner == null) {
            throw new IllegalArgumentException("Inner note cannot be null");
        }
        this.inner = inner;
    }

    /**
     * Returns the same frequency as the decorated note.
     *
     * @return The frequency of the underlying note.
     */
    @Override
    public double getFrequency() {
        return inner.getFrequency();
    }

    /**
     * Returns the duration of the decorated note, increased by 80%.
     *
     * This method multiplies the base note's duration by 1.8 and rounds it
     * Normally the fermata is made by the artist but for our programs
     * it is better to define it as a constant.
     *
     * @param tempo The tempo in beats per minute.
     * @return The duration of the fermata note, in milliseconds.
     */
    @Override
    public int getDuration(int tempo) {
        double base = inner.getDuration(tempo) * 1.8;
        return (int) Math.round(base);
    }
}
