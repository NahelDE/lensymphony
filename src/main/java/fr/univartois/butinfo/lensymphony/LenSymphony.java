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
import java.util.List;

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
 *
 * @version 0.1.0
 */
public final class LenSymphony {

    /**
     * The note factory used to create notes.
     *
     */
    private static AbstractNoteFactory noteFactory = NotesCreator.getInstance();

    /**
     * Disables instantiation.
     */
    private LenSymphony() {
        throw new AssertionError("No LenSymphony instances for you!");
    }

    /**
     * The main method of the application.
     *
     * @param args The command line arguments, which must contain exactly the path to the
     *        MusicXML file to play.
     *
     * @throws Exception If any error occurs.
     */
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            // The command line is invalid.
            throw new IllegalArgumentException("MusicXML file is required as single argument");
        }

        // Creating the SAX parser.
        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser saxParser = factory.newSAXParser();

        // Parsing the MusicXML file.
        MusicXMLSaxParser handler = new MusicXMLSaxParser(noteFactory);
        saxParser.parse(new File(args[0]), handler);

        // Creating a musical score from the parsed data.

        // Init Staff List
        List<Staff> staves = new ArrayList<>();

        //Init instruments (Take My Breath)
        Instrument[] instruments = {
                Instrument.OCARINA,
                Instrument.CLARINET,
                Instrument.SAXOPHONE,
                Instrument.SAXOPHONE,
                Instrument.KICK_DRUM,
                Instrument.TRUMPET,
                Instrument.GUITAR
        };

        //Init Instruments (mystere 5)
        Instrument[] mystere5 = {
                Instrument.OCARINA,
                Instrument.CLARINET,
                Instrument.SAXOPHONE,
                Instrument.SAXOPHONE,
                Instrument.TRUMPET,
                Instrument.SNARE_DRUM,
                Instrument.GUITAR
        };

        //Init instruments (mystere 6)
        Instrument[] mystere6 = {
                Instrument.BIT_SOUND,
                Instrument.TRUMPET,
                Instrument.CLARINET,
                Instrument.SAXOPHONE,
                Instrument.SAXOPHONE,
                Instrument.GUITAR
        };

        int i = 0;
        for (List<Note> partNotes : handler.getParts().values()) {

            Staff staff = new Staff(instruments[i % instruments.length]);
            //Staff staff = new Staff(mystere5[i % mystere5.length]);
            //Staff staff = new Staff(mystere6[i % mystere6.length]);

            //To test each instrument independently, modify the (instrument)
            //Staff staff = new Staff(Instrument.(instrument))

            for (Note note : partNotes) {
                staff.addNote(note);
            }

            staves.add(staff);
            i++;
        }
        // Creating Score object
        Score score = new Score(handler.getTempo(), staves);

        // Create composite for the voices
        CompositeMusicSynthesizer composite = new CompositeMusicSynthesizer();

        for (Staff staff : staves) {
            SimpleMusicSynthesizer synth = new SimpleMusicSynthesizer(
                    score.getTempo(),
                    staff,
                    staff.getInstrument().getSynthesizer()
            );
            composite.addVoice(synth);
        }

        // Synthesizing and playing the music
        composite.synthesize();
        composite.play();

    }
}
