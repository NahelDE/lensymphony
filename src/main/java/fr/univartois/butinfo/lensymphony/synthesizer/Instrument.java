package fr.univartois.butinfo.lensymphony.synthesizer;

public enum Instrument {
    PIANO("Piano", PureNoteSynthesizer.getInstance()),
    VIOLIN("Violin", PureNoteSynthesizer.getInstance()),
    GUITAR("Guitar", PureNoteSynthesizer.getInstance());

    final String name;
    final PureNoteSynthesizer synthesizer;

    Instrument(String name, PureNoteSynthesizer synthesizer){
        this.name = name;
        this.synthesizer = synthesizer;
    }

    public String getName(){
        return name;
    }
}
