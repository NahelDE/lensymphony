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
    }

    interface Note {
        + getFrequency(): double
        + getDuration(tempo: int): int
    }
}

' --------------- '
' Sound synthesis '
' --------------- '
package Synthesizer {

    interface NoteSynthesizer {
        + {static} SAMPLE_RATE : int
        + synthesize(note: Notes.Note, tempo: int, volume: double) : double[]
    }

    class CymbalNoteSynthesizer implements NoteSynthesizer {
        - {static} INSTANCE : CymbalNoteSynthesizer
        - ATTACK : double
        - DECAY  : double
        - OMEGA  : double
        - random : Random
        + {static} getInstance() : CymbalNoteSynthesizer
        + synthesize(note: Notes.Note, tempo: int, volume: double) : double[]
    }

    class SnareDrumNoteSynthesizer implements NoteSynthesizer {
        - {static} INSTANCE : SnareDrumNoteSynthesizer
        - ATTACK : double
        - DECAY  : double
        - random : Random
        + {static} getInstance() : SnareDrumNoteSynthesizer
        + synthesize(note: Notes.Note, tempo: int, volume: double) : double[]
    }

    class KickDrumSynthesizer implements NoteSynthesizer {
        - {static} INSTANCE : KickDrumSynthesizer
        - F_START : double
        - F_END   : double
        - DECAY   : double
        + {static} getInstance() : KickDrumSynthesizer
        + synthesize(note: Notes.Note, tempo: int, volume: double) : double[]
    }

    class TriangleNoteSynthesizer implements NoteSynthesizer {
        - {static} INSTANCE : TriangleNoteSynthesizer
        - HARMONICS_COUNT : int
        + {static} getInstance() : TriangleNoteSynthesizer
        + synthesize(note: Notes.Note, tempo: int, volume: double) : double[]
    }

    class TimpaniNoteSynthesizer implements NoteSynthesizer {
        - {static} INSTANCE : TimpaniNoteSynthesizer
        + {static} getInstance() : TimpaniNoteSynthesizer
        + synthesize(note: Notes.Note, tempo: int, volume: double) : double[]
    }

    ' ---- Ajout du Xylophone ---- '
    class XylophoneNoteSynthesizer implements NoteSynthesizer {
        - {static} INSTANCE : XylophoneNoteSynthesizer
        - HARMONICS_COUNT : int
        + {static} getInstance() : XylophoneNoteSynthesizer
        + synthesize(note: Notes.Note, tempo: int, volume: double) : double[]
    }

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
        + KICK_DRUM
        + CYMBAL
        + TIMPANI
        + XYLOPHONE
    }

    ' Relations '
    CymbalNoteSynthesizer --> Notes.Note : << uses >>
    SnareDrumNoteSynthesizer --> Notes.Note : << uses >>
    KickDrumSynthesizer --> Notes.Note : << uses >>
    TriangleNoteSynthesizer --> Notes.Note : << uses >>
    TimpaniNoteSynthesizer --> Notes.Note : << uses >>
    XylophoneNoteSynthesizer --> Notes.Note : << uses >>

    Instrument o-- NoteSynthesizer
}

' ---------------- '
' Score Structure '
' ---------------- '
package Music {
    class Staff {
        - notes: List<Notes.Note>
        - instrument: Synthesizer.Instrument
        + Staff(instrument: Synthesizer.Instrument)
        + addNote(note: Notes.Note): void
        + getInstrument(): Synthesizer.Instrument
        + size(): int
    }

    class Score {
        - tempo: int
        - staves: List<Staff>
        + Score(tempo: int, staves: List<Staff>)
        + getTempo(): int
        + getStaves(): List<Staff>
        + getAllNotes(): List<Notes.Note>
    }

    Score o-- "*" Staff
    Staff o-- "*" Notes.Note
    Staff o-- Synthesizer.Instrument
}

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
| Addition of harmonics to the sound of a note           |                       | Léo         |
| Application of an ADSR envelope to the sound of a note |                       | Maxence     |
| Application of a vibrato to the sound of a note        |                       | Abderahmane |
| Addition of random noise to the sound of a note        |                       | Nahel       |
| Synthesis of the bass drum sound                       |                       | Nahel       |
| Synthesis of the snare drum sound                      |                       | Maxence     |
| Synthesis of the cymbal sound                          |                       | Abderahmane |
| Synthesis of the triangle sound                        |                       | Léo         |
| Synthesis of the timpani sound                         |                       | Abderahmane |
| Synthesis of the xylophone sound                       |                       | Nahel       |
| Definition of virtual instruments                      |                       | Maxence     |
| Synthesis of the ensemble piece sound                  |                       |             |
| Command line management                                |                       |             |

## Team

This project has been developed by:

- Leconte Léo
- Delille Nahel
- Lawniczak Maxence
- Bouzara Abderahmane
