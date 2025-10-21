# LenSymphony - A simple music synthesizer library developed in Lens

This project provides a *Java* library for representing and synthesizing
musical pieces.
It allows users to define musical notes, silences, and staffs, and to
synthesize the sound of a complete musical piece using virtual instruments.

## Overview

This library is composed of the following classes:

```plantuml
@startuml LenSymphony

hide empty members

' Déclaration des relations de positionnement entre les blocs logiques :
MusicXML -[hidden]right-> Music
Music -[hidden]right-> Synthesizer
Main -[hidden]down-> MusicXML


' -------------------- '
' Note representations '
' -------------------- '
package Notes {

    enum NoteValue {
        + WHOLE
        + HALF
        + QUARTER
        ' ... (Autres valeurs)
        --
        - fractionOfWhole: double
        - type: String
        --
        + duration(tempo: int): int
        + {static} fromString(type: String): NoteValue
    }

    enum PitchClass {
        + C
        + C_SHARP_D_FLAT
        ' ... (Autres classes)
        --
        + {static} fromName(name: String): PitchClass
    }

    class NotePitch {
        - pitchClass: PitchClass
        - octave: int
        - frequency: double
        --
        + {static} of(pitchClass: PitchClass, octave: int): NotePitch
        + alter(alteration: int): NotePitch
        + frequency(): double
    }

    NotePitch o-- PitchClass : contains

    interface Note {
        + {abstract} getFrequency(): double
        + {abstract} getDuration(tempo: int): int
    }

    interface AbstractNoteFactory {
        + {abstract} createRest(value: NoteValue): Note
        + {abstract} createNote(pitch: NotePitch, value: NoteValue): Note
        + {abstract} createDottedNote(note: Note): Note
        ' ... (Autres créations)
    }

    class MusicalNote implements Note {
        - pitch: NotePitch
        - value: NoteValue
    }

    class Rest implements Note {
        - noteValue: NoteValue
    }

    class NotesCreator implements AbstractNoteFactory {
        - {static} INSTANCE: NotesCreator
        --
        + {static} getInstance(): NotesCreator
        ' ... (Méthodes de création)
    }

    ' === Decorator Pattern ===
    abstract class NoteDecorator implements Note {
        - inner: Note
    }
    NoteDecorator o-- Note : decorates

    class DottedNote extends NoteDecorator
    class FermataNote extends NoteDecorator

    ' === Composite Pattern ===
    class TiedNote implements Note {
        - tiedNotes: List<Note>
        --
        + TiedNote(notes: List<Note>)
        + getDuration(tempo: int): int
    }
    TiedNote o-- "*" Note : contains
}

' ---------------- '
' Score Structure '
' ---------------- '
package Music {
    class Staff {
        - notes: List<Notes.Note>
        - instrument: Synthesizer.Instrument
        --
        + addNote(note: Notes.Note): void
        + getInstrument(): Synthesizer.Instrument
    }

    class Score {
        - tempo: int
        - staves: List<Staff>
        --
        + Score(tempo: int, staves: List<Staff>)
        + getAllNotes(): List<Notes.Note>
    }

    Staff o-- "*" Notes.Note : contains
    Score o-- "*" Staff : contains
}

' --------------- '
' Sound synthesis '
' --------------- '
package Synthesizer {
    interface NoteSynthesizer {
        + {static} SAMPLE_RATE: int
        + {abstract} synthesize(note: Notes.Note, tempo: int, volume: double): double[]
    }

    interface MusicSynthesizer {
        + {abstract} synthesize(): void
        + {abstract} play(): void
    }

    class SimpleMusicSynthesizer implements MusicSynthesizer {
        - notes: Iterable<Notes.Note>
        - synthesizer: NoteSynthesizer
        - tempo: int
        --
        + SimpleMusicSynthesizer(tempo: int, notes: Iterable<Notes.Note>, synthetizer: NoteSynthesizer)
        + synthesize(): void
    }

    ' === Singleton Pattern ===
    class PureNoteSynthesizer implements NoteSynthesizer {
        - {static} INSTANCE: PureNoteSynthesizer
        --
        - PureNoteSynthesizer()
        + {static} getInstance(): PureNoteSynthesizer
    }

    enum Instrument {
        + PIANO
        + VIOLIN
        + GUITAR
        --
        final name: String
        final synthesizer: PureNoteSynthesizer
        --
        + getName(): String
    }
    Instrument *-- PureNoteSynthesizer : has

    SimpleMusicSynthesizer o-- "*" Notes.Note : plays
    SimpleMusicSynthesizer o-- "1" NoteSynthesizer : uses
}

' ------- '
' Parsing '
' ------- '
package MusicXML {
    class MusicXMLSaxParser {
        - noteFactory: Notes.AbstractNoteFactory
        - tempo: int
        - parts: Map<String,List<Notes.Note>>
        --
        + MusicXMLSaxParser(noteFactory: Notes.AbstractNoteFactory)
        + getParts(): Map<String,List<Notes.Note>>
    }

    MusicXMLSaxParser ..> Notes.AbstractNoteFactory : << depends on >>
}

' ------------ '
' Main classes '
' ------------ '
package Main {
    class LenSymphony {
        + {static} main(args: String[]): void
    }

    LenSymphony ..> MusicXML.MusicXMLSaxParser : << orchestrates >>
    LenSymphony ..> Music.Score : << orchestrates >>
    LenSymphony ..> Synthesizer.SimpleMusicSynthesizer : << orchestrates >>
}

' --- RELATIONS ENTRE PACKAGES ---

' Note -> Music (Structure uses Note)
Music.Staff --> Notes.Note : uses
Music.Score ..> Music.Staff : composition

' Synthesizer -> Note (Synthé synthesizes Note)
Synthesizer.NoteSynthesizer --> Notes.Note : knows

' Music -> Synthesizer (Staff uses Instrument)
Music.Staff o-- Synthesizer.Instrument : uses


@enduml
```

## Feature list

| Features                                               | Design Pattern(s) (?) | Author(s)   |
|--------------------------------------------------------|-----------------------|-------------|
| Representation of a note's pitch (name + octave)       |                       |             |
| Representation of a note/silence value                 |                       |             |
| Representation of a musical note                       |                       | Nahel       |
| Representation of a silence                            |                       | Léo         |
| Representation of a point on a note                    |                       | Léo         |
| Representation of a tie between notes                  |                       | Nahel       |
| Representation of a staff                              |                       | Abderahmane |
| Traversal of notes/silences in a staff                 |                       |             |
| Representation of a musical piece                      |                       |             |
| Creation of musical elements (notes, silences)         |                       | Maxence     |
| Generation of the "pure" sound for a note              |                       | Abderahmane |
| Addition of harmonics to the sound of a note           |                       |             |
| Application of an ADSR envelope to the sound of a note |                       |             |
| Application of a vibrato to the sound of a note        |                       |             |
| Addition of random noise to the sound of a note        |                       |             |
| Synthesis of the bass drum sound                       |                       |             |
| Synthesis of the snare drum sound                      |                       |             |
| Synthesis of the cymbal sound                          |                       |             |
| Synthesis of the triangle sound                        |                       |             |
| Synthesis of the timpani sound                         |                       |             |
| Synthesis of the xylophone sound                       |                       |             |
| Definition of virtual instruments                      |                       | Maxence     |
| Synthesis of the ensemble piece sound                  |                       |             |
| Command line management                                |                       |             |

## Team

This project has been developed by:

- Leconte Léo
- Delille Nahel
- Lawniczak Maxence
- Bouzara Abderahmane
