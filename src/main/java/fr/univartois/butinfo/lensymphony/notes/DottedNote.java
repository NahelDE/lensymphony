package fr.univartois.butinfo.lensymphony.notes;

public class DottedNote implements Note{
    private final Note inner;

    public DottedNote(Note inner) {
        this.inner = inner;
    }

    @Override
    public double getFrequency() {
        return inner.getFrequency();
    }

    @Override
    public int getDuration(int tempo) {
        double base = (double)inner.getDuration(tempo)*1.5;
        int multplied = (int) Math.round(base); // Math.round() is like (int)doubleThing but rounds correctly :)
        return multplied;
    }
}
