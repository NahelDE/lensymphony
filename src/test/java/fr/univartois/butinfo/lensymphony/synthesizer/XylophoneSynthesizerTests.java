package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class XylophoneSynthesizerTests {

    @Test
    void testSingleton() {
        assertSame(XylophoneSynthesizer.getInstance(), XylophoneSynthesizer.getInstance());
    }

    @Test
    void testSynthesizeLength() {
        NotePitch pitch = NotePitch.of(PitchClass.C, 5);
        Note note = new MusicalNote(pitch, NoteValue.QUARTER);
        XylophoneSynthesizer synth = XylophoneSynthesizer.getInstance();
        double[] samples = synth.synthesize(note, 120, 0.8);

        int expectedLength = (int) (note.getDuration(120) / 1000.0 * NoteSynthesizer.SAMPLE_RATE);
        assertEquals(expectedLength, samples.length);
    }
}
