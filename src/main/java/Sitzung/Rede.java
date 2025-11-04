package Sitzung;

import Teilnehmer.Redner;
import org.bson.Document;

import java.util.List;

/**
 * Rede
 */
public class Rede {
    private String RedeID;
    private String RednerID;
    private String rede;
    private String tagesordnungspunkt;
    private String datum;
    private String index;
    private String name;
    private String nachname;
    private List<Document> namedEntities;
    private List<Document> tokens;
    private List<Document> pos;
    private List<Document> sentences;
    private List<Document> dependencies;
    private String sentimentSpeech;

    /**
     * Rede Konstruktor
     * @param redeID
     * @param rednerID
     * @param rede
     * @param tagesordnungspunkt
     * @param datum
     * @param index
     * @param nachname
     * @param name
     * @param namedEntities
     * @param tokens
     * @param pos
     * @param sentences
     * @param dependencies
     * @param sentimentSpeech
     */
    public Rede(String redeID, String rednerID, String rede, String index, String name, String nachname, String tagesordnungspunkt, String datum, List<Document> namedEntities, List<Document> tokens, List<Document> pos, List<Document> sentences, List<Document> dependencies, String sentimentSpeech) {
        this.RedeID = redeID;
        this.RednerID = rednerID;
        this.rede = rede;
        this.index = index;
        this.name = name;
        this.nachname = nachname;
        this.tagesordnungspunkt = tagesordnungspunkt;
        this.datum = datum;

        this.namedEntities = namedEntities;
        this.tokens = tokens;
        this.pos = pos;
        this.sentences = sentences;
        this.dependencies = dependencies;
        this.sentimentSpeech = sentimentSpeech;
    }





    /**
     * Leere Rede Konstruktor
     */
    public Rede() {
    }

    /**
     * Setzt Tagesordnungspunkt ein
     * @param tagesordnungspunkt
     */
    public void setTagesordnungspunkt(String tagesordnungspunkt) {
        this.tagesordnungspunkt = tagesordnungspunkt;
    }

    /**
     * Gibt die RedeID zurück
     * @return
     */
    public String getRedeID() {
        return RedeID;
    }

    /**
     * Setzt die Id ein
     * @param id
     */
    public void setRedeID(String id) {
        this.RedeID = RedeID;
    }

    /**
     * Gibt den RednerID zurück
     * @return
     */
    public String getRednerID() {
        return RednerID;
    }

    /**
     * Setzt den Redner ein
     * @param redner
     */
    public void setRednerID(Redner redner) {
        this.RednerID = RednerID;
    }

    /**
     * Gibt die Rede zurück
     * @return
     */
    public String getRede() {
        return rede;
    }

    /**
     * Setzt die Rede ein
     * @param rede
     */
    public void setRede(String rede) {
        this.rede = rede;
    }

    /**
     * Gibt das Datum zurück
     * @return
     */
    public String getDatum() {
        return datum;
    }

    /**
     * Setzt das Datum ein
     * @param datum
     */
    public void setDatum(String datum) {
        this.datum = datum;
    }

    /**
     * Gibt den Index zurueck
     * @return
     */
    public String getIndex() { return index; }

    /**
     * Setzt den Index ein
     * @param index
     */
    public void setIndex(String index) {this.index = index; }

    /**
     * Gibt Namen zurueck
     * @return
     */
    public String getName() {return name;}

    /**
     * Setzt namen ein
     * @param name
     */
    public void setName(String name) {this.name = name;}

    /**
     * Gibt Nachnamen zurueck
     * @return
     */
    public String getNachname() {return nachname;}

    /**
     * Setzt Nachnamen ein
     * @param nachname
     */
    public void setNachname(String nachname) {this.nachname = nachname;}


    /**
     * Gibt Tagesordnungspunkt zurück
     * @return
     */
    public String getTagesordnungspunkt() {
        return tagesordnungspunkt;
    }

    /**
     * Setzt Tagesordnungspunkt ein
     */
    public void setTagesordnungspunkt() {
        this.tagesordnungspunkt = tagesordnungspunkt;
    }

    /**
     * Gibt die NamedEntities zurück
     * @return
     */
    public List<Document> getNamedEntities() {
        return namedEntities;
    }

    /**
     * Setzt die NamedEntities ein
     * @param namedEntities
     */
    public void setNamedEntities(List<Document> namedEntities) {
        this.namedEntities = namedEntities;
    }

    /**
     * Gibt die Tokens zurück
     * @return
     */
    public List<Document> getTokens() {
        return tokens;
    }

    /**
     * Setzt die tokens ein
     * @param tokens
     */
    public void setTokens(List<Document> tokens) {
        this.tokens = tokens;
    }


    /**
     * Gibt die POS
     * @return
     */
    public List<Document> getPos() {
        return pos;
    }

    /**
     * Setzt die pos
     * @param pos
     */
    public void setPos(List<Document> pos) {
        this.pos = pos;
    }

    /**
     * Gibt die sentences zurück
     * @return
     */
    public List<Document> getSentences() {
        return sentences;
    }

    /**
     * Setzt die sentences ein
     * @param sentences
     */
    public void setSentences(List<Document> sentences) {
        this.sentences = sentences;
    }

    /**
     * Gibt die Dependencies
     * @return
     */
    public List<Document> getDependencies() {
        return dependencies;
    }

    /**
     * Setzt die Dependencies
     * @param dependencies
     */
    public void setDependencies(List<Document> dependencies) {
        this.dependencies = dependencies;
    }

    /**
     * Gibt die Sentiment von einer Rede
     * @return
     */
    public String getSentimentSpeech() {
        return sentimentSpeech;
    }

    /**
     * Setzt das Sentiment einer rede ein
     * @param sentimentSpeech
     */
    public void setSentimentSpeech(String sentimentSpeech) {
        this.sentimentSpeech = sentimentSpeech;
    }


}



