package fr.univartois.butinfo.lensymphony.synthesizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/**
 * Provides unit tests for the {@link Instrument} enumeration.
 * These tests ensure that the instrument constants are correctly initialized,
 * that their names are accurate, and that they all correctly reference the
 * singleton instance of {@link PureNoteSynthesizer}.</p>
 */
public class InstrumentTests {

    /**
     * Tests that the instrument constants are initialized with the expected display names.
     */
    @Test
    void testInstrumentNames() {
        assertEquals("Piano", Instrument.PIANO.getName(), "The name for PIANO should be 'Piano'.");
        assertEquals("Violin", Instrument.VIOLIN.getName(), "The name for VIOLIN should be 'Violin'.");
        assertEquals("Guitar", Instrument.GUITAR.getName(), "The name for GUITAR should be 'Guitar'.");
    }

    /**
     * Tests that the synthesizer field for each instrument constant is not null,
     * confirming successful initialization with the singleton instance.
     */
    @Test
    void testSynthesizerNotNull() {
        assertNotNull(Instrument.PIANO.synthesizer, "The synthesizer for PIANO should not be null.");
        assertNotNull(Instrument.VIOLIN.synthesizer, "The synthesizer for VIOLIN should not be null.");
        assertNotNull(Instrument.GUITAR.synthesizer, "The synthesizer for GUITAR should not be null.");
    }

    /**
     * Tests that all instrument constants reference the exact same singleton instance
     * of {@link PureNoteSynthesizer}, verifying the integrity of the design pattern.
     */
    @Test
    void testSynthesizerIsSingletonInstance() {
        PureNoteSynthesizer expectedSynthesizer = PureNoteSynthesizer.getInstance();
        assertSame(expectedSynthesizer, Instrument.PIANO.synthesizer, "The PIANO synthesizer instance must be the Singleton instance.");
        assertSame(expectedSynthesizer, Instrument.VIOLIN.synthesizer, "The VIOLIN synthesizer instance must be the Singleton instance.");
        assertSame(expectedSynthesizer, Instrument.GUITAR.synthesizer, "The GUITAR synthesizer instance must be the Singleton instance.");
    }
}