package Teilnehmer;

import database.MongoDBHandler;
import org.bson.Document;
import org.json.JSONArray;
import org.json.JSONObject;

import javax.json.Json;
import java.io.*;
import java.util.*;

/**
 * RednerFactory
 */
public class RednerFactory {
    private List<Redner> rednerList = new ArrayList<>();
    private Map<String, Redner> rednerMap = new HashMap<>();
    private MongoDBHandler mongoDBHandler;

    public RednerFactory(MongoDBHandler mongoDBHandler) {
        this.mongoDBHandler = mongoDBHandler;
    }

    /**
     * Gibt RednerMap zurück
     * @return
     */
    public Map<String, Redner> getRednerMap() {
        for (Redner redner : rednerList) {
            rednerMap.put(redner.getRednerID(), redner);
        }
        return rednerMap;
    }

    /**
     * Wandelt die List<Document> in Redner-Objekte um und fügt sie zur rednerList hinzu.
     * @param RednerdocumentList Die Liste von Document-Objekten.
     */
    public void setRednerList(List<Document> RednerdocumentList) throws FileNotFoundException {

        for (Document Rednerdoc : RednerdocumentList) {
            Redner redner = createRedner(Rednerdoc);
            rednerList.add(redner);  // Fügt das Redner-Objekt zur Liste hinzu

        }
    }

    /**
     * Wandelt ein Document in ein Redner-Objekt um.
     * @param RednerDoc Das Document, das die Redner-Daten enthält.
     * @return Das Redner-Objekt.
     */
    public Redner createRedner(Document RednerDoc) {
        String surename = RednerDoc.getString("firstname");
        String lastname = RednerDoc.getString("name");
        String rednerID = RednerDoc.getString("_id");
        String fraktionName = RednerDoc.getString("Partei") != null ? RednerDoc.getString("Partei") : "" ;
        Fraktion fraktion = new Fraktion(fraktionName) != null ? new Fraktion(fraktionName) : null;

        String birthdate = RednerDoc.getString("Geburtsdatum");
        String birthplace = RednerDoc.getString("geburtsort") != null ? RednerDoc.getString("geburtsort") : "";
        String geschecht = RednerDoc.getString("Geschlecht") != null ? RednerDoc.getString("Geschlecht") : "";
        String beruf = RednerDoc.getString("beruf") != null ? RednerDoc.getString("beruf") : "";
        String religion = RednerDoc.getString("religion") != null ? RednerDoc.getString("religion") : "";

        String hq_picture = getValue(surename + " " +  lastname, "ImageURL");
        String picID = getValue(surename + " " + lastname, "_id");


        return new Redner(surename, lastname, birthdate,birthplace,geschecht,beruf,religion, fraktion, rednerID, hq_picture, picID);
    }


    /**
     * Gibt die Liste von Rednern zurück.
     * @return Die Liste von Rednern.
     */
    public List<Redner> getRednerList() {
        return rednerList;
    }

    /**
     * Gibt einen Redner basierend auf der ID zurück, falls vorhanden.
     * @param id Die ID des Redners.
     * @return Der Redner oder null, wenn kein Redner mit der ID gefunden wurde.
     */
    public Redner getRedner(String id) {
        for (Redner redner : rednerList) {
            return redner.getRednerID().equals(id) ? redner : null;
        }
        return null;
    }


    /**
     * Gibt den Value zurück von Pictures mit einem Namen als Parameter
     * @param name
     * @param value
     * @return
     */
    public String getValue(String name, String value) {
        List<Document> Picdocuments = mongoDBHandler.readAllDocuments("Pictures");
        for (Document Picdoc : Picdocuments) {
            String pictureName = Picdoc.getString("Vorname") + " " + Picdoc.getString("Nachname");
            if (pictureName.equals(name)) {
                return Picdoc.getString(value);
            }
        }
        return "";
    }
}
