package XMLParser;

import org.bson.BsonDocument;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import org.bson.BsonDocument;
import org.bson.BsonString;
import org.bson.conversions.Bson;
import org.jdom2.*;
import org.jdom2.input.SAXBuilder;
import org.jdom2.util.IteratorIterable;
import javax.xml.XMLConstants;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.io.InputStream;
import java.net.URL;

/**
 * Dom Parser für die Reden
 * @author ziad
 */
public class XMlParserReden {
    //public static final String xmlUrl = "https://www.bundestag.de/resource/blob/1042764/5f0b45e3f87acf9040d4097c95799d3e/20211.xml";

    /**
     * hilfsfunktion für die rrot node
     * @param xmlUrl
     * @return root node
     */
    public Element getXmlRootElement(String xmlUrl) {
        try {
            SAXBuilder sax = new SAXBuilder();
            InputStream inputStream = new URL(xmlUrl).openStream();
            org.jdom2.Document doc = sax.build(inputStream);
            inputStream.close();

            return doc.getRootElement();

        } catch (IOException | JDOMException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Dom parser der das protokoll durchgeht und alle infos extrahiert und in ein liste von bson dokumenten speichert
     * @param xmlUrl
     * @return bson liste
     */
    public ArrayList<Document> speechXMLfile(String xmlUrl) {
        ArrayList<org.bson.Document> documentsReden = new ArrayList<org.bson.Document>();

        Element rootNode = getXmlRootElement(xmlUrl);
        System.out.println(rootNode);
        String sitzungDatum = rootNode.getAttribute("sitzung-datum").getValue();
        String sitzungsStart = rootNode.getAttribute("sitzung-start-uhrzeit").getValue();
        String sitzungsEnde = rootNode.getAttribute("sitzung-ende-uhrzeit").getValue();
        String sitzungsNr = rootNode.getAttribute("sitzung-nr").getValue();
        String sitzungsOrt = rootNode.getAttribute("sitzung-ort").getValue() ;
        String wahlperiode = rootNode.getAttribute("wahlperiode").getValue();


        Element root = rootNode.getChild("sitzungsverlauf");
        List<Element> sitzungsbeginn = root.getChildren();
        for (Element tagesordnung : sitzungsbeginn) {
            if (tagesordnung.getName() == "tagesordnungspunkt") {
                String tagesordnungspunkt = "NONE";
                Element targetTagesordnungJeweils = tagesordnung.getChildren("p").stream()
                        .filter(p -> "T_fett".equals(p.getAttributeValue("klasse")) || "T_NaS".equals(p.getAttributeValue("klasse")))
                        .findFirst()
                        .orElse(null);

                if (targetTagesordnungJeweils != null) {
                    tagesordnungspunkt = targetTagesordnungJeweils.getText();
                }
                List<Element> reden = tagesordnung.getChildren("rede");

                for (Element rede : reden) {
                    BsonDocument bsonDocument = new BsonDocument();
                    String redenId = rede.getAttribute("id").getValue();

                    int index = 0;
                    String Speech = "";
                    String rednerFunktion = "NONE";
                    String rednerFraktion = "NONE";

                    Element rednerKlasse = rede.getChildren("p").stream()
                            .filter(p -> "redner".equals(p.getAttributeValue("klasse")))
                            .findFirst()
                            .orElse(null);
                    if (rednerKlasse != null) {
                        Element redner = rednerKlasse.getChild("redner");// second level
                        Element rednerName = redner.getChild("name"); // third level
                        Element rednerRolle = rednerName.getChild("rolle"); // fourth level

                        String rednerId = redner.getAttribute("id").getValue();
                        String rednerVorname = rednerName.getChild("vorname").getText();
                        String rednerNachname = rednerName.getChild("nachname").getText();
                        try {
                            rednerFraktion = rednerName.getChild("fraktion").getText();
                        } catch (NullPointerException e) {
                        }
                        if (rednerRolle != null) {
                            rednerFunktion = rednerRolle.getChild("rolle_lang").getText();
                        }
                        List<Content> inhalt = rede.getContent();
                        for (Content textinhalt : inhalt) {
                            if (index < 3) { // durchläuft die klausel 3 mal
                                index = index + 1;
                            } else {
                                Speech = Speech.concat(textinhalt.getValue());
                            }
                        }// rednerId, String vorname, String nachname, String fraktion, String funktion, String datum, String tagesordnungspunkt, String text

                        //System.out.println(rednerId + "" + rednerVorname + "" + rednerNachname + "" + Speech );
                        bsonDocument.append("_id", new BsonString(redenId));
                        bsonDocument.append("text", new BsonString(Speech));
                        bsonDocument.append("speaker", new BsonString(rednerId));
                        bsonDocument.append("date", new BsonString(sitzungDatum));
                        bsonDocument.append("starttime", new BsonString(sitzungsStart));
                        bsonDocument.append("endtime", new BsonString(sitzungsEnde));
                        bsonDocument.append("index", new BsonString(sitzungsNr));
                        bsonDocument.append("place", new BsonString(sitzungsOrt));
                        bsonDocument.append("wp", new BsonString(wahlperiode));
                        bsonDocument.append("Tagesordnungspunkt", new BsonString(tagesordnungspunkt));
                        bsonDocument.append("name", new BsonString(rednerVorname));
                        bsonDocument.append("nachname", new BsonString(rednerNachname));


                        //System.out.println(redenId);

                        BsonDocument oneRedeBsonDocument = bsonDocument.toBsonDocument();
                        org.bson.Document oneRedeDocument = org.bson.Document.parse(oneRedeBsonDocument.toJson());
                        documentsReden.add(oneRedeDocument);
                    }

                }
            }
        }
        return documentsReden;
    }
}
