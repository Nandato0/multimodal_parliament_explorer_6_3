package XMLParser;

import com.mongodb.client.MongoCollection;
import database.MongoDBHandler;
import org.bson.Document;

import static com.mongodb.client.model.Filters.eq;

import java.util.ArrayList;
import java.util.Set;

/**
 * Klasse die checkt ob neue Reden auf der Bundestagsseite hinzugefügt wurden
 * und ob alle MDB schon in der datenbank sind
 * @author Ziad El Jomaa
 */
public class CheckReden {
    XMlParserReden XMLparser = new XMlParserReden();
    XMLParserMDB xmlParserMDB = new XMLParserMDB();
    WebScraper webScraper = new WebScraper();

    /**
     * checkt nach MDB und führt parser aus
     * wenn nicht vorhanden fügt er es ein in die Datenbank
     * @param mongoDB
     */
    public void checkMongoDbMDB(MongoDBHandler mongoDB){
        MongoCollection<Document> speaker = mongoDB.getCollection("speaker");
        ArrayList<Document> allMDB = xmlParserMDB.MDBtoDataBase();

        for (Document oneMDB : allMDB){
            String MDBID = oneMDB.getString("_id");
            Document search = new Document("_id", MDBID);
            Document found = (Document) speaker.find(search).first(); // sucht ob die speakerId schon in der datenbank vorhanden ist| found ist das ganze dokument dann

            if (found != null) {
                System.out.println("MDB bereits vorhanden");
            }
            else{
                speaker.insertOne(oneMDB);
            }
        }
    }

    /**
     * checkt nach neuen Reden, parst sie und fügt es ein in die Datenbank
     * @param mongoDB
     */
    public void checkMongoDbReden(MongoDBHandler mongoDB){
        MongoCollection<Document> speeches = mongoDB.getCollection("speeches");
        MongoCollection<Document> XMLSpeeches = mongoDB.getCollection("XMLSpeeches");

        Set<String> allLinks = webScraper.scrapeBundestagWebsite();
        for (String link: allLinks){
            Document urlXML = new Document("url", link);
            Document XMlUrl = XMLSpeeches.find(urlXML).first();
            if (XMlUrl != null){
                System.out.println("Protokoll bereits vorhanden");
            }
            else {
                XMLSpeeches.insertOne(urlXML);
                ArrayList<Document> allSpeeches = XMLparser.speechXMLfile(link);
                for (Document oneSpeech : allSpeeches){
                    String redenid = oneSpeech.getString("_id");
                    Document search = new Document("_id", redenid);
                    Document found = (Document) speeches.find(search).first(); // sucht ob die redenId schon in der datenbank vorhanden ist| found ist das ganze dokument dann

                    if (found != null) {
                        System.out.println("Rede bereits vorhanden");
                    }
                    else{
                        speeches.insertOne(oneSpeech);
                    }
                }
            }
        }
    }
}
