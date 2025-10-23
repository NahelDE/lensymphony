package fr.univartois.butinfo.lensymphony.synthesizer;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import fr.univartois.butinfo.lensymphony.notes.Note;

/**
 * Fournit des tests unitaires pour la classe {@link SnareDrumSynthesizer}.
 */
public class SnareDrumSynthesizerTests {

    // Constante de tolérance pour les comparaisons en virgule flottante
    private static final double DELTA = 1e-4;

    // Définitions de test basées sur les constantes de SnareDrumSynthesizer
    private static final double ATTACK_DURATION = 0.005; // 5 ms
    private static final double SAMPLE_RATE = 44100.0;
    private static final int TEMPO = 60; // 60 BPM -> 1 beat = 1000 ms

    /**
     * Classe d'aide pour simuler une Note avec une durée connue.
     * La méthode getDuration(tempo) retourne la durée en millisecondes.
     */
    private static class TestNote implements Note {
        private final long durationMs;
        private final double frequency;

        public TestNote(long durationMs, double frequency) {
            this.durationMs = durationMs;
            this.frequency = frequency;
        }

        @Override
        public double getFrequency() {
            return this.frequency;
        }

        @Override
        public int getDuration(int tempo) {
            // Dans ce contexte, ignorer le tempo et retourner la durée fixe
            return Math.toIntExact(this.durationMs);
        }
    }

    /**
     * Teste que la classe implémente correctement le patron Singleton.
     */
    @Test
    void testIsSingleton() {
        SnareDrumSynthesizer instance1 = SnareDrumSynthesizer.getInstance();
        SnareDrumSynthesizer instance2 = SnareDrumSynthesizer.getInstance();
        assertSame(instance1, instance2, "getInstance() doit retourner la même instance (Singleton).");
    }

    /**
     * Teste que la méthode synthesize() retourne un tableau valide.
     */
    @Test
    void testSynthesizeReturnsValidArray() {
        Note note = new TestNote(500, 440.0); // 0.5s
        SnareDrumSynthesizer synthesizer = SnareDrumSynthesizer.getInstance();
        double[] samples = synthesizer.synthesize(note, TEMPO, 1.0);

        assertNotNull(samples, "Le tableau d'échantillons ne doit pas être null.");
        assertTrue(samples.length > 0, "Le tableau d'échantillons ne doit pas être vide.");

        int expectedLength = (int) Math.round(0.5 * SAMPLE_RATE);
        assertEquals(expectedLength, samples.length, "La longueur du tableau doit correspondre à la durée de 0.5s.");
    }

    /**
     * Teste les conditions aux limites de l'enveloppe (Attack et Decay).
     */
    @Test
    void testEnvelopeBoundaries() {
        // Note de 1 seconde (1000 ms)
        Note note = new TestNote(1000, 440.0);
        SnareDrumSynthesizer synthesizer = SnareDrumSynthesizer.getInstance();
        double volume = 1.0;
        double[] samples = synthesizer.synthesize(note, TEMPO, volume);

        // 1. Début de l'Attaque (t=0, i=0)
        // L'enveloppe e(t) = t/a, donc e(0) = 0.
        // Le premier échantillon devrait être très proche de 0 (0 * bruit).
        assertEquals(0.0, samples[0], DELTA, "Le premier échantillon (t=0) doit être 0.");

        // 2. Fin de l'échantillon (garantie anti-click)
        // La dernière valeur doit être forcée à 0.0.
        assertEquals(0.0, samples[samples.length - 1], DELTA, "Le dernier échantillon doit être 0.0.");

        // 3. Fin de l'Attaque / Début de la Décroissance (t ≈ a)
        // L'indice de transition I_a est l'indice qui commence la phase de Decay (t >= a).
        int attackSamples = (int) Math.round(ATTACK_DURATION * SAMPLE_RATE);

        // Test de l'échantillon juste AVANT le pic (i = I_a - 1)
        int prePeakIndex = attackSamples - 1;
        double t_prePeak = (double) prePeakIndex / SAMPLE_RATE;
        double expected_prePeak_envelope = t_prePeak / ATTACK_DURATION; // t/a

        // Comme le bruit est généré aléatoirement, nous testons que l'amplitude MAX du sample est proche de l'enveloppe
        // Note: Nous ne pouvons pas tester l'égalité stricte car samples[i] = V * e(t) * random.nextDouble(-1, 1)
        // Nous testons si l'amplitude est bien encadrée.
        assertTrue(Math.abs(samples[prePeakIndex]) <= volume * expected_prePeak_envelope + DELTA,
                "L'amplitude à l'indice pré-pic doit être <= e(t) * V.");

        // Test de l'échantillon AU DÉBUT du Decay (i = I_a)
        int peakIndex = attackSamples;
        double t_peak = (double) peakIndex / SAMPLE_RATE;
        double expected_peak_envelope = Math.exp(15.0 * (ATTACK_DURATION - t_peak)); // exp(15 * (a-t))

        // L'enveloppe devrait être très proche de 1.0 au pic (~0.9998)
        assertTrue(Math.abs(samples[peakIndex]) <= volume * expected_peak_envelope + DELTA,
                "L'amplitude au pic du Decay doit être <= e(t) * V.");
        assertTrue(Math.abs(samples[peakIndex]) > 0.5 * volume,
                "L'amplitude au pic doit être élevée (supérieure à 0.5 * V).");
    }

