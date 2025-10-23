package fr.univartois.butinfo.lensymphony.synthesizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Provides comprehensive unit tests for the {@link Instrument} enumeration.
 * These tests ensure:
 * 1. All instrument constants are initialized with the correct display names.
 * 2. Every instrument has a non-null synthesizer instance.
 * 3. Specialized instruments (percussion) correctly reference their respective singleton instances.
 * 4. Decorated instruments are of the expected top-level decorator type.
 */
public class InstrumentTests {

    /**
     * Tests that a representative set of instrument constants are initialized
     * with the expected display names.
     */
    @Test
    void testInstrumentNames() {
        assertEquals("Piano", Instrument.PIANO.getName(), "The name for PIANO should be 'Piano'.");
        assertEquals("Violin", Instrument.VIOLIN.getName(), "The name for VIOLIN should be 'Violin'.");
        assertEquals("Guitar", Instrument.GUITAR.getName(), "The name for GUITAR should be 'Guitar'.");
        assertEquals("Flute", Instrument.FLUTE.getName(), "The name for FLUTE should be 'Flute'.");
        assertEquals("Rich Synth", Instrument.SYNTH1.getName(), "The name for SYNTH1 should be 'Rich Synth'.");
        assertEquals("Triangle", Instrument.TRIANGLE.getName(), "The name for TRIANGLE should be 'Triangle'.");
        assertEquals("Synth Bass", Instrument.SYNTH_BASS.getName(), "The name for SYNTH_BASS should be 'Synth Bass'.");
        assertEquals("Snare Drum", Instrument.SNARE_DRUM.getName(), "The name for SNARE_DRUM should be 'Snare Drum'.");
        assertEquals("Ocarina", Instrument.OCARINA.getName(), "The name for OCARINA should be 'Ocarina'.");
        assertEquals("Bit Sound", Instrument.BIT_SOUND.getName(), "The name for BIT_SOUND should be 'Bit Sound'.");
        assertEquals("Kick Drum", Instrument.KICK_DRUM.getName(), "The name for KICK_DRUM should be 'Kick Drum'.");
        assertEquals("Cymbal", Instrument.CYMBAL.getName(), "The name for CYMBAL should be 'Cymbal'.");
        assertEquals("Timpani", Instrument.TIMPANI.getName(), "The name for TIMPANI should be 'Timpani'.");

    }

    /**
     * Tests that the synthesizer field for EVERY instrument constant is not null,
     * confirming successful initialization.
     */
    @Test
    void testAllSynthesizersNotNull() {
        for (Instrument instrument : Instrument.values()) {
            assertNotNull(instrument.getSynthesizer(), "The synthesizer for " + instrument.name() + " should not be null.");
        }
    }

    /**
     * Tests that specialized percussion instruments correctly reference their
     * unique singleton instances.
     */
    @Test
    void testSpecializedSynthesizerSingletons() {
        // Test percussion singletons
        assertSame(SnareDrumSynthesizer.getInstance(), Instrument.SNARE_DRUM.getSynthesizer(), "SNARE_DRUM must reference SnareDrumSynthesizer's singleton.");
        assertSame(KickDrumSynthesizer.getInstance(), Instrument.KICK_DRUM.getSynthesizer(), "KICK_DRUM must reference KickDrumSynthesizer's singleton.");
        assertSame(CymbalNoteSynthesizer.getInstance(), Instrument.CYMBAL.getSynthesizer(), "CYMBAL must reference CymbalNoteSynthesizer's singleton.");
        assertSame(TimpaniSynthesizer.getInstance(), Instrument.TIMPANI.getSynthesizer(), "TIMPANI must reference TimpaniSynthesizer's singleton.");
        assertSame(TriangleSynthesizer.getInstance(), Instrument.TRIANGLE.getSynthesizer(), "TRIANGLE must reference TriangleSynthesizer's singleton.");
    }

    /**
     * Tests the top-level type of decorated synthesizers.
     * This ensures the decorator chain starts with the expected class (e.g., ADSR, Vibrato).
     */
    @Test
    void testDecoratedSynthesizerTypes() {
        // PIANO should start with ADSR
        assertTrue(Instrument.PIANO.getSynthesizer() instanceof ADSRSynthesizer, "PIANO synthesizer should be an ADSRSynthesizer.");

        // VIOLIN should start with Vibrato
        assertTrue(Instrument.VIOLIN.getSynthesizer() instanceof VibratoDecorator, "VIOLIN synthesizer should be a VibratoDecorator.");

        // FLUTE should start with Vibrato
        assertTrue(Instrument.FLUTE.getSynthesizer() instanceof VibratoDecorator, "FLUTE synthesizer should be a VibratoDecorator.");

        // OCARINA should start with NoiseSynthesizer
        assertTrue(Instrument.OCARINA.getSynthesizer() instanceof NoiseSynthesizer, "OCARINA synthesizer should be a NoiseSynthesizer.");

        // SYNTH1 should be a ComplexHarmonicSynthesizer (no top-level decorator)
        assertTrue(Instrument.SYNTH1.getSynthesizer() instanceof ComplexHarmonicSynthesizer, "SYNTH1 synthesizer should be a ComplexHarmonicSynthesizer.");
    }
}