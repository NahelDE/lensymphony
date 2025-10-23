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

    class NotePitch {
        - pitchClass: PitchClass
        - octave: int
        - frequency: double
        + frequency(): double
        + flat(): NotePitch
        + sharp(): NotePitch
    }

    interface Note {
        + getFrequency(): double
        + getDuration(tempo: int): int
    }

    interface AbstractNoteFactory {
        + createRest(value: NoteValue): Note
        + createNote(pitch: NotePitch, value: NoteValue): Note
        + createDottedNote(note: Note): Note
        + createFermataOn(note: Note): Note
        + createTiedNotes(notes: List<Note>): Note
    }

    class MusicalNote implements Note {
        - pitch: NotePitch
        - value: NoteValue
        + getPitch(): NotePitch
        + getValue(): NoteValue
        + getFrequency(): double
        + getDuration(tempo: int): int
    }

    class Rest implements Note {
        - value: NoteValue
        + getFrequency(): double
        + getDuration(tempo: int): int
    }

    class DottedNote implements Note {
        - inner: Note
        + getFrequency(): double
        + getDuration(tempo: int): int
    }

    class FermataNote implements Note {
        - inner: Note
        + getFrequency(): double
        + getDuration(tempo: int): int
    }

    class TiedNote implements Note {
        - tiedNotes: List<Note>
        + getFrequency(): double
        + getDuration(tempo: int): int
    }

    class NotesCreator implements AbstractNoteFactory {
        - {static} INSTANCE: NotesCreator
        + {static} getInstance(): NotesCreator
    }

    NotePitch o-- PitchClass
    DottedNote o--> Note : << decorates >>
    FermataNote o--> Note : << decorates >>
    TiedNote o--> "*" Note : << contains >>
    NotesCreator --> MusicalNote : << creates >>
    NotesCreator --> Rest : << creates >>
    NotesCreator --> DottedNote : << creates >>
    NotesCreator --> FermataNote : << creates >>
    NotesCreator --> TiedNote : << creates >>
}

