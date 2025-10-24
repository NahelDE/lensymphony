package fr.univartois.butinfo.lensymphony.synthesizer;

import fr.univartois.butinfo.lensymphony.LenSymphony;
import picocli.CommandLine;

/**
 * The {@code LenSymphonyCommand} class defines the CLI interface for LenSymphony.
 * @author Léo Leconte
 * @version 0.1.0
 */
@CommandLine.Command(
        name = "lensymphony",
        description = "Synthesizes and plays MusicXML scores."
)
public class LenSymphonyCommand implements Runnable {

    @CommandLine.Option(
            names = {"-i", "--input"},
            description = "Input MusicXML file.",
            required = true
    )
    private String inputFile;

    @CommandLine.Option(
            names = {"-o", "--output"},
            description = "Output WAV file (optional)."
    )
    private String outputFile;

    @CommandLine.Option(
            names = {"-p", "--play"},
            description = "Play the song in real-time."
    )
    private boolean play;

    @CommandLine.Option(
            names = {"-v", "--voice"},
            description = "Assign a voice to an instrument (e.g. 0:PIANO,1:XYLOPHONE).",
            split = ","
    )
    private String[] voices;

    @Override
    public void run() {
        try {
            LenSymphony.runFromCommand(inputFile, outputFile, play, voices);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new LenSymphonyCommand()).execute(args);
        System.exit(exitCode);
    }
}
