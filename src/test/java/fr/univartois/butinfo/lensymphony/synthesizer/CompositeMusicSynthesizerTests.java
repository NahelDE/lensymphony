/**
 * @author Abderahmane Bouzara
 * @version Test
 */

package fr.univartois.butinfo.lensymphony.synthesizer;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CompositeMusicSynthesizerTests {

    private CompositeMusicSynthesizer composite;
    private FakeMusicSynthesizer voice1;
    private FakeMusicSynthesizer voice2;

    @BeforeEach
    void setUp() {
        composite = new CompositeMusicSynthesizer();
        voice1 = new FakeMusicSynthesizer(new double[] {0.1, 0.2, 0.3});
        voice2 = new FakeMusicSynthesizer(new double[] {0.2, 0.4, 0.6});
        composite.addVoice(voice1);
        composite.addVoice(voice2);
    }

    @Test
    void testSynthesizeCombinesVoices() {
        composite.synthesize();
        double[] samples = composite.getSamples();

        assertEquals(3, samples.length);
        assertEquals(0.15, samples[0], 0.0001);
        assertEquals(0.3, samples[1], 0.0001);
        assertEquals(0.45, samples[2], 0.0001);
    }

    @Test
    void testGetSamplesWithoutSynthesize() {
        double[] samples = composite.getSamples();
        assertNotNull(samples);
        assertEquals(0, samples.length);
    }

    /**
     * Simple fake synthesizer for testing purposes.
     */
    private static class FakeMusicSynthesizer implements MusicSynthesizer {
        private final double[] samples;

        FakeMusicSynthesizer(double[] samples) {
            this.samples = samples;
        }

        @Override
        public void synthesize() {
            // Nothing to do, samples already set
        }

        @Override
        public double[] getSamples() {
            return samples;
        }
    }
}
