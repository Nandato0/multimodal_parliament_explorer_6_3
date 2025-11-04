package XMLParser;

import org.bson.BsonDocument;
import org.bson.BsonString;
import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/** Dom Parser für die MDB
 * @author ziad
 */
public class XMLParserMDB {

    private static final String FILENAME = "src/main/resources/MdB-Stammdaten(5)/MDB_STAMMDATEN.XML";

    /**
     * helper function for XMLFile Node usig JDOM
     * @param file the filepath which rootNode is returned
     * @returns the root Node of the xml file as an Element
     */
    public Element getXMlFileNode(String file){
        try{
            SAXBuilder sax = new SAXBuilder();
            Document doc = sax.build(new File(file));
            Element rootNode = doc.getRootElement();
            return rootNode;
        }
        catch (IOException | JDOMException e){
            e.printStackTrace();
            return null;
        }
    }

    /**
     * parsed alle informationen eines Abgeordneten für die datenbank
     * @return liste von bson dokumenten
     */
    public ArrayList<org.bson.Document> MDBtoDataBase(){

        ArrayList<org.bson.Document> documentsMDB = new ArrayList<org.bson.Document>();

        Element rootNode = getXMlFileNode(FILENAME);
        List<Element> root = rootNode.getChildren("MDB");

        for (Element oneMDB : root) { // sucht nach der 20 wahlperiode
            Element wahlPer = oneMDB.getChild("WAHLPERIODEN")
                    .getChildren("WAHLPERIODE").stream()
                    .filter(WAHLPERIODE -> "20".equals(WAHLPERIODE.getChild("WP").getText()))
                    .findFirst()
                    .orElse(null);

            if (wahlPer != null){      //if MDB is in current Whalperiode then get the MDB info (Name)
                BsonDocument document = new BsonDocument();

                String wahlkreis = "NONE";
                String sterbedatum = "";
                try {
                    wahlkreis = wahlPer.getChild("WKR_NAME").getText();
                }catch (NullPointerException e){
                }


                String id = oneMDB.getChildText("ID");
                document.append("_id",  new BsonString(id));

                Element namen = oneMDB.getChild("NAMEN");
                List<Element> allInfoNameMDB = namen.getChildren();
                for (Element infoNameMDB: allInfoNameMDB) {
                    String name = infoNameMDB.getChildText("NACHNAME");
                    String surName = infoNameMDB.getChildText("VORNAME");
                    String titel = infoNameMDB.getChildText("ANREDE_TITEL");
                    String akadTitel  = infoNameMDB.getChildText("AKAD_TITEL");

                    document.append("name", new BsonString(name));
                    document.append("firstname", new BsonString(surName));
                    document.append("title", new BsonString(titel));
                    document.append("akademischertitel", new BsonString(akadTitel));
                }

                List<Element> biografischeAngaben = oneMDB.getChildren("BIOGRAFISCHE_ANGABEN");
                for (Element moreInfo:biografischeAngaben){
                    String geburtsdatum = moreInfo.getChildText("GEBURTSDATUM");
                    String geschlecht = moreInfo.getChildText("GESCHLECHT");
                    String geburtsort =moreInfo.getChildText("GEBURTSORT");
                    String partei = moreInfo.getChildText("PARTEI_KURZ");
                    String beruf = moreInfo.getChildText("BERUF");
                    String familienstand  = moreInfo.getChildText("FAMILIENSTAND");
                    String religion  = moreInfo.getChildText("RELIGION");
                    String VITA_KURZ = moreInfo.getChildText("VITA_KURZ");

                    try {
                        sterbedatum = moreInfo.getChildText("STERBEDATUM");
                    }catch (NullPointerException e){
                    }
                    document.append("Geburtsdatum", new BsonString(geburtsdatum));
                    document.append("geburtsort", new BsonString(geburtsort));
                    document.append("sterbedatum", new BsonString(sterbedatum));
                    document.append("Geschlecht", new BsonString(geschlecht));
                    document.append("beruf", new BsonString(beruf));
                    document.append("familienstand", new BsonString(familienstand));
                    document.append("religion", new BsonString(religion));
                    document.append("vita", new BsonString(VITA_KURZ));


                    document.append("Partei", new BsonString(partei));
                }
                document.append("Wahlkreis", new BsonString(wahlkreis));

                BsonDocument oneMDBbson = document.toBsonDocument();
                org.bson.Document MDB = org.bson.Document.parse(oneMDBbson.toJson());
                documentsMDB.add(MDB);
            }
        }
        return documentsMDB;
    }
}
