package fr.univartois.butinfo.lensymphony.notes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Disabled;

class PitchClassTests {

    @Test
    void testFromNameValidCases() {

        assertEquals(PitchClass.C, PitchClass.fromName("C"));
        assertEquals(PitchClass.D, PitchClass.fromName("D"));
        assertEquals(PitchClass.E, PitchClass.fromName("E"));
        assertEquals(PitchClass.F, PitchClass.fromName("F"));
        assertEquals(PitchClass.G, PitchClass.fromName("G"));
        assertEquals(PitchClass.A, PitchClass.fromName("A"));
        assertEquals(PitchClass.B, PitchClass.fromName("B"));

        assertEquals(PitchClass.C_SHARP_D_FLAT, PitchClass.fromName("C#"));
        assertEquals(PitchClass.D_SHARP_E_FLAT, PitchClass.fromName("D#"));
        assertEquals(PitchClass.F_SHARP_G_FLAT, PitchClass.fromName("F#"));
        assertEquals(PitchClass.G_SHARP_A_FLAT, PitchClass.fromName("G#"));
        assertEquals(PitchClass.A_SHARP_B_FLAT, PitchClass.fromName("A#"));

    }

    @Test
    void testFromNameCaseInsensitivity() {
        assertEquals(PitchClass.C, PitchClass.fromName("c"));
        assertEquals(PitchClass.D, PitchClass.fromName("d"));
        assertEquals(PitchClass.G, PitchClass.fromName("g"));

        assertEquals(PitchClass.C_SHARP_D_FLAT, PitchClass.fromName("c#"));
        assertEquals(PitchClass.D_SHARP_E_FLAT, PitchClass.fromName("d#"));
        assertEquals(PitchClass.A_SHARP_B_FLAT, PitchClass.fromName("a#"));
    }

    @Test
    void testFromNameInvalidCaseThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> PitchClass.fromName("H"));
        assertThrows(IllegalArgumentException.class, () -> PitchClass.fromName("E#"));
        assertThrows(IllegalArgumentException.class, () -> PitchClass.fromName("Cb"));
        assertThrows(IllegalArgumentException.class, () -> PitchClass.fromName("DB"));
        assertThrows(IllegalArgumentException.class, () -> PitchClass.fromName(""));
        assertThrows(NullPointerException.class, () -> PitchClass.fromName(null));
    }
}