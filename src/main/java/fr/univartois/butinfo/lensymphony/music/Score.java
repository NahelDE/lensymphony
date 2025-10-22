package fr.univartois.butinfo.lensymphony.music;

<<<<<<< HEAD
public class Score {
}
=======
import fr.univartois.butinfo.lensymphony.notes.Note;
import java.util.List;
import java.util.ArrayList;

/**
 * Represents the entire musical score, containing the tempo and all staves.
 * @author Lawniczak Maxence
 * @version 0.1.0
 */
public class Score {

    private final int tempo;
    private final List<Staff> staves;

    /**
     * Constructor for the Score.
     * @param tempo The tempo of the music (in BPM).
     * @param staves The list of staves in the score.
     */
    public Score(int tempo, List<Staff> staves) {
        this.tempo = tempo;
        this.staves = staves;
    }

    /**
     * Returns the tempo of the score.
     * @return The tempo (BPM).
     */
    public int getTempo() {
        return tempo;
    }

    /**
     * Returns the list of staves.
     * @return The list of staves.
     */
    public List<Staff> getStaves() {
        return staves;
    }

    /**
     * Flattens all notes from all staves into a single, sequential list.
     * This is useful for simple single-track synthesizers (like SimpleMusicSynthesizer).
     * @return A list containing all notes from all staves.
     */
    public List<Note> getAllNotes() {
        List<Note> allNotes = new ArrayList<>();
        for (Staff staff : staves) {
            for (Note note : staff) {
                allNotes.add(note);
            }
        }
        return allNotes;
    }
}
>>>>>>> e12cdae0727e5c00bfd4f86917b01ff34a7d6ebb
