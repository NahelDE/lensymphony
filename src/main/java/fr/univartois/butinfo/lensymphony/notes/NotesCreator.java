package fr.univartois.butinfo.lensymphony.notes;

import java.util.List;

public class NotesCreator implements AbstractNoteFactory{

    private static final NotesCreator INSTANCE = new NotesCreator();

    private NotesCreator() {
        // constructeur privé
    }

    /**
     *
     * @return the instance of the singleton NotesCreator
     */
    public static NotesCreator getInstance() {
        return INSTANCE;
    }

    /**
     * Creates a rest with the given value.
     *
     * @param value The value of the rest.
     * @return The created rest.
     */
    @Override
    public Note createRest(NoteValue value) {
        return new Rest(value);
    }

    /**
     * Creates a note with the given pitch and value.
     *
     * @param pitch The pitch of the note.
     * @param value The value of the note.
     * @return The created note.
     */
    @Override
    public Note createNote(NotePitch pitch, NoteValue value) {
        return new MusicalNote(pitch, value);
    }

    /**
     * Creates a dotted note from the given existing note.
     *
     * @param note The existing note on which to add a dot.
     * @return The created dotted note.
     */
    @Override
    public Note createDottedNote(Note note) {
        return new DottedNote(note);
    }

    /**
     * Creates a note representing a fermata on the given note.
     *
     * @param note The note on which to add a fermata.
     * @return The created note with a fermata.
     */
    @Override
    public Note createFermataOn(Note note) {
        return new FermataNote(note);
    }

    /**
     * Creates a note representing the tie of the given notes.
     *
     * @param notes The notes to tie together.
     * @return The created tied note.
     */
    @Override
    public Note createTiedNotes(List<Note> notes) {
        return new TiedNote(notes);
    }
}
