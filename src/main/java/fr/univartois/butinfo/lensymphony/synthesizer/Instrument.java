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
    // Added Instruments
    // --------------------------------------------------------------------------------------------------
    TRIANGLE("Triangle",
            TriangleSynthesizer.getInstance()
    ),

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
            SnareDrumSynthesizer.getInstance()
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
                                    i -> 2 * i - 1,
                                    (i, t) -> 1.0 / (2 * i - 1)
                            ),
                            0.005,
                            0.02,
                            0.9,
                            0.1
                    ),
                    0.005,
                    9.0
            )
    ),

    CLARINET("Clarinet",
            new VibratoDecorator(
                    new ADSRSynthesizer(
                            new ComplexHarmonicSynthesizer(
                                    PureNoteSynthesizer.getInstance(),
                                    10,
                                    i -> 2*i-1,
                                    (i, t) -> 1.0 / (Math.pow(2*i - 1, 1.5) * Math.exp(0.8 * t))
                            ),
                            0.04,
                            0.05,
                            0.95,
                            0.3
                    ),
                    0.07,
                    4.5
            )
    ),

    SAXOPHONE("Saxophone",
            new VibratoDecorator(
                    new ADSRSynthesizer(
                            new ComplexHarmonicSynthesizer(
                                    PureNoteSynthesizer.getInstance(),
                                    15,
                                    i -> i,
                                    (i, t) -> 1.0 / (Math.pow(i, 0.8) * Math.exp(0.7 * t))
                            ),
                            0.02,
                            0.07,
                            0.88,
                            0.4
                    ),
                    0.012,
                    6.0
            )
    ),

    TRUMPET("Trumpet",
            new VibratoDecorator(
                    new ADSRSynthesizer(
                            new ComplexHarmonicSynthesizer(
                                    PureNoteSynthesizer.getInstance(),
                                    18, // Nombre très élevé d'harmoniques pour une brillance maximale
                                    i -> i, // Toutes les harmoniques
                                    (i, t) -> 1.0 / (Math.pow(i, 0.6) * Math.exp(1.2 * t))
                                    // Exposant faible sur 'i' (0.6) pour retenir les harmoniques supérieures,
                                    // combiné à une décroissance exponentielle rapide (1.2 * t) pour l'effet "cuivré"
                            ),
                            0.01, // Attaque très rapide (percussive)
                            0.1,  // Decay rapide
                            0.85, // Sustain élevé (tenue du souffle)
                            0.3
                    ),
                    0.015, // Vibrato plus rapide et plus profond que le Saxophone
                    7.0
            )
    ),

    KICK_DRUM("Kick Drum", KickDrumSynthesizer.getInstance()),

    CYMBAL("Cymbal",
           CymbalNoteSynthesizer.getInstance()
    ),

    XYLOPHONE("Xylophone",
            XylophoneSynthesizer.getInstance()
    ),

    TIMPANI("Timpani",
            TimpaniSynthesizer.getInstance()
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