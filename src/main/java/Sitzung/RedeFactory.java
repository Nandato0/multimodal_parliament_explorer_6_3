package Sitzung;

import Teilnehmer.Redner;
import org.apache.uima.UIMAException;
import org.apache.uima.fit.factory.JCasFactory;
import org.apache.uima.jcas.JCas;
import org.bson.Document;

import javax.print.Doc;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RedeFaktory
 */
public class RedeFactory {
    // Map<String, Rede> redeMap = new HashMap<String, Rede>();
    private List<Rede> redeList = new ArrayList<>();
    private Map<String, Rede> redeMap = new HashMap<>();




    /**
     * Gibt die RedeMap zurück
     * @return
     */
    public Map<String, Rede> getRedeMap() {
        for (Rede rede : redeList) {
            redeMap.put(rede.getRedeID(), rede);  // Fügt jede Rede in die Map ein, wobei die RedeID der Schlüssel ist
        }
        return redeMap;  // Gibt die Map zurück
    }


    /**
     * Setzt die RedenListe ein
     * @param documentList
     */
    public void setRedeList(List<Document> documentList) {
        for (Document doc : documentList) {
            Rede rede = createRede(doc);
            redeList.add(rede);
        }
    }

    /**
     * Erstellt eine Rede
     * @param doc
     * @return
     */
    public Rede createRede(Document doc) {
        String RedeID = doc.getString("_id");
        String rede = doc.getString("text");
        String RednerID = doc.getString("speaker");

        String datum = doc.getString("date");
        String index = doc.getString("index");
        String name = doc.getString("name");
        String nachname = doc.getString("nachname");
        String tagesordnungspunkt = doc.getString("Tagesordnungspunkt");

        // Überprüfen, ob die Felder Arrays oder Objekte sind
        List<Document> namedEntities = castToList(doc.get("named_entities"));
        List<Document> tokens = castToList(doc.get("tokens"));
        List<Document> pos = castToList(doc.get("POS"));
        List<Document> sentences = castToList(doc.get("sentences"));
        List<Document> dependencies = castToList(doc.get("Dependencies"));
        String sentimentSpeech = doc.getString("sentimentSpeech");
        return new Rede(RedeID, RednerID, rede, index, name, nachname,  tagesordnungspunkt, datum, namedEntities, tokens, pos, sentences, dependencies, sentimentSpeech);
    }


    /**
     * Gibt die Rede zurück
     * @param RedeID
     * @return
     */
    public Rede getRede(String RedeID) {
        for (Rede rede : redeList) {
            return rede.getRedeID().equals(RedeID) ? rede : null;
        }
        return null;
    }

    /**
     * Gibt die Redenliste zurück
     * @return
     */
    public List<Rede> getRedeList() {
        return redeList;
    }


    /**
     * Casten auf eine liste
     * @param object
     * @return
     */
    private List<Document> castToList(Object object) {
        if (object instanceof List<?>) {
            return (List<Document>) object;
        } else if (object instanceof Document) {
            return new ArrayList<>();
        } else if (object != null) {
            return new ArrayList<>();
        } else {
            return new ArrayList<>();
        }
    }


    /**
     * Eine Funktion fuer den VideoParser um die zugehoerige speech ID zu finden
     * @param index
     * @param lastName
     * @return
     */
    public String findSpeechId(String index, String lastName) {
        for (Rede rede : redeList) {
            if (rede.getIndex().equals(index) && rede.getNachname().equals(lastName)) {
                return rede.getRedeID();
            }
        }
        return null;
    }
}
