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

//    PIANO("Piano", PureNoteSynthesizer.getInstance()),
//
//
//    VIOLIN("Violin", PureNoteSynthesizer.getInstance()),
//
//
//    GUITAR("Guitar", PureNoteSynthesizer.getInstance()),
//
//
//    SYNTH1("Rich Synth", new HarmonicSynthesizer(PureNoteSynthesizer.getInstance(), 10));

    PIANO("Piano",
            new ADSRSynthesizer(
                    new ComplexHarmonicSynthesizer(
                            PureNoteSynthesizer.getInstance(),
                            10,
                            i -> i, // h(i) = i
                            (i, t) -> Math.exp(-2 * i * t) / i // a(i, t) = exp(-2*i*t)/i
                    ),
                    0.01, 0.3, 0.2, 0.5
            )
    ),

    VIOLIN("Violin",
            new VibratoDecorator(
                    new ADSRSynthesizer(
                            new ComplexHarmonicSynthesizer(
                                    PureNoteSynthesizer.getInstance(),
                                    10,
                                    i -> i,
                                    (i, t) -> 1.0 / Math.sqrt(i) // simple harmonic decay
                            ),
                            0.1, 0.2, 0.7, 0.3
                    ),
                    0.01, 5
            )
    ),

    GUITAR("Guitar",
            new VibratoDecorator(
                    new ADSRSynthesizer(
                            new ComplexHarmonicSynthesizer(
                                    PureNoteSynthesizer.getInstance(),
                                    8,
                                    i -> i,
                                    (i, t) -> 1.5 / i
                            ),
                            0.008, 0.05, 0.2, 2.5
                    ),
                    0.02, 3
            )
    ),

    FLUTE("Flute",
            new VibratoDecorator(
                    new NoiseSynthesizer(
                            new ADSRSynthesizer(
                                    new ComplexHarmonicSynthesizer(
                                            PureNoteSynthesizer.getInstance(),
                                            5,
                                            i -> 2*i-1, // odd harmonics
                                            (i, t) -> 1 / Math.pow(3, i-1)
                                    ),
                                    0.09, 0.0, 1.0, 0.3
                            ),
                            0.003
                    ),
                    0.01, 5
            )
    ),

    SYNTH1("Rich Synth",
            new ComplexHarmonicSynthesizer(
                    PureNoteSynthesizer.getInstance(),
                    10,
                    i -> i,
                    (i, t) -> 1.0 / Math.sqrt(i)
            )
    );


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
