package fr.univartois.butinfo.lensymphony.notes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NotePitchTests {

    @Test
    void testOfBaseCaseAndUniqueness() {
        NotePitch c4_1 = NotePitch.of(PitchClass.C, 4);
        NotePitch c4_2 = NotePitch.of(PitchClass.C, 4);
        assertSame(c4_1, c4_2, "NotePitch instances should be the same for the same pitch and octave.");
        NotePitch a4 = NotePitch.of(PitchClass.A, 4);
        assertEquals(440.0, a4.frequency(), 0.0001, "A4 frequency must be 440.0 Hz.");
    }

    @Test
    void testAlterNoOctaveChange() {
        NotePitch c4 = NotePitch.of(PitchClass.C, 4);
        NotePitch cSharp4 = c4.alter(1);
        NotePitch cSharp4Expected = NotePitch.of(PitchClass.C_SHARP_D_FLAT, 4);
        assertEquals(cSharp4Expected.frequency(), cSharp4.frequency(), 0.0001, "Alteration by +1 semitone must produce the correct frequency.");
    }

    @Test
    void testSharp() {
        NotePitch f3 = NotePitch.of(PitchClass.F, 3);
        NotePitch fSharp3 = f3.sharp();
        NotePitch fSharp3Expected = NotePitch.of(PitchClass.F_SHARP_G_FLAT, 3);
        assertEquals(fSharp3Expected.frequency(), fSharp3.frequency(), 0.0001, "Sharp() must produce the correct frequency.");
    }

    @Test
    void testFlat() {
        NotePitch a5 = NotePitch.of(PitchClass.A, 5);
        NotePitch aFlat5 = a5.flat();
        NotePitch aFlat5Expected = NotePitch.of(PitchClass.G_SHARP_A_FLAT, 5);
        assertEquals(aFlat5Expected.frequency(), aFlat5.frequency(), 0.0001, "Flat() must produce the correct frequency.");
    }

    @Test
    void testAlterWithOctaveJumpUp() {
        NotePitch b4 = NotePitch.of(PitchClass.B, 4);
        NotePitch c5 = b4.alter(1);
        NotePitch c5Expected = NotePitch.of(PitchClass.C, 5);
        assertEquals(c5Expected.frequency(), c5.frequency(), 0.0001, "Alteration with jump up must produce the correct frequency.");
    }

    @Test
    void testAlterWithOctaveJumpDown() {
        NotePitch c4 = NotePitch.of(PitchClass.C, 4);
        NotePitch b3 = c4.alter(-1);
        NotePitch b3Expected = NotePitch.of(PitchClass.B, 3);
        assertEquals(b3Expected.frequency(), b3.frequency(), 0.0001, "Alteration with jump down must produce the correct frequency.");
    }

    @Test
    void testSharpWithOctaveJump() {
        NotePitch b4 = NotePitch.of(PitchClass.B, 4);
        NotePitch c5 = b4.sharp();
        NotePitch c5Expected = NotePitch.of(PitchClass.C, 5);
        assertEquals(c5Expected.frequency(), c5.frequency(), 0.0001, "sharp() with octave jump must produce the correct frequency.");
    }

    @Test
    void testFlatWithOctaveJump() {
        NotePitch c4 = NotePitch.of(PitchClass.C, 4);
        NotePitch b3 = c4.flat();
        NotePitch b3Expected = NotePitch.of(PitchClass.B, 3);
        assertEquals(b3Expected.frequency(), b3.frequency(), 0.0001, "flat() with octave jump must produce the correct frequency.");
    }

    @Test
    void testOfThrowsExceptionWhenTooLow() {
        assertThrows(IllegalArgumentException.class, () -> NotePitch.of(PitchClass.C, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> NotePitch.of(PitchClass.E, 0, -5));
    }

    @Test
    void testOfThrowsExceptionWhenTooHigh() {
        assertThrows(IllegalArgumentException.class, () -> NotePitch.of(PitchClass.B, 8, 1));
        assertThrows(IllegalArgumentException.class, () -> NotePitch.of(PitchClass.F, 8, 7));
    }
}