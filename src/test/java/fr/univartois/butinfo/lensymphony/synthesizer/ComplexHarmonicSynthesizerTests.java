package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.notes.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.function.BiFunction;
import java.util.function.IntUnaryOperator;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link ComplexHarmonicSynthesizer} class using manual stubs
 * instead of a dedicated mocking framework.
 */
class ComplexHarmonicSynthesizerTests {

    // --- Stub Classes (Test Doubles) ---

    // Note stub to return a fixed frequency and implement the required abstract method.
    private static class NoteStub implements Note {
        private final double frequency;
        private final int testDurationInSamples = 44100; // 1 second at 44.1kHz

        public NoteStub(double frequency) {
            this.frequency = frequency;
        }

        @Override
        public double getFrequency() {
            return this.frequency;
        }

        // Implements the abstract method found in the base class Note.
        @Override
        public int getDuration(int tempo) {
            // Returns a fixed duration, ignoring the tempo for simple stubbing.
            return testDurationInSamples;
        }
    }

    // NoteSynthesizer stub to return a fixed fundamental frequency waveform.
    private static class NoteSynthesizerStub implements NoteSynthesizer {
        private final double frequency;
        private final int durationSamples;

        public NoteSynthesizerStub(double frequency, int durationSamples) {
            this.frequency = frequency;
            this.durationSamples = durationSamples;
        }

        @Override
        public double[] synthesize(Note note, int tempo, double volume) {
            double[] baseWaveform = new double[durationSamples];
            for (int j = 0; j < durationSamples; j++) {
                double time = j / (double) SAMPLE_RATE;
                // Fundamental wave: V * sin(2*pi*f*t)
                baseWaveform[j] = volume * Math.sin(2 * Math.PI * 1 * frequency * time);
            }
            return baseWaveform;
        }
    }

    // --- Test Setup ---

    private static final int SAMPLE_RATE = 44100;
    private static final int DURATION_SAMPLES = SAMPLE_RATE / 10;
    private static final double FREQUENCY = 440.0;
    private static final double VOLUME = 100.0;
    private static final int HARMONICS_COUNT = 3; // F0 + H2 + H3

    private NoteSynthesizer innerSynthesizer;
    private Note noteStub;
    private IntUnaryOperator regularHarmonics;
    private BiFunction<Integer, Double, Double> constantAmplitude;

    @BeforeEach
    void setUp() {
        noteStub = new NoteStub(FREQUENCY);
        innerSynthesizer = new NoteSynthesizerStub(FREQUENCY, DURATION_SAMPLES);

        // h(i) = i (Regular Harmonic series)
        regularHarmonics = i -> i;
        // a(i, t) = 1.0 (Constant amplitude)
        constantAmplitude = (i, time) -> 1.0;
    }

    // --- Tests ---

    /**
     * Tests that the synthesized array has the correct length.
     */
    @Test
    void testSynthesize_CheckLength() {
        ComplexHarmonicSynthesizer synthesizer = new ComplexHarmonicSynthesizer(
                innerSynthesizer, HARMONICS_COUNT, regularHarmonics, constantAmplitude);

        double[] result = synthesizer.synthesize(noteStub, 0, VOLUME);

        assertEquals(DURATION_SAMPLES, result.length);
    }

    /**
     * Tests that the complex harmonic formula correctly adds components H2 and H3 to the base signal.
     */
    @Test
    void testSynthesize_CheckHarmonicAddition() {
        ComplexHarmonicSynthesizer synthesizer = new ComplexHarmonicSynthesizer(
                innerSynthesizer, HARMONICS_COUNT, regularHarmonics, constantAmplitude);

        int j = 10;
        double time = j / (double) SAMPLE_RATE;

        // 1. Base Value (F0, i=1)
        double baseValue = VOLUME * Math.sin(2 * Math.PI * 1 * FREQUENCY * time);

        // 2. Amplitude Factor for added harmonics: (V / n) * a(i, t)
        double amplitudeFactor = (VOLUME / HARMONICS_COUNT) * constantAmplitude.apply(0, 0.0);

        // 3. Harmonic 2 (i=2): h(2)=2
        double h2Factor = regularHarmonics.applyAsInt(2);
        double harmonic2 = amplitudeFactor * Math.sin(2 * Math.PI * h2Factor * FREQUENCY * time);

        // 4. Harmonic 3 (i=3): h(3)=3
        double h3Factor = regularHarmonics.applyAsInt(3);
        double harmonic3 = amplitudeFactor * Math.sin(2 * Math.PI * h3Factor * FREQUENCY * time);

        double expectedValue = baseValue + harmonic2 + harmonic3;

        double[] result = synthesizer.synthesize(noteStub, 0, VOLUME);

        assertEquals(expectedValue, result[j], 1e-9);
    }

