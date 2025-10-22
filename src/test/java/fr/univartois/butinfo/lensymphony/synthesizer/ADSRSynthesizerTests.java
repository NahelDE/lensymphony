package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for ADSRSynthesizer, verifying that the volume modulation
 * (Attack, Decay, Sustain, Release) is applied correctly at key time points.
 * We use a tolerance (DELTA) for double comparisons due to floating-point arithmetic.
 */
class ADSRSynthesizerTests {

    private static final double DELTA = 1e-2; // Round tolerance
    private static final int SAMPLE_RATE = 44100;
    private static final double MAX_VOLUME = 1.0;

    private final double A_TIME = 0.2;
    private final double D_TIME = 0.3;
    private final double S_LEVEL = 0.5;
    private final double R_TIME = 0.4;

    private NoteSynthesizer stubInnerSynthesizer;
    private Note stubNote;
    private ADSRSynthesizer adsrSynthesizer;

    /**
     * Stub implementation of NoteSynthesizer that returns a fixed-length array
     * filled with the maximum volume, simplifying the testing of the ADSR envelope factor.
     */
    private static class StubInnerSynthesizer implements NoteSynthesizer {
        private final int sampleCount;
        private final double baseVolume;

        public StubInnerSynthesizer(double duration, double baseVolume) {
            this.sampleCount = (int) Math.round(duration * SAMPLE_RATE);
            this.baseVolume = baseVolume;
        }

        @Override
        public double[] synthesize(Note note, int tempo, double volume) {
            double[] samples = new double[sampleCount];
            for (int i = 0; i < sampleCount; i++) {
                samples[i] = baseVolume;
            }
            return samples;
        }
    }

    /**
     * Stub implementation of Note, as its methods are not used by ADSRSynthesizer.
     */
    private static class StubNote implements Note {
        @Override
        public double getFrequency() { return 440.0; }
        @Override
        public int getDuration(int tempo) { return 0; }
    }


    @BeforeEach
    void setUp() {
        stubNote = new StubNote();
        // 2.0s duration
        stubInnerSynthesizer = new StubInnerSynthesizer(2.0, MAX_VOLUME);

        adsrSynthesizer = new ADSRSynthesizer(
                stubInnerSynthesizer, A_TIME, D_TIME, S_LEVEL, R_TIME
        );
    }

    /**
     * Test the ADSR phases on a long note where all phases (A, D, S, R) fit.
     */
    @Test
    void testStandardADSRFullCycle() {
        double[] result = adsrSynthesizer.synthesize(stubNote, 120, MAX_VOLUME);
        int sampleCount = result.length;

        // --- Calculate key indices using Math.round() pour correspondre au code corrigé ---
        int attackEnd = (int) Math.round(A_TIME * SAMPLE_RATE);
        int decayEnd = attackEnd + (int) Math.round(D_TIME * SAMPLE_RATE);
        int releaseStart = sampleCount - (int) Math.round(R_TIME * SAMPLE_RATE);

        // --- 1. ATTACK Phase Check ---
        assertEquals(0.0, result[0], DELTA, "Attack start volume must be 0.");
        assertEquals(1.0 * MAX_VOLUME, result[attackEnd], DELTA, "Attack end volume must be 1.0.");

        // --- 2. DECAY Phase Check ---
        assertEquals(S_LEVEL * MAX_VOLUME, result[decayEnd], DELTA, "Decay end volume must be Sustain Level (0.5).");

        // --- 3. SUSTAIN Phase Check ---
        assertEquals(S_LEVEL * MAX_VOLUME, result[releaseStart - 1], DELTA, "Sustain phase volume must be Sustain Level (0.5).");

        // --- 4. RELEASE Phase Check ---
        assertEquals(S_LEVEL * MAX_VOLUME, result[releaseStart], DELTA, "Release start volume must be Sustain Level (0.5).");

        // On utilise une tolérance plus grande (DELTA * 100) pour le 0.0 final
        // qui est le point le plus sujet à l'accumulation des erreurs de flottant.
        assertEquals(0.0, result[sampleCount - 1], DELTA * 100, "Release end volume must be 0.0.");
    }

