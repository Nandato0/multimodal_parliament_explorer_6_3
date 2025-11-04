package Sitzung;

/**
 * Comment
 */
public class Comment {
    private String id;
    private String speechID;
    private String text;
    private String speakerID;

    /**
     * Konstruktor
     * @param id
     * @param speechID
     * @param text
     * @param speakerID
     */
    public Comment(String id, String speechID, String text, String speakerID) {
        this.id = id;
        this.speechID = speechID;
        this.text = text;
        this.speakerID = speakerID;
    }


    /**
     * Gibt die Id zurück
     * @return
     */
    public String getId() {
        return id;
    }

    /**
     * Setzt die ID
     * @param id
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Gibt die RedenID zurück
     * @return
     */
    public String getSpeechID() {
        return speechID;
    }

    /**
     * Setzt die RedenID ein
     * @param speechID
     */
    public void setSpeechID(String speechID) {
        this.speechID = speechID;
    }

    /**
     * Gibt den Redetext zurück
     * @return
     */
    public String getText() {
        return text;
    }

    /**
     * Setzt den text ein
     * @param text
     */
    public void setText(String text) {
        this.text = text;
    }

    /**
     * Gibt die RednerID zurück
     * @return
     */
    public String getSpeakerID() {
        return speakerID;
    }

    /**
     * Setzt die RednerID ein
     * @param speakerID
     */
    public void setSpeakerID(String speakerID) {
        this.speakerID = speakerID;
    }


}
