# LenSymphony - A simple music synthesizer library developed in Lens

This project provides a *Java* library for representing and synthesizing
musical pieces.
It allows users to define musical notes, silences, and staffs, and to
synthesize the sound of a complete musical piece using virtual instruments.

## Overview

This library is composed of the following classes:

```plantuml
@startuml

hide empty members
skinparam classAttributeIconSize 0

' -------------------- '
' Note representations '
' -------------------- '
package Notes {

    enum NoteValue {
        + WHOLE
        + HALF
        + QUARTER
        + EIGHTH
        + SIXTEENTH
        + THIRTY_SECOND
        + SIXTY_FOURTH
        + ONE_HUNDRED_TWENTY_EIGHTH
        + TWO_HUNDRED_FIFTY_SIXTH
        --
        - fractionOfWhole: double
        - type: String
        --
        ~ NoteValue(fractionOfWhole: double, type: String)
        + duration(tempo: int): int
        + {static} fromString(type: String): NoteValue
    }

    enum PitchClass {
        + C
        + C_SHARP_D_FLAT
        + D
        + D_SHARP_E_FLAT
        + E
        + F
        + F_SHARP_G_FLAT
        + G
        + G_SHARP_A_FLAT
        + A
        + A_SHARP_B_FLAT
        + B
        --
        + {static} fromName(name: String): PitchClass
    }

    class NotePitch {
        - {static} NB_OCTAVES: int
        - {static} NOTE_PITCHES: Map<PitchClass, NotePitch[]>
        - pitchClass: PitchClass
        - octave: int
        - frequency: double
        --
        - NotePitch(pitchClass: PitchClass, octave: int, frequency: double)
        + {static} of(pitchClass: PitchClass, octave: int): NotePitch
        + {static} of(pitchClass: PitchClass, octave: int, alteration: int): NotePitch
        + alter(alteration: int): NotePitch
        + flat(): NotePitch
        + sharp(): NotePitch
        + frequency(): double
    }

    interface Note {
        + {abstract} getFrequency(): double
        + {abstract} getDuration(tempo: int): int
    }

    interface AbstractNoteFactory {
        + {abstract} createRest(value: NoteValue): Note
        + {abstract} createNote(pitch: NotePitch, value: NoteValue): Note
        + {abstract} createDottedNote(note: Note): Note
        + {abstract} createFermataOn(note: Note): Note
        + {abstract} createTiedNotes(notes: Note[]): Note
        + {abstract} createTiedNotes(notes: List<Note>): Note
    }

    NotePitch o-- PitchClass

    class MusicalNote implements Note {
        - pitch: NotePitch
        - value: NoteValue
        --
        + MusicalNote(pitch: NotePitch, value: NoteValue)
        + getPitch(): NotePitch
        + getValue(): NoteValue
        + getFrequency(): double
        + getDuration(tempo: int): int
    }

    MusicalNote --> NotePitch : << uses >>
    MusicalNote --> NoteValue : << uses >>

    class Rest implements Note {
        - noteValue: NoteValue
        --
        + Rest(noteValue: NoteValue)
        + getFrequency(): double
        + getDuration(tempo: int): int
    }

    Rest --> NoteValue : << uses >>

    class NotesCreator implements AbstractNoteFactory {
        - {static} INSTANCE: NotesCreator
        --
        - NotesCreator()
        + {static} getInstance(): NotesCreator
        + createRest(value: NoteValue): Note
        + createNote(pitch: NotePitch, value: NoteValue): Note
        + createDottedNote(note: Note): Note
        + createFermataOn(note: Note): Note
        + createTiedNotes(notes: List<Note>): Note
    }

    NotesCreator --> MusicalNote : << creates >>
    NotesCreator --> Rest : << creates >>
    NotesCreator --> DottedNote : << creates >>
    NotesCreator --> TiedNote : << creates >>
    AbstractNoteFactory -[hidden]up-> Note : << creates >>


    class DottedNote implements Note {
        - inner: Note
        --
        + DottedNote(inner: Note)
        + getFrequency(): double
        + getDuration(tempo: int): int
    }

    DottedNote o--> Note : << decorates >>

    class FermataNote implements Note {
        - inner: Note
        --
        + FermataNote(inner: Note)
        + getFrequency(): double
        + getDuration(tempo: int): int
    }

    FermataNote o--> Note : << decorates >>
    NotesCreator --> FermataNote : << creates >>

    class TiedNote implements Note {
        - tiedNotes: List<Note>
        --
        + TiedNote(notes: List<Note>)
        + add(note: Note): void
        + remove(note: Note): void
        + getTiedNotes(): List<Note>
        + getFrequency(): double
        + getDuration(tempo: int): int
    }

    TiedNote o--> "*" Note : << contains >>
}

' ------- '
' Parsing '
' ------- '
package MusicXML {
    class MusicXMLSaxParser {
        - {static} startElementHandlers: Map<String, Consumer<Attributes>>
        - {static} endElementHandlers: Map<String, Runnable>
        - noteFactory: AbstractNoteFactory
        - tempo: int
        - parts: Map<String,List<Notes.Note>>
        --
        + MusicXMLSaxParser(noteFactory: AbstractNoteFactory)
        + getTempo(): int
        + getParts(): Map<String,List<Notes.Note>>
        + getNotes(partId: String): List<Notes.Note>
    }

    MusicXMLSaxParser --> Notes.AbstractNoteFactory : << uses >>
}

' --------------- '
' Sound synthesis '
' --------------- '
package Synthesizer {
    interface NoteSynthesizer {
        + {static} SAMPLE_RATE: int
        + {abstract} synthesize(note: Note, tempo: int, volume: double): double[]
    }

    interface MusicSynthesizer {
        + {abstract} synthesize(): void
        + {abstract} getSamples(): double[]
        + {abstract} getAudioData(): byte[]
        + {abstract} play(): void
        + {abstract} save(filename: String): void
    }

    class SimpleMusicSynthesizer implements MusicSynthesizer {
        - {static} DEFAULT_VOLUME: double
        - notes: Iterable<Notes.Note>
        - synthesizer: NoteSynthesizer
        - tempo: int
        - samples: double[]
        --
        + SimpleMusicSynthesizer(tempo: int, notes: Iterable<Notes.Note>, synthetizer: NoteSynthesizer)
        + synthesize(): void
        + getSamples(): double[]
    }

    class SnareDrumSynthesizer implements NoteSynthesizer {
        - {static} instance: SnareDrumSynthesizer
        - {static} ATTACK: double
        - {static} DECAY: double
        - random: Random
        --
        - SnareDrumSynthesizer()
        + {static} getInstance(): SnareDrumSynthesizer
        + synthesize(note: Notes.Note, tempo: int, volume: double)
    }
    
    SnareDrumSynthesizer --> Notes.Note : << uses >>

    class PureNoteSynthesizer implements NoteSynthesizer {
        - {static} INSTANCE: PureNoteSynthesizer
        --
        - PureNoteSynthesizer()
        + {static} getInstance(): PureNoteSynthesizer
        + synthesize(note: Notes.Note, tempo: int, volume: double): double[]
    }

    PureNoteSynthesizer --> Notes.Note : << uses >>

    SimpleMusicSynthesizer o-- "*" Notes.Note
    SimpleMusicSynthesizer o-- "1" NoteSynthesizer

    enum Instrument {
        + PIANO
        + VIOLIN
        + GUITAR
        + FLUTE
        + SYNTH1
        + TRIANGLE
        + SYNTH_BASS
        + SNARE_DRUM
        + OCARINA
        + BIT_SOUND
        + CLARINET
        + SAXOPHONE
        + TRUMPET
        + KICK_DRUM
        + CYMBAL
        + TIMPANI
        --
        final name: String
        final synthesizer: PureNoteSynthesizer
        --
        + getName(): String
    }

    abstract class AbstractSynthesizerDecorator implements NoteSynthesizer {
        - inner: NoteSynthesizer
        --
        # AbstractSynthesizerDecorator(inner: NoteSynthesizer)
        + getInner(): NoteSynthesizer
        + {abstract} synthesize(note: Note, tempo: int, volume: double): double[]
    }
    
    AbstractSynthesizerDecorator o--> NoteSynthesizer : inner
    
    class ADSRSynthesizer extends AbstractSynthesizerDecorator {
        - attackDuration: double
        - decayDuration: double
        - sustainLevel: double
        - releaseDuration: double
        --
        + ADSRSynthesizer(inner: NoteSynthesizer, a: double, d: double, s: double, r: double)
        + synthesize(note: Note, tempo: int, volume: double) : double[]
    }

    class HarmonicSynthesizer extends AbstractSynthesizerDecorator {
        - harmonicsCount : int
        --
        + HarmonicSynthesizer(inner: NoteSynthesizer, harmonicsCount: int)
        + synthesize(note: Note, tempo: int, volume: double) : double[]
    }
    class VibratoDecorator extends AbstractSynthesizerDecorator {
            - depth : double
            - speed : double
            --
            + VibratoDecorator(inner: NoteSynthesizer, depth: double, speed: double)
            + synthesize(note: Note, tempo: int, volume: double): double[]
        }

    VibratoDecorator --|> AbstractSynthesizerDecorator
    Instrument o-- PureNoteSynthesizer
    
    class NoiseSynthesizer extends AbstractSynthesizerDecorator {
        - noiseLevel : double
        --
        + NoiseSynthesizer(inner: NoteSynthesizer, noiseLevel: double)
        + synthesize(note: Note, tempo: int, volume: double) : double[]
    }
    
    class ComplexHarmonicSynthesizer extends AbstractSynthesizerDecorator {
        - harmonicsCount : int
        - h : IntUnaryOperator
        - a : BiFunction<Integer, Double, Double>

        + ComplexHarmonicSynthesizer(inner: NoteSynthesizer, harmonicsCount: int, h: IntUnaryOperator, a: BiFunction<Integer, Double, Double>)
        + synthesize(note: Note, tempo: int, volume: double) : double[]
    }
    
    ComplexHarmonicSynthesizer ..> IntUnaryOperator : << uses >>
    ComplexHarmonicSynthesizer ..> "BiFunction<Integer, Double, Double>" : << uses >>
    ComplexHarmonicSynthesizer ..> Note : << uses >>
    
    class KickDrumSynthesizer implements NoteSynthesizer{
        - {static} INSTANCE : KickDrumSynthesizer
        - {static} F_START : double = 60.0
        - {static} F_END : double = 40.0
        - {static} DECAY : double = 5.0
        --
        - KickDrumSynthesizer()
        + {static} getInstance() : KickDrumSynthesizer
        + synthesize(note: Note, tempo: int, volume: double) : double[]
    }

    KickDrumSynthesizer --> Notes.Note : << uses >>
    class TriangleSynthesizer implements NoteSynthesizer {
    - {static} HARMONICS_COUNT : int = 6
    - {static} INSTANCE : TriangleSynthesizer
    --
    - TriangleSynthesizer()
    + {static} getInstance() : TriangleSynthesizer
    + synthesize(note: Notes.Note, tempo: int, volume: double) : double[]
}

}
package Synthesizer {

    class LenSymphonyCommand implements Runnable {
        - inputFile : String
        - outputFile : String
        - play : boolean
        - voices : String[]

        + run() : void
        + main(args : String[]) : void
    }
}

' ---------------- '
' Score Structure '
' ---------------- '
package Music {
    class Staff {
        - notes: List<Notes.Note>
        - instrument: Synthesizer.Instrument
        --
        + Staff(instrument: Synthesizer.Instrument)
        + addNote(note: Notes.Note): void
        + getInstrument(): Synthesizer.Instrument
        + size(): int
    }
    Staff o-- "*" Notes.Note
    Staff o-- Synthesizer.Instrument

    class Score {
        - tempo: int
        - staves: List<Staff>
        --
        + Score(tempo: int, staves: List<Staff>)
        + getTempo(): int
        + getStaves(): List<Staff>
        + getAllNotes(): List<Notes.Note>
    }

    Score o-- "*" Staff
}


' ------------ '
' Main classes '
' ------------ '
package Main {
    package Main {

    class LenSymphony {
        - {static} noteFactory : Notes.AbstractNoteFactory
        --
        + {static} main(args : String[]) : void
        + {static} runFromCommand(inputFile : String, outputFile : String, play : boolean, voices : String[]) : void
        - {static} parseVoices(voices : String[]) : Map<Integer, Synthesizer.Instrument>
    }

    LenSymphony --> Notes.AbstractNoteFactory : << uses >>
    LenSymphony --> MusicXML.MusicXMLSaxParser : << uses >>
    LenSymphony --> Music.Score : << creates >>
    LenSymphony --> Music.Staff : << creates >>
    LenSymphony --> Notes.Note : << uses >>
    LenSymphony --> Synthesizer.Instrument : << uses >>
    LenSymphony --> Synthesizer.SimpleMusicSynthesizer : << creates >>
    LenSymphony --> Synthesizer.CompositeMusicSynthesizer : << creates >>
    LenSymphony --> Synthesizer.LenSymphonyCommand : << uses >>
}

@enduml
```

