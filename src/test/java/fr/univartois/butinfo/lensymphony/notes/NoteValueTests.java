package fr.univartois.butinfo.lensymphony.notes;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NoteValueTests {

    @Test
    void testDurationCalculation() {
        assertEquals(4000, NoteValue.WHOLE.duration(60));
        assertEquals(2000, NoteValue.HALF.duration(60));
        assertEquals(1000, NoteValue.QUARTER.duration(60));
        assertEquals(500, NoteValue.EIGHTH.duration(60));
        assertEquals(250, NoteValue.SIXTEENTH.duration(60));
        assertEquals(125, NoteValue.THIRTY_SECOND.duration(60));
        assertEquals(62, NoteValue.SIXTY_FOURTH.duration(60));
        assertEquals(31, NoteValue.ONE_HUNDRED_TWENTY_EIGHTH.duration(60));
        assertEquals(15, NoteValue.TWO_HUNDRED_FIFTY_SIXTH.duration(60));

        assertEquals(2000, NoteValue.WHOLE.duration(120));
        assertEquals(500, NoteValue.QUARTER.duration(120));
    }

    @Test
    void testFromStringValidCases() {
        assertEquals(NoteValue.WHOLE, NoteValue.fromString("whole"));
        assertEquals(NoteValue.HALF, NoteValue.fromString("half"));
        assertEquals(NoteValue.QUARTER, NoteValue.fromString("quarter"));
        assertEquals(NoteValue.EIGHTH, NoteValue.fromString("eighth"));
        assertEquals(NoteValue.SIXTEENTH, NoteValue.fromString("16th"));
        assertEquals(NoteValue.THIRTY_SECOND, NoteValue.fromString("32nd"));
        assertEquals(NoteValue.SIXTY_FOURTH, NoteValue.fromString("64th"));
        assertEquals(NoteValue.ONE_HUNDRED_TWENTY_EIGHTH, NoteValue.fromString("128th"));
        assertEquals(NoteValue.TWO_HUNDRED_FIFTY_SIXTH, NoteValue.fromString("256th"));
    }

    @Test
    void testFromStringCaseInsensitivity() {
        assertEquals(NoteValue.HALF, NoteValue.fromString("hAlF"));
        assertEquals(NoteValue.QUARTER, NoteValue.fromString("QUARTER"));
        assertEquals(NoteValue.SIXTEENTH, NoteValue.fromString("16TH"));
    }

    @Test
    void testFromStringInvalidCase() {
        assertThrows(IllegalArgumentException.class, () -> NoteValue.fromString("unknown"));
        assertThrows(IllegalArgumentException.class, () -> NoteValue.fromString(""));
    }
}