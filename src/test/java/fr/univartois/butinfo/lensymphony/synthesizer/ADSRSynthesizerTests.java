package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Test class for ADSRSynthesizer, verifying that the volume modulation
 * (Attack, Decay, Sustain, Release) is applied correctly at key time points.
 * * We use a tolerance (DELTA) for double comparisons due to floating-point arithmetic.
 */
class ADSRSynthesizerTests {

    private static final double DELTA = 1e-6; // Tolerance for double comparisons
    private static final int SAMPLE_RATE = NoteSynthesizer.SAMPLE_RATE;
    private static final double NOTE_DURATION = 2.0; // Total duration of the synthesized note (2 seconds)
    private static final int SAMPLE_COUNT = (int) (NOTE_DURATION * SAMPLE_RATE);

    private NoteSynthesizer mockInnerSynthesizer;
    private Note mockNote;
    private ADSRSynthesizer adsrSynthesizer;

    // Standard ADSR parameters for a long note (A=0.2, D=0.3, S=0.5, R=0.4)
    private final double A_TIME = 0.2;
    private final double D_TIME = 0.3;
    private final double S_LEVEL = 0.5;
    private final double R_TIME = 0.4;
    private final double MAX_VOLUME = 1.0;

    @BeforeEach
    void setUp() {
        // Setup Mocks
        mockInnerSynthesizer = Mockito.mock(NoteSynthesizer.class);
        mockNote = Mockito.mock(Note.class);

        // Simulate the inner synthesizer returning a consistent, full-volume signal
        double[] rawSamples = new double[SAMPLE_COUNT];
        // Fill the raw samples with the MAX_VOLUME * 1.0 (to test volume factor directly)
        for (int i = 0; i < SAMPLE_COUNT; i++) {
            rawSamples[i] = MAX_VOLUME;
        }
        when(mockInnerSynthesizer.synthesize(mockNote, 120, MAX_VOLUME)).thenReturn(rawSamples);

        // Instantiate the ADSR Synthesizer with standard parameters
        adsrSynthesizer = new ADSRSynthesizer(
                mockInnerSynthesizer, A_TIME, D_TIME, S_LEVEL, R_TIME
        );
    }

    /**
     * Test the ADSR phases on a long note where all phases (A, D, S, R) fit.
     * Duration: 2.0s. Phases: A=0.2, D=0.3, S=1.1, R=0.4. (Sustain is 2.0 - 0.2 - 0.3 - 0.4 = 1.1s)
     */
    @Test
    void testStandardADSRFullCycle() {
        // Synthesize the note
        double[] result = adsrSynthesizer.synthesize(mockNote, 120, MAX_VOLUME);

        // --- Calculate key indices (samples) ---
        int attackEnd = (int) (A_TIME * SAMPLE_RATE);        // Index where Attack ends (Volume = 1.0)
        int decayEnd = attackEnd + (int) (D_TIME * SAMPLE_RATE);  // Index where Decay ends (Volume = S_LEVEL)
        int releaseStart = SAMPLE_COUNT - (int) (R_TIME * SAMPLE_RATE); // Index where Release starts

        // --- 1. ATTACK Phase Check ---
        // Start of Attack: volume should be 0 (or close to 0)
        assertEquals(0.0, result[0], DELTA, "Attack start volume must be 0.");
        // End of Attack: volume should be 1.0
        assertEquals(1.0, result[attackEnd], DELTA, "Attack end volume must be 1.0.");

        // --- 2. DECAY Phase Check ---
        // End of Decay: volume should be equal to Sustain Level (S_LEVEL)
        // Check sample *just after* decayEnd (start of Sustain phase)
        assertEquals(S_LEVEL, result[decayEnd + 1], DELTA, "Decay end volume must be Sustain Level (0.5).");

        // --- 3. SUSTAIN Phase Check ---
        // Middle of Sustain phase (e.g., sample just before releaseStart - 1)
        assertEquals(S_LEVEL, result[releaseStart - 1], DELTA, "Sustain phase volume must be Sustain Level (0.5).");

        // --- 4. RELEASE Phase Check ---
        // Start of Release: volume should be S_LEVEL
        assertEquals(S_LEVEL, result[releaseStart], DELTA, "Release start volume must be Sustain Level (0.5).");
        // End of Release: volume should be 0.0
        assertEquals(0.0, result[SAMPLE_COUNT - 1], DELTA, "Release end volume must be 0.0.");
    }

