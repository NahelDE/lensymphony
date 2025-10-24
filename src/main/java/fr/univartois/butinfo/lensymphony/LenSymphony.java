/**
 * LenSymphony - A simple music synthesizer library developed in Lens, France.
 * Copyright (c) 2025 Romain Wallon - Université d'Artois.
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to
 * deal in the Software without restriction, including without limitation the
 * rights to use, copy, modify, merge, publish, distribute, sublicense, and/or
 * sell copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 * IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
 * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR
 * OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE
 * USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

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
 * The LenSymphony class provides a simple application to synthesize and play music from a
 * MusicXML file.
 * This file must be provided as a command line argument to the application.
 *
 * @author Romain Wallon
 * @version 0.1.0
 */
public final class LenSymphony {

    /**
     * Factory used to create notes.
     */
    private static AbstractNoteFactory noteFactory = NotesCreator.getInstance();

    /**
     * Prevents instantiation.
     */
    private LenSymphony() {
        throw new AssertionError("No LenSymphony instances allowed!");
    }

    /**
     * Main entry point. Delegates execution to the command-line handler.
     *
     * @param args Command-line arguments.
     * @throws Exception If an error occurs during execution.
     */
    public static void main(String[] args) throws Exception {
        LenSymphonyCommand.main(args);
    }

    /**
     * Runs the synthesizer using CLI parameters.
     *
     * @param inputFile  The MusicXML file to process.
     * @param outputFile The optional output WAV file.
     * @param play       Whether to play the synthesized music in real time.
     * @param voices     The voice-to-instrument mapping options.
     * @throws Exception If an error occurs during synthesis or playback.
     */
    public static void runFromCommand(String inputFile, String outputFile, boolean play, String[] voices) throws Exception {
        if (inputFile == null) {
            throw new IllegalArgumentException("MusicXML input file required.");
        }

        // Parse MusicXML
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

    /**
     * Parses the --voice arguments into a map of (voiceId → Instrument).
     *
     * @param voices The voice argument list.
     * @return A map linking each voice index to an instrument.
     */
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
