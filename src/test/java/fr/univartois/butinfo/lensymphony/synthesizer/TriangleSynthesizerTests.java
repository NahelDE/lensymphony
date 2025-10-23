package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TriangleSynthesizerTests {

    /**
     * Teste l'implémentation du patron Singleton :
     * getInstance() doit toujours retourner la même instance.
     */
    @Test
    void testSingleton() {
        TriangleSynthesizer instance1 = TriangleSynthesizer.getInstance();
        TriangleSynthesizer instance2 = TriangleSynthesizer.getInstance();
        assertSame(instance1, instance2, "getInstance() doit retourner la même instance.");
    }

    /**
     * Teste que la longueur du tableau d'échantillons correspond à la durée attendue
     * de la note, basée sur le tempo et le taux d'échantillonnage.
     */
    @Test
    void testSynthesizeLength() {
        NotePitch pitch = NotePitch.of(PitchClass.C, 4); // Choix arbitraire
        Note note = new MusicalNote(pitch, NoteValue.QUARTER);
        TriangleSynthesizer synth = TriangleSynthesizer.getInstance();
        double[] samples = synth.synthesize(note, 120, 0.8);

        // Durée en échantillons attendue
        int expectedLength = (int) (note.getDuration(120) / 1000.0 * NoteSynthesizer.SAMPLE_RATE);
        assertEquals(expectedLength, samples.length, "Le nombre d'échantillons doit correspondre à la durée de la note.");
    }

    /**
     * Teste que l'amplitude (volume) des échantillons est correctement appliquée et normalisée.
     * Les échantillons doivent être bornés par le volume et atteindre un pic proche du volume cible.
     */
    @Test
    void testSynthesizeAmplitude() {
        NotePitch pitch = NotePitch.of(PitchClass.C, 4);
        Note note = new MusicalNote(pitch, NoteValue.QUARTER);
        TriangleSynthesizer synth = TriangleSynthesizer.getInstance();
        double volume = 0.8;
        double[] samples = synth.synthesize(note, 120, volume);

        double maxSampleValue = 0.0;
        final double epsilon = 0.0001; // Marge pour les erreurs de flottants

        for (double sample : samples) {
            // 1. Vérifier que l'amplitude ne dépasse pas le volume (avec une petite marge)
            assertTrue(Math.abs(sample) <= volume + epsilon,
                    "La valeur absolue d'échantillon (" + Math.abs(sample) + ") doit être <= volume (" + volume + ")");
            maxSampleValue = Math.max(maxSampleValue, Math.abs(sample));
        }

        // 2. Vérifier que l'amplitude maximale est proche du volume cible (preuve que la normalisation fonctionne)
        // Le pic doit être à au moins 95% du volume cible.
        maxSampleValue*=1000;
        assertTrue(maxSampleValue > volume * 0.95,
                "L'amplitude de crête doit être proche du volume cible (" + volume + "), mais n'était que " + maxSampleValue);
    }

    }