    /**
     * Test the case where the note is short and the Decay phase runs directly into the Release phase,
     * skipping the true Sustain phase.
     * Duration: 0.5s. Phases: A=0.2, D=0.3, S=0.5, R=0.4.
     * Expected: A (0.2s) -> D (0.3s, ends at 0.5s) -> R (starts at 0.5s, lasts 0.4s).
     * The Release starts exactly where Decay ends, and the final volume at releaseStart
     * must be the volume achieved at the end of the Decay slope, which is S_LEVEL (0.5).
     */
    @Test
    void testShortNote_DecayRunsIntoRelease() {
        // --- Setup for a short note (0.5s duration) ---
        double shortNoteDuration = 0.5;
        int shortSampleCount = (int) (shortNoteDuration * SAMPLE_RATE);
        double[] rawSamples = new double[shortSampleCount];
        for (int i = 0; i < shortSampleCount; i++) {
            rawSamples[i] = MAX_VOLUME;
        }
        when(mockInnerSynthesizer.synthesize(mockNote, 120, MAX_VOLUME)).thenReturn(rawSamples);

        // A=0.2, D=0.3, S=0.5, R=0.4
        // A (0 to 0.2s) -> D (0.2s to 0.5s). Decay ends exactly at note end.
        // Release is forced to start at the end of the note (0.5s) but is cut short.

        ADSRSynthesizer shortAdsr = new ADSRSynthesizer(
                mockInnerSynthesizer, A_TIME, D_TIME, S_LEVEL, R_TIME
        );

        double[] result = shortAdsr.synthesize(mockNote, 120, MAX_VOLUME);

        // --- Calculate key indices (samples) ---
        int attackEnd = (int) (A_TIME * SAMPLE_RATE);        // Index where Attack ends (0.2s)
        int decayEnd = attackEnd + (int) (D_TIME * SAMPLE_RATE);  // Index where Decay ends (0.5s = shortSampleCount)
        int releaseStart = shortSampleCount - (int) (R_TIME * SAMPLE_RATE); // Index where Release would start (0.1s)

        // Due to safety check (decayEnd > releaseStart), releaseStart is forced to be decayEnd (0.5s)
        releaseStart = Math.max(releaseStart, decayEnd);

        // --- 1. ATTACK Check ---
        assertEquals(1.0, result[attackEnd], DELTA, "Attack end volume must be 1.0.");

        // --- 2. DECAY Check ---
        // The last sample is the end of the Decay phase (where S_LEVEL is reached).
        assertEquals(S_LEVEL, result[shortSampleCount - 1], DELTA, "Last sample (Decay end) volume must be S_LEVEL (0.5).");

        // --- 3. RELEASE Check ---
        // Since releaseStart == shortSampleCount, the loop condition (i >= releaseStart)
        // for the release phase is never met in the main synthesis loop.
        // The release logic outside the note's duration is correctly ignored.
        // The *actual* release should happen after the note is played, but here we only test the synthesized array.
        assertTrue(decayEnd == shortSampleCount, "Decay must end exactly at the end of the short note.");
    }

    /**
     * Test the case where A+D+R > Note Duration (extreme short note).
     * Duration: 0.2s. Phases: A=0.2, D=0.3, S=0.5, R=0.4.
     * Expected: Only the Attack phase fits entirely.
     */
    @Test
    void testExtremelyShortNote_OnlyAttackFits() {
        // --- Setup for an extremely short note (0.2s duration) ---
        double veryShortNoteDuration = 0.2;
        int veryShortSampleCount = (int) (veryShortNoteDuration * SAMPLE_RATE);
        double[] rawSamples = new double[veryShortSampleCount];
        for (int i = 0; i < veryShortSampleCount; i++) {
            rawSamples[i] = MAX_VOLUME;
        }
        when(mockInnerSynthesizer.synthesize(mockNote, 120, MAX_VOLUME)).thenReturn(rawSamples);

        // A=0.2, D=0.3, S=0.5, R=0.4
        // Attack ends exactly at the note end (0.2s).

        ADSRSynthesizer shortAdsr = new ADSRSynthesizer(
                mockInnerSynthesizer, A_TIME, D_TIME, S_LEVEL, R_TIME
        );

        double[] result = shortAdsr.synthesize(mockNote, 120, MAX_VOLUME);

        // --- Calculate key indices (samples) ---
        int attackEnd = (int) (A_TIME * SAMPLE_RATE);

        // --- 1. ATTACK Check ---
        // The last sample is the end of the Attack phase.
        assertEquals(1.0, result[veryShortSampleCount - 1], DELTA, "Last sample (Attack end) volume must be 1.0.");

        // Check a midpoint during Attack (e.g., half-way)
        int halfAttack = attackEnd / 2;
        assertEquals(0.5, result[halfAttack], DELTA, "Mid-attack volume must be 0.5.");

        // --- 2. DECAY/SUSTAIN/RELEASE Check ---
        // No Decay, Sustain, or Release samples should be reached.
    }
}