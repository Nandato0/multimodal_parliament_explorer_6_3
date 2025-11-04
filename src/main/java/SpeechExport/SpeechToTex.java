package SpeechExport;



import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import java.util.Objects;

/**
 * @author Memet
 * In dieser Klasse wird der LaTex code angefertigt. Dies passiert mithilfe der Command Klasse wo die Struktur von LaTex code in Funktion zusammengefasst.
 * Im Head Bereich werden die nötigen usepackages benutzt und dann später wird durch jede rede von einem Redner, die mithilfe seiner speakerID, gefunden wird, durch iterriert und
 * für jede rede der text mit dem Datum niedergeschrieben.
 * Die gefilterte Speaker collection sowie die bilder collcetion werden ebenfalss übergeben, damit Bild und Meta, in die PDF eingefügt werden können.
 */

public class SpeechToTex {
    public static String toTex(FindIterable<Document> redeData, FindIterable<Document> speakerData, MongoCollection<Document> pictureCollection) {
        StringBuilder tex = new StringBuilder();


        tex.append(new Command("documentclass", "article"));
        tex.append(new Command("usepackage", "inputenc").addOption("utf8"));
        tex.append(new Command("usepackage", "graphicx"));
        tex.append(new Command("title", "Parlamentsreden von: " + redeData.first().getString("name") + " " + redeData.first().getString("nachname")));


        Document picDoc = pictureCollection.find(new Document("Vorname", redeData.first().getString("name"))
                        .append("Nachname", redeData.first().getString("nachname"))).first();


        tex.append(new Command("date", ""));
        tex.append(new Command("begin", "document"));
        tex.append(new Command("maketitle", ""));

        tex.append(new Command("begin", "center"));

        String picURL = (picDoc != null) ? picDoc.getString("ImageURL") : "https://www.dav-tuebingen.de/chameleon/mediapool/thumbs/6/28/Mann_411x298-ID7845-0b77e34d03adac8e9e945238cb92f69e.jpg";
        String imagePath = "src/main/resources/exportBilder/image.jpg";

        try {
            ImagesDownloader.downloadImage(picURL, imagePath);
            tex.append(new Command("includegraphics", imagePath).addOption("width=0.5\\textwidth") + "\\\\");
        } catch (Exception e) {
            e.printStackTrace();
        }

        tex.append(new Command("textbf", "RednerID: " + speakerData.first().getString("_id") + "\\\\" + "Fraktion: " + speakerData.first().getString("Partei") + "\\\\" +
                "Geburtsadatum: " + speakerData.first().getString("Geburtsdatum") + "\\\\" + "Geschlecht: " + speakerData.first().getString("Geschlecht") + "\\\\" + "Geburtsort: " +
                speakerData.first().getString("geburtsort") + "\\\\" + "Religion: " + speakerData.first().getString("religion") + "\\\\" + "Beruf: " + speakerData.first().getString("beruf")));

        tex.append(new Command("end", "center"));

        tex.append(new Command("newpage", ""));
        tex.append(new Command("tableofcontents", ""));
        tex.append(new Command("newpage", ""));


        for (Document rede : redeData)  {

            String text = rede.getString("text");
            String datum = rede.getString("Datum");
            String tagesordnugspunkt = rede.getString("Tagesordnungspunkt");

            tex.append(new Command("section", !Objects.equals(tagesordnugspunkt, "NONE") ? " " + tagesordnugspunkt : "Nicht bennanter Tagespunkt"));
            tex.append(new Command("textbf", "Rede vom " + datum + "\\\\"));
            tex.append(new Command("textbf", "Rede: " + text));
            tex.append(new Command("newpage", ""));
        }

        tex.append(new Command("end", "document"));
        return tex.toString();
    }
}

