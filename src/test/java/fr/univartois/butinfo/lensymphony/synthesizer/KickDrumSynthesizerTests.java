package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KickDrumSynthesizerTests {

    @Test
    void testSingleton() {
        KickDrumSynthesizer instance1 = KickDrumSynthesizer.getInstance();
        KickDrumSynthesizer instance2 = KickDrumSynthesizer.getInstance();
        assertSame(instance1, instance2, "getInstance() should return the same instance");
    }

    @Test
    void testSynthesizeLength() {
        NotePitch pitch = NotePitch.of(PitchClass.C, 2); // Corrected
        Note note = new MusicalNote(pitch, NoteValue.QUARTER);
        KickDrumSynthesizer synth = KickDrumSynthesizer.getInstance();
        double[] samples = synth.synthesize(note, 120, 0.8);

        // Duration in milliseconds
        int expectedLength = (int) (note.getDuration(120) / 1000.0 * NoteSynthesizer.SAMPLE_RATE);
        assertEquals(expectedLength, samples.length, "The number of samples should match the note duration");
    }

    @Test
    void testSynthesizeAmplitude() {
        NotePitch pitch = NotePitch.of(PitchClass.C, 2); // Corrected
        Note note = new MusicalNote(pitch, NoteValue.QUARTER);
        KickDrumSynthesizer synth = KickDrumSynthesizer.getInstance();
        double volume = 0.8;
        double[] samples = synth.synthesize(note, 120, volume);

        for (double sample : samples) {
            assertTrue(sample <= volume && sample >= -volume, "Sample values should be within [-volume, volume]");
        }
    }
}