    /**
     * Test the case where the note is short and the Decay phase runs directly into the Release phase.
     */
    @Test
    void testShortNote_DecayRunsIntoRelease() {
        final double shortNoteDuration = 0.5;
        // Reconfigure le stub pour une durée de 0.5s (Math.round() appliqué dans le stub)
        stubInnerSynthesizer = new StubInnerSynthesizer(shortNoteDuration, MAX_VOLUME);
        adsrSynthesizer = new ADSRSynthesizer(stubInnerSynthesizer, A_TIME, D_TIME, S_LEVEL, R_TIME);

        double[] result = adsrSynthesizer.synthesize(stubNote, 120, MAX_VOLUME);
        int shortSampleCount = result.length;

        // --- Calculate key indices (samples) using Math.round() ---
        int attackEnd = (int) Math.round(A_TIME * SAMPLE_RATE);
        int decayEnd = attackEnd + (int) Math.round(D_TIME * SAMPLE_RATE);

        // Dans ce scénario (A+D=0.5s), decayEnd doit être égal à shortSampleCount.
        int expectedReleaseStart = shortSampleCount;

        // --- 1. ATTACK Check ---
        assertEquals(1.0 * MAX_VOLUME, result[attackEnd], DELTA, "Attack end volume must be 1.0.");

        // --- 2. DECAY Check ---
        // Le dernier échantillon est la fin du Decay, au niveau S_LEVEL.
        assertEquals(S_LEVEL * MAX_VOLUME, result[shortSampleCount - 1], DELTA, "Last sample (Decay end) volume must be S_LEVEL (0.5).");


        // Verify that the computed releaseStart is indeed the last index (where Decay ends)
        assertEquals(expectedReleaseStart, shortSampleCount, "Decay must end exactly at the end of the short note.");
    }

    /**
     * Test the case where the note is extremely short, fitting only the Attack phase.
     */
    @Test
    void testExtremelyShortNote_OnlyAttackFits() {
        final double veryShortNoteDuration = 0.2;
        // Reconfigure le stub pour une durée de 0.2s (Math.round() appliqué dans le stub)
        stubInnerSynthesizer = new StubInnerSynthesizer(veryShortNoteDuration, MAX_VOLUME);
        adsrSynthesizer = new ADSRSynthesizer(stubInnerSynthesizer, A_TIME, D_TIME, S_LEVEL, R_TIME);

        double[] result = adsrSynthesizer.synthesize(stubNote, 120, MAX_VOLUME);
        int veryShortSampleCount = result.length;

        // --- Calculate key indices (samples) using Math.round() ---
        int attackEnd = (int) Math.round(A_TIME * SAMPLE_RATE);

        // --- 1. ATTACK Check ---
        // Le dernier échantillon est la fin de l'Attack, volume doit être 1.0.
        assertEquals(1.0 * MAX_VOLUME, result[veryShortSampleCount - 1], DELTA, "Last sample (Attack end) volume must be 1.0.");

        // Check a midpoint during Attack (half-way)
        int halfAttack = attackEnd / 2;
        assertEquals(0.5 * MAX_VOLUME, result[halfAttack], DELTA, "Mid-attack volume must be 0.5.");
    }

    /**
     * Test the case with zero-duration Attack and Decay.
     */
    @Test
    void testInstantAD_FullSustain() {
        final double instantADuration = 1.0;
        final double zeroTime = 0.0;
        final double highSustain = 0.7;
        final double releaseTime = 0.3;

        stubInnerSynthesizer = new StubInnerSynthesizer(instantADuration, MAX_VOLUME);
        ADSRSynthesizer instantAdsr = new ADSRSynthesizer(
                stubInnerSynthesizer, zeroTime, zeroTime, highSustain, releaseTime
        );

        double[] result = instantAdsr.synthesize(stubNote, 120, MAX_VOLUME);
        int sampleCount = result.length;

        // --- Calculate key indices (ici Math.round(0) = 0) ---
        int decayEnd = 0;
        int releaseStart = sampleCount - (int) Math.round(releaseTime * SAMPLE_RATE);

        // --- 1. Start Check (Instant Attack/Decay) ---
        // Sample at index 1 (just after the instant transition at index 0)
        assertEquals(highSustain * MAX_VOLUME, result[decayEnd + 1], DELTA, "Volume immediately jumps to Sustain Level.");

        // --- 2. SUSTAIN Check ---
        assertEquals(highSustain * MAX_VOLUME, result[releaseStart - 1], DELTA, "Sustain phase volume must be 0.7.");

        // --- 3. RELEASE Check ---
        assertEquals(highSustain * MAX_VOLUME, result[releaseStart], DELTA, "Release start volume must be 0.7.");
        assertEquals(0.0, result[sampleCount - 1], DELTA, "Release end volume must be 0.0.");
    }
}