package fr.univartois.butinfo.lensymphony;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import fr.univartois.butinfo.lensymphony.music.*;
import fr.univartois.butinfo.lensymphony.musicxml.MusicXMLSaxParser;
import fr.univartois.butinfo.lensymphony.notes.*;
import fr.univartois.butinfo.lensymphony.synthesizer.*;

/**
 * The {@code LenSymphony} class is the main entry point of the LenSymphony application.
 */
public final class LenSymphony {

    private static AbstractNoteFactory noteFactory = NotesCreator.getInstance();

    private LenSymphony() {
        throw new AssertionError("No LenSymphony instances allowed!");
    }

    /**
     * Main entry point. Delegates execution to the command-line handler.
     */
    public static void main(String[] args) throws Exception {
        LenSymphonyCommand.main(args);
    }

    /**
     * Runs the synthesizer using CLI parameters.
     */
    public static void runFromCommand(String inputFile, String outputFile, boolean play, String[] voices) throws Exception {
        if (inputFile == null) {
            throw new IllegalArgumentException("MusicXML input file required.");
        }

        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser saxParser = factory.newSAXParser();
        MusicXMLSaxParser handler = new MusicXMLSaxParser(noteFactory);
        saxParser.parse(new File(inputFile), handler);

        List<Staff> staves = new ArrayList<>();
        Map<Integer, Instrument> voiceMap = parseVoices(voices);

        int i = 0;
        for (List<Note> partNotes : handler.getParts().values()) {
            Instrument instrument = voiceMap.getOrDefault(i, Instrument.PIANO);
            Staff staff = new Staff(instrument);
            for (Note note : partNotes) {
                staff.addNote(note);
            }
            staves.add(staff);
            i++;
        }

        Score score = new Score(handler.getTempo(), staves);
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer();

        for (Staff staff : staves) {
            SimpleMusicSynthesizer synth = new SimpleMusicSynthesizer(
                    score.getTempo(),
                    staff,
                    staff.getInstrument().getSynthesizer()
            );
            composite.addVoice(synth);
        }

        composite.synthesize();

        if (outputFile != null) {
            composite.save(outputFile);
        }

        if (play) {
            composite.play();
        }
    }

    private static Map<Integer, Instrument> parseVoices(String[] voices) {
        Map<Integer, Instrument> map = new HashMap<>();
        if (voices != null) {
            for (String v : voices) {
                String[] parts = v.split(":");
                if (parts.length == 2) {
                    try {
                        int id = Integer.parseInt(parts[0]);
                        Instrument inst = Instrument.valueOf(parts[1].toUpperCase());
                        map.put(id, inst);
                    } catch (Exception e) {
                        System.err.println("Invalid voice option: " + v);
                    }
                }
            }
        }
        return map;
    }
}
