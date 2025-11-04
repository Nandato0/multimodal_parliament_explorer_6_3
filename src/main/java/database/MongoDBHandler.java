package database;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class MongoDBHandler {
    private MongoClient client;
    private MongoDatabase db;
    MongoConfig Config = new MongoConfig("src/main/resources/PPR_WiSe24_Project_6_3.txt");

    String host = Config.getRemote_host();
    String database = Config.getRemote_database();
    String user = Config.getRemote_user();
    String password = Config.getRemote_password();
    String port = Config.getRemote_port();
    String collection = Config.getRemote_collection();
    String uri = String.format(
            "mongodb://%s:%s@%s:%s/?authSource=%s&readPreference=primary&appname=MongoDB%%20Compass&directConnection=true&ssl=false",
            user, password, host, port, database);

    /**
     * Stellt die Verbindung zu MongoDB her
     */
    public MongoDBHandler() {
        this.client = MongoClients.create(uri);
        this.db = client.getDatabase(database);
    }



    /**
     * fügt einer collection dokumente hinzu
     * @param collectionName
     * @param doc
     */
    public void insertOneDoc(String collectionName, Document doc) {
        getCollection(collectionName).insertOne(doc);
    }

    /**
     * fügt einer collection mehrere dokumente hinzu
     * @param collectionName
     * @param docs
     */
    public void insertManyDocs(String collectionName, List<Document> docs) {
        getCollection(collectionName).insertMany(docs);
    }

    /**
     * Liest von einer collection Dokumente mit einem schlüssel attribute
     * @param collectionName
     * @param idField
     * @param idValue
     * @return
     */
    public Document readDocument(String collectionName, String idField, String idValue) {
        MongoCollection<Document> col = getCollection(collectionName);
        return col.find(new Document(idField, idValue )).first();
    }

    /**
     * Liest alle Dokumente aus einer Sammlung
     * @param collectionName
     * @return
     */
    public List<Document> readAllDocuments(String collectionName) {
        return getCollection(collectionName).find().into(new ArrayList<>());
    }


    /**
     * Löscht dokumente
     * @param collectionName
     * @param doc
     */
    public void deleteDoc(String collectionName, Document doc) {
        getCollection(collectionName).deleteMany(doc);
    }

    /**
     * Zählt alle Dokumente
     * @param collectionName
     * @return
     */
    public long countDocs(String collectionName) {
        return getCollection(collectionName).countDocuments();
    }


    /**
     * Aktualisiert ein Dokument
     * @param collectionName
     * @param doc
     * @param updateDoc
     */
    public void updateOneDoc(String collectionName, Document doc, Document updateDoc) {
        Document updateOperation = new Document("$set", updateDoc);
        getCollection(collectionName).updateOne(doc, updateOperation);
    }


    /**
     * Updatet eine liste mit Dokumenten
     * @param collectionName
     * @param docs
     * @param updateDoc
     */
    public void updateManyDocs(String collectionName, List<Document> docs, Document updateDoc) {
        for (Document doc : docs) {
            updateOneDoc(collectionName, doc, updateDoc);
        }
    }

    /**
     * Gibt die Collection zurück
     * @param collectionName
     * @return
     */
    public MongoCollection<Document> getCollection(String collectionName) {
        return db.getCollection(collectionName);
    }

    public MongoDatabase getDb() {
        return db;
    }

    /**
     * Die methode lädt die Configdatei und speichert sie.
     * @return
     */
    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream input = new FileInputStream("src/main/java/resources/config.properties")) {
            props.load(input);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return props;
    }




}
