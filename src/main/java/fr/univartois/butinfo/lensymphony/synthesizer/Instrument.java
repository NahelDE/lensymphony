package fr.univartois.butinfo.lensymphony.synthesizer;

/**
 * Represents the available musical instruments in the LenSymphony library.
 * Each instrument is associated with a name and a specific note synthesizer instance
 * used to generate its sound waves.
 *
 * @author Lawniczak Maxence
 * @version 0.1.0
 */
public enum Instrument {
    /**
     * The Piano instrument, using the default pure note synthesizer.
     */
    PIANO("Piano", PureNoteSynthesizer.getInstance()),

    /**
     * The Violin instrument, using the default pure note synthesizer.
     */
    VIOLIN("Violin", PureNoteSynthesizer.getInstance()),

    /**
     * The Guitar instrument, using the default pure note synthesizer.
     */
    GUITAR("Guitar", PureNoteSynthesizer.getInstance()),

    /**
     * A rich, complex synthesizer tone created using the HarmonicNoteSynthesizer decorator
     * with 15 harmonics (assuming this is the configuration chosen).
     */
    SYNTH1("Synthétiseur riche", new HarmonicSynthesizer(PureNoteSynthesizer.getInstance(), 15));

    /**
     * The display name of the instrument.
     */
    final String name;

    /**
     * The synthesizer instance responsible for generating the sound for this instrument.
     * This uses the {@link NoteSynthesizer} interface to support Decorators (like HarmonicNoteSynthesizer).
     */
    final NoteSynthesizer synthesizer;

    /**
     * Constructs a new Instrument.
     *
     * @param name The descriptive name of the instrument.
     * @param synthesizer The synthesizer instance to be used by this instrument.
     */
    Instrument(String name, NoteSynthesizer synthesizer){
        this.name = name;
        this.synthesizer = synthesizer;
    }

    /**
     * Retrieves the descriptive name of the instrument.
     *
     * @return The instrument's name (e.g., "Piano", "Violin").
     */
    public String getName(){
        return name;
    }

    /**
     * Retrieves the NoteSynthesizer instance associated with this instrument.
     *
     * @return The NoteSynthesizer.
     */
    public NoteSynthesizer getSynthesizer() {
        return synthesizer;
    }
}
