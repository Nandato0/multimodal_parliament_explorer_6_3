package Teilnehmer;

/**
 * Fraktion
 */
public class Fraktion {
    private String name;
    private int abgeordnetenanzahl = 0;

    /**
     * Erstellt Fraktion Konstruktor
     * @param name
     */
    public Fraktion(String name) {
        this.name = name;
    }

    /**
     * Gibt name zurück
     * @return
     */
    public String getName() {
        return name;
    }

    /**
     * Setzt Name ein
     * @param name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gibt die Abgeordnetenanzahl einer Fraktion zurück
     * @return
     */
    public int getAbgeordnetenanzahl() {
        return abgeordnetenanzahl;
    }

    /**
     * Setzt die Abgeordnetenanzahl ein
     * @param abgeordnetenanzahl
     */
    public void setAbgeordnetenanzahl(int abgeordnetenanzahl) {
        this.abgeordnetenanzahl = abgeordnetenanzahl;
    }
}

