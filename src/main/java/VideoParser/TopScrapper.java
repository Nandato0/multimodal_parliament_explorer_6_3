package VideoParser;

import Sitzung.RedeFactory;
import database.MongoDBHandler;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.List;

/**
 * @author Memet
 * In dieser Klasse werden die Video Urls von den Reden des Tagesordnungpunkts 16 aus der Sitzung 207 bereitgestellt.
 */

public class TopScrapper {

    private static final String BASE_URL = "https://www.bundestag.de";

    private static final String MP4_URL_START = "https://cldf-od.r53.cdn.tv1.eu/1000153copo/ondemand/app144277506/145293313/";
    private static final String MP4_URL_END = "_h264_1920_1080_5000kb_baseline_de_5000.mp4";

    private RedeFactory redeFactory;

    public TopScrapper(RedeFactory redeFactory) {
        this.redeFactory = redeFactory;
    }

    /**
     * Mit Jsoup wird von einer Seite die Video-Id gezogen um mit dieser dann die URL zu bauen die zum Video in Form einer mp4 führt.
     * Anschließend werden diese als Dokument zusammengefasst und in MongoDB gespeichert
     */
    public void videoFetch(MongoDBHandler dbHandler) {

        String collectionName = "videos";

        try {
            Document doc = Jsoup.connect(BASE_URL + "/mediathekoverlay?videoid=7619882&view=main&videoid=7619882").ignoreContentType(true).get();

            Elements videoLinks = doc.select("a.bt-fl-teaser.bt-open-in-overlay");

            String index = indexFetch(doc);

            for (Element mp4 : videoLinks) {
                String videoId = mp4.attr("data-videoid");
                String videoMP4_URL = MP4_URL_START + videoId + "/" + videoId + MP4_URL_END;


                //Einfuegen von Namen der Rednern
                Element personInfo = mp4;

                if (personInfo != null) {
                    String personName = personInfo.selectFirst("h5.bt-fl-teaser__text--name").text();
                    String personParty = personInfo.selectFirst("p.bt-fl-teaser__text--function").text();

                    String title = "";
                    String firstName = "";
                    String lastName = "";

                    String[] nameParts = personName.split(", ");
                    if (nameParts.length == 2) {
                        lastName = nameParts[0];
                        String[] firstNameParts = nameParts[1].split(". ");
                        if (firstNameParts.length == 2) {
                            title = firstNameParts[0];
                            firstName = firstNameParts[1];
                        }
                        else{
                            firstName = nameParts[1];
                        }
                    }
                    else {
                        lastName = personName;
                    }

                    String speechId = redeFactory.findSpeechId(index, lastName);

                    VideoDownlaoder.downloadVideo(videoMP4_URL, speechId, videoId);

                    //Dokument erstellen, vorerst pruefen ob schon vorhanden in MongoDB
                    org.bson.Document controllDoc = dbHandler.readDocument(collectionName, "videoID", videoId);

                    if (controllDoc == null) {
                        org.bson.Document videoDoc = new org.bson.Document()
                                .append("videoID", videoId)
                                .append("speechId", speechId)
                                .append("index", index)
                                .append("name", lastName)
                                .append("firstName", firstName)
                                .append("title", title)
                                .append("Party", personParty)
                                .append("VideoURL", videoMP4_URL);
                        dbHandler.insertOneDoc(collectionName, videoDoc);
                    }
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String indexFetch(Document doc) {
        Element title = doc.selectFirst("h3.bt-artikel__title");
        if (title != null) {
            String text = title.text();
            int indexSitzung = text.indexOf("Sitzung");

            String teilText = text.substring(0, indexSitzung).trim();
            String[] teilParts = teilText.split(" ");
            String index = teilParts[teilParts.length - 1].replace(".", "");
            return index;
        }
        return "";
    }
}