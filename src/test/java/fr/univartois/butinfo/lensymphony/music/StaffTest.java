package fr.univartois.butinfo.lensymphony.music;

import fr.univartois.butinfo.lensymphony.synthesizer.Instrument;
import fr.univartois.butinfo.lensymphony.notes.Note;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Iterator;

class StaffTest {

    // Classe factice pour simuler une Note
    private static class FakeNote implements Note {
        private final double frequency;
        private final int duration;

        public FakeNote(double frequency, int duration) {
            this.frequency = frequency;
            this.duration = duration;
        }

        @Override
        public double getFrequency() {
            return frequency;
        }

        @Override
        public int getDuration(int tempo) {
            return duration;
        }
    }

    @Test
    void testAddAndIterateNotes() {
        Staff staff = new Staff(Instrument.PIANO); // exemple avec piano
        Note note1 = new FakeNote(440.0, 500);
        Note note2 = new FakeNote(880.0, 250);

        staff.addNote(note1);
        staff.addNote(note2);

        // Vérifie le nombre de notes
        assertEquals(2, staff.size());

        // Vérifie l'itération
        Iterator<Note> it = staff.iterator();
        assertTrue(it.hasNext());
        assertEquals(note1, it.next());
        assertTrue(it.hasNext());
        assertEquals(note2, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testGetInstrument() {
        Staff staff = new Staff(Instrument.GUITAR);
        assertEquals(Instrument.GUITAR, staff.getInstrument());
    }
}