    /**
     * Teste la présence de bruit (vérifie que les échantillons ne sont pas tous nuls
     * et qu'il y a des variations aléatoires).
     */
    @Test
    void testContainsNoiseAndIsBounded() {
        Note note = new TestNote(50, 440.0); // Note très courte (50 ms)
        SnareDrumSynthesizer synthesizer = SnareDrumSynthesizer.getInstance();
        double volume = 0.8;
        double[] samples1 = synthesizer.synthesize(note, TEMPO, volume);
        double[] samples2 = synthesizer.synthesize(note, TEMPO, volume); // Deuxième exécution pour vérifier le bruit

        boolean allZero = true;
        for (double sample : samples1) {
            if (Math.abs(sample) > 0.0) {
                allZero = false;
                break;
            }
        }
        assertFalse(allZero, "Les échantillons ne doivent pas être tous nuls.");

        // Vérifie que l'amplitude est bien encadrée par le volume (V * e(t) <= V)
        for (double sample : samples1) {
            assertTrue(Math.abs(sample) <= volume + DELTA, "L'amplitude max ne doit pas dépasser le volume.");
        }

        // Vérifie qu'il y a des différences significatives entre deux exécutions (preuve de l'aléatoire/bruit)
        int diffCount = 0;
        for (int i = 0; i < samples1.length; i++) {
            if (Math.abs(samples1[i] - samples2[i]) > DELTA) {
                diffCount++;
            }
        }
        // Pour un son de 50 ms (~2200 échantillons), on s'attend à de nombreuses différences
        assertTrue(diffCount > samples1.length / 2, "Les deux synthèses doivent être différentes (présence de bruit).");
    }

    /**
     * Teste le cas où la fréquence est 0.0 (silence ou percussion sans tonalité).
     * Dans votre code, cela renvoie un tableau d'échantillons vides.
     */
    @Test
    void testZeroFrequency() {
        Note note = new TestNote(500, 0.0);
        SnareDrumSynthesizer synthesizer = SnareDrumSynthesizer.getInstance();
        double[] samples = synthesizer.synthesize(note, TEMPO, 1.0);

        // Votre implémentation utilise 'if(note.getFrequency() > 0.0)',
        // ce qui résulte en un tableau vide (ou non rempli) si frequency <= 0.
        // Si la taille est 0, c'est que la gestion de la fréquence zéro n'a pas été implémentée.
        // Puisque la caisse claire est une percussion, elle devrait quand même produire du son.
        // Cependant, nous testons le comportement ACTUEL de la classe.

        // Dans votre code: 'samples' est initialisé à la bonne taille, mais rempli uniquement si frequency > 0.
        // Si frequency <= 0, il retourne un tableau de zéros.

        boolean allZero = true;
        for (double sample : samples) {
            if (Math.abs(sample) > 0.0) {
                allZero = false;
                break;
            }
        }
        assertTrue(allZero, "Si la fréquence est 0, le tableau doit contenir uniquement des zéros.");
        assertTrue(samples.length > 0, "Le tableau doit être de la bonne taille même si la fréquence est 0.");
    }
}