    /**
     * Tests the synthesis with custom, time-dependent amplitude function {@code a(i, t)}.
     */
    @Test
    void testSynthesize_TimeDependentAmplitude() {
        // Amplitude decreases linearly with time: a(i, t) = 1.0 - 10*t
        BiFunction<Integer, Double, Double> decreasingAmplitude = (i, time) -> Math.max(0.0, 1.0 - time * 10);

        ComplexHarmonicSynthesizer synthesizer = new ComplexHarmonicSynthesizer(
                innerSynthesizer, HARMONICS_COUNT, regularHarmonics, decreasingAmplitude);

        int j = DURATION_SAMPLES / 2;
        double time = j / (double) SAMPLE_RATE;

        double amplitudeAtMidpoint = decreasingAmplitude.apply(2, time);
        double normalizationFactor = VOLUME / HARMONICS_COUNT;

        double baseValue = VOLUME * Math.sin(2 * Math.PI * 1 * FREQUENCY * time);

        // H2 (i=2)
        double h2Factor = regularHarmonics.applyAsInt(2);
        double harmonic2 = normalizationFactor * amplitudeAtMidpoint * Math.sin(2 * Math.PI * h2Factor * FREQUENCY * time);

        // H3 (i=3)
        double h3Factor = regularHarmonics.applyAsInt(3);
        double harmonic3 = normalizationFactor * amplitudeAtMidpoint * Math.sin(2 * Math.PI * h3Factor * FREQUENCY * time);

        double expectedValue = baseValue + harmonic2 + harmonic3;

        double[] result = synthesizer.synthesize(noteStub, 0, VOLUME);

        assertEquals(expectedValue, result[j], 1e-9);
    }

    /**
     * Tests that no harmonics are added when harmonicsCount is set to 1.
     */
    @Test
    void testSynthesize_NoHarmonicsAdded() {
        final int MINIMAL_HARMONICS_COUNT = 1;

        ComplexHarmonicSynthesizer synthesizer = new ComplexHarmonicSynthesizer(
                innerSynthesizer, MINIMAL_HARMONICS_COUNT, regularHarmonics, constantAmplitude);

        int j = 5;
        double time = j / (double) SAMPLE_RATE;
        double expectedValue = VOLUME * Math.sin(2 * Math.PI * 1 * FREQUENCY * time);

        double[] result = synthesizer.synthesize(noteStub, 0, VOLUME);

        assertEquals(expectedValue, result[j], 1e-9);
    }

    /**
     * Tests that the inharmonic factor function h(i) is correctly applied.
     */
    @Test
    void testSynthesize_InharmonicFactor() {
        // Inharmonic factor: h(i) = (i * 1.5) cast to int (e.g., h(2)=3, h(3)=4)
        IntUnaryOperator inharmonicFactor = i -> (int) (i * 1.5);

        ComplexHarmonicSynthesizer synthesizer = new ComplexHarmonicSynthesizer(
                innerSynthesizer, HARMONICS_COUNT, inharmonicFactor, constantAmplitude);

        int j = 10;
        double time = j / (double) SAMPLE_RATE;

        double baseValue = VOLUME * Math.sin(2 * Math.PI * 1 * FREQUENCY * time);
        double amplitudeFactor = (VOLUME / HARMONICS_COUNT) * constantAmplitude.apply(0, 0.0);

        // H2 (i=2): Factor h(2)=3
        double h2Factor = inharmonicFactor.applyAsInt(2);
        double harmonic2 = amplitudeFactor * Math.sin(2 * Math.PI * h2Factor * FREQUENCY * time);

        // H3 (i=3): Factor h(3)=4
        double h3Factor = inharmonicFactor.applyAsInt(3);
        double harmonic3 = amplitudeFactor * Math.sin(2 * Math.PI * h3Factor * FREQUENCY * time);

        double expectedValue = baseValue + harmonic2 + harmonic3;

        double[] result = synthesizer.synthesize(noteStub, 0, VOLUME);

        assertEquals(expectedValue, result[j], 1e-9);
    }
}