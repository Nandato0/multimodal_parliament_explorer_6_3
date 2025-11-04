package XMI;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import database.MongoDBHandler;
import org.bson.Document;
import static com.mongodb.client.model.Filters.eq;

/**
 * Klasse die der XMISpeeches mongodb  extra informationen bringt
 * @author ziad
 */
public class XMIRednerId { // damit die speaker id (und andere) auch in den datenbank von den Anno ist
    public static MongoDBHandler mongoDBHandler = new MongoDBHandler();

    /**
     * fügt der XMIspeeches von der speeches collection extra informationen hinzu
     */
    public void addMoreInfo () {
        MongoCollection<Document> annoCollection = mongoDBHandler.getCollection("XMISpeeches");
        MongoCollection<Document> speeches = mongoDBHandler.getCollection("speeches");
        for (Document xmidoc : annoCollection.find()) {
            Object id = xmidoc.get("_id");
            Document docB = speeches.find(eq("_id", id)).first();
            if (docB != null) {
                Object speakerID = docB.get("speaker");
                Object tagesordnungspunkt = docB.get("Tagesordnungspunkt");
                Object datum = docB.get("date");
                Object name = docB.get("name");
                Object nachname = docB.get("nachname");

                Document updateFields = new Document("speaker", speakerID)
                        .append("Tagesordnungspunkt", tagesordnungspunkt)
                        .append("Datum", datum)
                        .append("name", name)
                        .append("nachname", nachname);

                annoCollection.updateOne(eq("_id", id),
                        new Document("$set", updateFields));

            }
        }

    }
    /**
     * fügt der XMIspeeches von der Speaker collection extra informationen hinzu
     */
    public void addMoreinfoSpeaker() {
        MongoCollection<Document> annoCollection = mongoDBHandler.getCollection("test3");
        MongoCollection<Document> speeches = mongoDBHandler.getCollection("speaker");
        for (Document xmidoc : annoCollection.find()) {
            Object id = xmidoc.get("speaker");
            Document docB = speeches.find(eq("_id", id)).first();
            if (docB != null) {
                Object Partei = docB.get("Partei");
                Object Geschlecht = docB.get("Geschlecht");

                Document updateFields = new Document("Partei",Partei )
                        .append("Geschlecht", Geschlecht);

                annoCollection.updateOne(eq("speaker", id),
                        new Document("$set", updateFields));
            }
        }

    }
}
