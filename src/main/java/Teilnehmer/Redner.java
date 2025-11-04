package Teilnehmer;

import Sitzung.Rede;

/**
 * Redner
 */
public class Redner extends Person implements Person.PersonInterface {
    private String surename;
    private String lastname;
    private String birthdate;
    private String birthplace;
    private String geschlecht;
    private String beruf;
    private String religion;
    private Fraktion fraktion;
    private String RednerID;
    private String hq_picture;
    private String picID;


    /**
     * Erstellt Redner Konstruktor
     * @param surename
     * @param lastname
     * @param birthdate
     * @param fraktion
     * @param RednerID
     * @param picID
     */
    public Redner(String surename, String lastname, String birthdate,String birthplace, String geschlecht, String beruf, String religion, Fraktion fraktion, String RednerID, String hq_picture, String picID) {
        this.surename = surename;
        this.lastname = lastname;
        this.birthdate = birthdate;
        this.birthplace = birthplace;
        this.geschlecht = geschlecht;
        this.beruf = beruf;
        this.religion = religion;
        this.fraktion = fraktion;
        this.RednerID = RednerID;
        this.hq_picture = hq_picture;
        this.picID = picID;
    }

    /**
     * Gibt den Geburtsort zurück
     * @return
     */
    public String getBirthplace(){
        return birthplace;
    }

    /**
     * Setzt Geburtstag ein
     * @param birthplace
     */
    public void setBirthplace(String birthplace){
        this.birthplace = birthplace;
    }

    /**
     * Gibt Geschlecht zurück
     * @return
     */
    public String getGeschlecht() {
        return geschlecht;
    }

    /**
     * Setzt Geschlecht ein
     * @param geschlecht
     */
    public void setGeschlecht(String geschlecht) {
        this.geschlecht = geschlecht;
    }

    /**
     * Gibt Beruf zurück
     * @return
     */
    public String getBeruf(){
        return beruf;
    }

    /**
     * Setzt Beruf ein
     * @param beruf
     */
    public void setBeruf(String beruf){
        this.beruf = beruf;
    }

    /**
     * Gibt Religion zurück
     * @return
     */
    public String getReligion(){
        return religion;
    }

    /**
     * Setzt Religion ein
     * @param religion
     */
    public void setReligion(String religion){
        this.religion = religion;
    }

    /**
     * Konstruktor
     * @param RednerID
     */
    public Redner(String RednerID) {
        this.RednerID = RednerID;
    }

    /**
     * Gibt BildID zurück
     * @return
     */
    public  String getPicID(){
        return picID;
    }

    /**
     * Setzt BildID ein
     * @param picID
     */
    public void setPicID(String picID) {
        this.picID = picID;
    }

    /**
     * Gibt Bild-Link zurück
     * @return
     */
    public String getHq_picture() {
        return hq_picture;
    }

    /**
     * Setzt Bild-Link ein
     * @param hq_picture
     */
    public void setHq_picture(String hq_picture) {
        this.hq_picture = hq_picture;
    }

    @Override
    public String getRednerID() {
        return RednerID;
    }

    @Override
    public void setRednerID(String RednerID) {
        this.RednerID = RednerID;
    }

    @Override
    public String getSurename() {
        return surename;
    }

    @Override
    public void setSurename(String surename) {
        this.surename = surename;
    }

    @Override
    public String getLastname() {
        return lastname;
    }

    @Override
    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    @Override
    public String getBirthdate() {
        return birthdate;
    }

    @Override
    public void setBirthdate(String birthdate) {
        this.birthdate = birthdate;
    }

    @Override
    public Fraktion getFraktion() {
        return fraktion;
    }

    @Override
    public void setFraktion(Fraktion fraktion) {
        this.fraktion = fraktion;
    }
}
