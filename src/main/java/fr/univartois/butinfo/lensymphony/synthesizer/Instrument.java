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
    ),

    // --------------------------------------------------------------------------------------------------
    // INSTRUMENTS AJOUTÉS
    // --------------------------------------------------------------------------------------------------

    SYNTH_BASS("Synth Bass",
            new ADSRSynthesizer(
                    new ComplexHarmonicSynthesizer(
                            PureNoteSynthesizer.getInstance(),
                            4,
                            i -> i,
                            (i, t) -> 1.0 / i
                    ),
                    0.005, 0.3, 0.7, 0.1
            )
    ),

    SNARE_DRUM("Snare Drum",
            new ADSRSynthesizer(
                    new NoiseSynthesizer(
                            new ComplexHarmonicSynthesizer(
                                    PureNoteSynthesizer.getInstance(),
                                    2,
                                    i -> i,
                                    (i, t) -> 1.0 / i
                            ),
                            0.5 // Volume du bruit augmenté pour plus de "craquement"
                    ),
                    0.001, 0.1, 0.0, 0.05 // A(clic), D(court), S(zéro), R(court)
            )
    ),

    MARIMBA("Marimba",
            new ADSRSynthesizer(
                    new ComplexHarmonicSynthesizer(
                            PureNoteSynthesizer.getInstance(),
                            8, // peu d’harmoniques
                            i -> i,
                            (i, t) -> {
                                // Les harmoniques du marimba s’éteignent vite, et sont légèrement inharmoniques
                                double inharmonicity = 1 + 0.02 * i; // petites variations de fréquence
                                double harmonicDecay = Math.exp(-3.5 * t * inharmonicity) / Math.pow(i, 1.3);
                                return harmonicDecay;
                            }
                    ),
                    0.002, // attaque rapide
                    0.15,  // decay moyen (résonance naturelle du bois)
                    0.3,   // sustain modéré
                    0.4    // release doux
            )
    ),

    OCARINA("Ocarina",
            new NoiseSynthesizer(
                    new VibratoDecorator(
                            new ADSRSynthesizer(
                                    new ComplexHarmonicSynthesizer(
                                            PureNoteSynthesizer.getInstance(),
                                            14,
                                            i -> i,
                                            (i, t) -> {
                                                double harmonicEnvelope = Math.exp(-1.8 * t) / Math.pow(i, 1.3);

                                                double breathVariation = 1.0 + 0.03 * Math.sin(2 * Math.PI * 6 * t + i * 0.2);

                                                return harmonicEnvelope * breathVariation;
                                            }
                                    ),
                                    0.05,
                                    0.15,
                                    0.85,
                                    0.5
                            ),
                            0.01,
                            5.5
                    ),
                    0.015
            )
    ),

    BIT_SOUND("Bit Sound",
            new VibratoDecorator(
                    new ADSRSynthesizer(
                            new ComplexHarmonicSynthesizer(
                                    PureNoteSynthesizer.getInstance(),
                                    15,
                                    i -> 2 * i - 1, // harmoniques impaires = onde carrée
                                    (i, t) -> 1.0 / (2 * i - 1) // pas de déclin temporel -> son plus "numérique"
                            ),
                            0.005, // attaque très rapide
                            0.02,  // decay quasi nul
                            0.9,   // sustain élevé
                            0.1    // release court
                    ),
                    0.005, // vibrato léger (amplitude faible)
                    9.0    // vibrato rapide (9 Hz ≈ typique des chiptunes)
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