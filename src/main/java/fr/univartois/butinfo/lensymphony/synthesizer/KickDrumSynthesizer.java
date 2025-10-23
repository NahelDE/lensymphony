package fr.univartois.butinfo.lensymphony.synthesizer;


import fr.univartois.butinfo.lensymphony.notes.Note;

public class KickDrumSynthesizer implements NoteSynthesizer {

    // singleton implementation
    private static final KickDrumSynthesizer INSTANCE = new KickDrumSynthesizer();
    private KickDrumSynthesizer() {}
    public static KickDrumSynthesizer getInstance() {
        return INSTANCE;
    }

    //constant
    private static final double F_START = 60.0;
    private static final double F_END = 40.0;
    private static final double DECAY = 5.0;

    @Override
    public double[] synthesize(Note note, int tempo, double volume) {
        int durationMs = note.getDuration(tempo);
        double durationSec = durationMs / 1000.0;

        int sampleRate = NoteSynthesizer.SAMPLE_RATE;
        int totalSamples = (int) (durationSec * sampleRate);
        double[] samples = new double[totalSamples];

        for (int i = 0; i < totalSamples; i++) {
            double t = i / (double) sampleRate;
            double f_t = F_START + (t * (F_END - F_START)) / durationMs;
            double env = Math.exp(-DECAY * t);
            samples[i] = volume * env * Math.sin(2 * Math.PI * f_t * t);
        }

        return samples;
    }
}