' ------- '
' Parsing '
' ------- '
package MusicXML {
    class MusicXMLSaxParser {
        - noteFactory: Notes.AbstractNoteFactory
        - tempo: int
        + getTempo(): int
        + getParts(): Map<String, List<Notes.Note>>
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
        + synthesize(note: Notes.Note, tempo: int, volume: double): double[]
    }

    interface MusicSynthesizer {
        + synthesize(): void
        + getSamples(): double[]
        + getAudioData(): byte[]
        + play(): void
        + save(filename: String): void
    }

    class SimpleMusicSynthesizer implements MusicSynthesizer {
        - notes: Iterable<Notes.Note>
        - synthesizer: NoteSynthesizer
        - tempo: int
        - samples: double[]
        + SimpleMusicSynthesizer(tempo: int, notes: Iterable<Notes.Note>, synthetizer: NoteSynthesizer)
        + synthesize(): void
        + getSamples(): double[]
    }
    SimpleMusicSynthesizer o-- "*" Notes.Note
    SimpleMusicSynthesizer o-- "1" NoteSynthesizer

    class PureNoteSynthesizer implements NoteSynthesizer {
        - {static} INSTANCE: PureNoteSynthesizer
        + {static} getInstance(): PureNoteSynthesizer
        + synthesize(note: Notes.Note, tempo: int, volume: double): double[]
    }
    PureNoteSynthesizer --> Notes.Note : << uses >>

    abstract class AbstractSynthesizerDecorator implements NoteSynthesizer {
        - inner: NoteSynthesizer
        # AbstractSynthesizerDecorator(inner: NoteSynthesizer)
        + synthesize(note: Notes.Note, tempo: int, volume: double): double[]
    }
    AbstractSynthesizerDecorator o--> NoteSynthesizer : inner

    class ADSRSynthesizer extends AbstractSynthesizerDecorator {
        - attackDuration: double
        - decayDuration: double
        - sustainLevel: double
        - releaseDuration: double
        + ADSRSynthesizer(inner: NoteSynthesizer, a: double, d: double, s: double, r: double)
        + synthesize(note: Notes.Note, tempo: int, volume: double): double[]
    }

    class HarmonicSynthesizer extends AbstractSynthesizerDecorator {
        - harmonicsCount: int
        + HarmonicSynthesizer(inner: NoteSynthesizer, harmonicsCount: int)
        + synthesize(note: Notes.Note, tempo: int, volume: double): double[]
    }

    class ComplexHarmonicSynthesizer extends AbstractSynthesizerDecorator {
        - harmonicsCount: int
        - h: IntUnaryOperator
        - a: BiFunction<Integer, Double, Double>
        + ComplexHarmonicSynthesizer(inner: NoteSynthesizer, harmonicsCount: int, h: IntUnaryOperator, a: BiFunction<Integer, Double, Double>)
        + synthesize(note: Notes.Note, tempo: int, volume: double): double[]
    }
    ComplexHarmonicSynthesizer ..> IntUnaryOperator : << uses >>
    ComplexHarmonicSynthesizer ..> "BiFunction<Integer, Double, Double>" : << uses >>

    class NoiseSynthesizer extends AbstractSynthesizerDecorator {
        - noiseLevel: double
        + NoiseSynthesizer(inner: NoteSynthesizer, noiseLevel: double)
        + synthesize(note: Notes.Note, tempo: int, volume: double): double[]
    }

    class VibratoDecorator extends AbstractSynthesizerDecorator {
        - depth: double
        - speed: double
        + VibratoDecorator(inner: NoteSynthesizer, depth: double, speed: double)
        + synthesize(note: Notes.Note, tempo: int, volume: double): double[]
    }
    VibratoDecorator --|> AbstractSynthesizerDecorator

    ' ---- Percussion synthesizers (Sprint 5) ----
    class CymbalNoteSynthesizer implements NoteSynthesizer {
        - {static} INSTANCE: CymbalNoteSynthesizer
        - ATTACK: double
        - DECAY: double
        - OMEGA: double
        - random: Random
        + {static} getInstance(): CymbalNoteSynthesizer
        + synthesize(note: Notes.Note, tempo: int, volume: double): double[]
    }

    class SnareDrumNoteSynthesizer implements NoteSynthesizer {
        - {static} INSTANCE: SnareDrumNoteSynthesizer
        - ATTACK: double
        - random: Random
        + {static} getInstance(): SnareDrumNoteSynthesizer
        + synthesize(note: Notes.Note, tempo: int, volume: double): double[]
    }

    class KickDrumSynthesizer implements NoteSynthesizer {
        - {static} INSTANCE: KickDrumSynthesizer
        - F_START: double
        - F_END: double
        - DECAY: double
        + {static} getInstance(): KickDrumSynthesizer
        + synthesize(note: Notes.Note, tempo: int, volume: double): double[]
    }

    class TriangleNoteSynthesizer implements NoteSynthesizer {
        - {static} INSTANCE: TriangleNoteSynthesizer
        - HARMONICS_COUNT: int
        + {static} getInstance(): TriangleNoteSynthesizer
        + synthesize(note: Notes.Note, tempo: int, volume: double): double[]
    }

    class TimpaniNoteSynthesizer implements NoteSynthesizer {
        - {static} INSTANCE: TimpaniNoteSynthesizer
        + {static} getInstance(): TimpaniNoteSynthesizer
        + synthesize(note: Notes.Note, tempo: int, volume: double): double[]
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
    }

    Instrument o-- NoteSynthesizer
    CymbalNoteSynthesizer --> Notes.Note : << uses >>
    SnareDrumNoteSynthesizer --> Notes.Note : << uses >>
    KickDrumSynthesizer --> Notes.Note : << uses >>
    TriangleNoteSynthesizer --> Notes.Note : << uses >>
    TimpaniNoteSynthesizer --> Notes.Note : << uses >>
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
    Staff o-- "*" Notes.Note
    Staff o-- Synthesizer.Instrument

    class Score {
        - tempo: int
        - staves: List<Staff>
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
    class LenSymphony {
        - {static} noteFactory: Notes.AbstractNoteFactory
        + {static} main(args: String[]): void
    }

    LenSymphony --> Notes.AbstractNoteFactory : << uses >>
    LenSymphony --> MusicXML.MusicXMLSaxParser : << uses >>
    LenSymphony --> Synthesizer.Instrument : << uses >>
    LenSymphony --> Music.Score : << creates >>
    LenSymphony --> Music.Staff : << creates >>
    LenSymphony --> Synthesizer.SimpleMusicSynthesizer : << creates >>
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