## Feature list

| Features                                               | Design Pattern(s) (?) | Author(s)     |
|--------------------------------------------------------|-----------------------|---------------|
| Representation of a note's pitch (name + octave)       |                       | Romain Wallon |
| Representation of a note/silence value                 |                       | Romain Wallon |
| Representation of a musical note                       |                       | Nahel         |
| Representation of a silence                            |                       | Léo           |
| Representation of a point on a note                    |                       | Léo           |
| Representation of a tie between notes                  |                       | Nahel         |
| Representation of a staff                              |                       | Abderahmane   |
| Traversal of notes/silences in a staff                 |                       | Abderahmane   |
| Representation of a musical piece                      |                       | All           |
| Creation of musical elements (notes, silences)         |                       | Maxence       |
| Generation of the "pure" sound for a note              |                       | Abderahmane   |
| Addition of harmonics to the sound of a note           |                       | Léo           |
| Application of an ADSR envelope to the sound of a note |                       | Maxence       |
| Application of a vibrato to the sound of a note        |                       | Abderahmane   |
| Addition of random noise to the sound of a note        |                       | Nahel         |
| Synthesis of the bass drum sound                       |                       | Nahel         |
| Synthesis of the snare drum sound                      |                       | Maxence       |
| Synthesis of the cymbal sound                          |                       | Abderahmane   |
| Synthesis of the triangle sound                        |                       | Léo           |
| Synthesis of the timpani sound                         |                       | Abderahmane   |
| Synthesis of the xylophone sound                       |                       | Nahel         |
| Definition of virtual instruments                      |                       | Maxence       |
| Synthesis of the ensemble piece sound                  |                       | All           |
| Command line management                                |                       | Léo           |

## Team

This project has been developed by:

- Leconte Léo
- Delille Nahel
- Lawniczak Maxence
- Bouzara Abderahmane
