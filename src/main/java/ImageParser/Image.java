package ImageParser;

import database.MongoDBHandler;
import org.jsoup.Jsoup;
import org.jsoup.Connection;
import org.json.JSONArray;
import org.json.JSONObject;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.net.URL;

/**
 * Image
 */
public class Image {
    private static final String API_URL = "https://www.bundestag.de/ajax/filterlist/de/abgeordnete/biografien/Abgeordnete20/862712-862712?limit=9999&view=BTBiographyList";

    /**
     * Holt die Liste der Abgeordneten, extrahiert deren Namen, ID und Bild-URL und speichert diese in einer MongoDB-Datenbank, falls sie noch nicht vorhanden sind.
     * @param dbHandler
     */
    public static void extractAndParseAbgeordnetenUrls(MongoDBHandler dbHandler, String collection) {
        try {
            Document doc = Jsoup.connect(API_URL).get();

            Elements link = doc.select("a[href]");
            for (Element linkElement : link) {
                String abgeordnetenSeite = linkElement.attr("href");

                String id = abgeordnetenSeite.split("-")[abgeordnetenSeite.split("-").length - 1];
                String abgeordnetenVorname = linkElement.attr("title").split(",")[0];
                String abgeordnetenNachname = linkElement.attr("title").split(",")[1].trim();
                List<String> abgeordnetenFotograf = extractAbgeordnetenImageUrl(abgeordnetenSeite, id, abgeordnetenVorname, abgeordnetenNachname,dbHandler);

                org.bson.Document controllDoc = dbHandler.readDocument(collection, "_id", id);
                if(controllDoc == null) {
                    org.bson.Document picturesDoc = new org.bson.Document()
                            .append("_id", id)
                            .append("ImageURL", abgeordnetenFotograf.get(0))
                            .append("Nachname", abgeordnetenVorname)
                            .append("Vorname", abgeordnetenNachname)
                            .append("Fotograf", abgeordnetenFotograf.get(1));

                    dbHandler.insertOneDoc("Pictures", picturesDoc);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Extrahiert das Bild-URL und den Fotografen des Abgeordneten von dessen Seite.
     * @param abgeordnetenSeite
     * @param id
     * @param abgeordnetenVorname
     * @param abgeordnetenNachname
     * @param dbHandler
     * @return
     */
    public static List<String> extractAbgeordnetenImageUrl(String abgeordnetenSeite, String id, String abgeordnetenVorname, String abgeordnetenNachname, MongoDBHandler dbHandler) {
        try {
            List<String> abgeordnetenFotograf = new ArrayList<>();
            Document doc = Jsoup.connect(abgeordnetenSeite).get();
            Element link = doc.selectFirst("div.e-image__wrapper.--rounded img");
            String imageUrl = "https://www.bundestag.de" + link.attr("data-img-md-normal");

            Element authorLink = doc.select("figcaption.e-image__subline span").get(1);
            String authorName = authorLink.text().split("/")[authorLink.text().split("/").length - 1].trim().replace("(", "").replace(")", "");

            abgeordnetenFotograf.add(imageUrl);
            abgeordnetenFotograf.add(authorName);
            return abgeordnetenFotograf;
        }
        catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
