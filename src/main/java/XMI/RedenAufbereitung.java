package XMI;

import Sitzung.Rede;
import com.mongodb.client.FindIterable;
import org.bson.Document;

import javax.print.Doc;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

/**
 * Volltext visaulisierungen die
 *
 * @author ziad
 */
public class RedenAufbereitung {


    /**
     * hilsklasse für die Annotationen
     */
    class Annotation {
        int begin;
        int end;
        String level; // POS oder namedEntity
        String type;
        String color;

        public Annotation(int begin, int end, String level, String type, String color) {
            this.begin = begin;
            this.end = end;
            this.level = level;
            this.type = type;
            this.color = color;
        }
    }


    /**
     * baut einen einen großen string mit html <span></span> elementen für die textvisualiesierung
     * POS namedEntities und sentences
     * @param nlpdataIterable
     * @return String
     */
    public String volltextVisualiserung(FindIterable<Document> nlpdataIterable) {
        Map<String, String> colorMapping = new HashMap<>();
        colorMapping.put("LOC", "#FFD700");
        colorMapping.put("PER", "#ADFF2F");
        colorMapping.put("ORG", "#60b8a9");
        colorMapping.put("MISC", "#45c2ec");

        colorMapping.put("ADV", "#e53535");
        colorMapping.put("ADJ", "#609cec");
        colorMapping.put("NOUN", "#0115ec");
        colorMapping.put("PUNCT", "#dd06ec");
        colorMapping.put("CCONJ", "#FF6347");
        colorMapping.put("ADP", "#8A2BE2");
        colorMapping.put("DET", "#00CED1");
        colorMapping.put("VERB", "#FF69B4");
        colorMapping.put("PROPN", "#00FA9A");
        colorMapping.put("PRON", "#CD5C5C");
        colorMapping.put("SCONJ", "#FFA500");
        colorMapping.put("PART", "#DA70D6");
        colorMapping.put("NUM", "#B0C4DE");
        colorMapping.put("X", "#D3D3D3");

        Document nlpdata = nlpdataIterable.first();


        String eineRede = nlpdata.get("text").toString();
        List<Document> pos = (List<Document>) nlpdata.get("POS");
        List<Document> namedEntities = (List<Document>) nlpdata.get("named_entities");
        List<Document> sentences = (List<Document>) nlpdata.get("sentences");
        int sentenceIndex = 0;

        StringBuilder fulltext = new StringBuilder();

        //  Alle Annotationen in der Klasse sammeln
        List<Annotation> annotations = new ArrayList<>();
        for (Document doc : pos) {
            String type = doc.getString("type");
            annotations.add(new Annotation(
                    doc.getInteger("begin"),
                    doc.getInteger("end"),
                    "POS",
                    type,
                    colorMapping.getOrDefault(type, "#CCCCCC")
            ));
        }
        for (Document doc : namedEntities) {
            String type = doc.getString("type");
            annotations.add(new Annotation(
                    doc.getInteger("begin"),
                    doc.getInteger("end"),
                    "NE",
                    type,
                    colorMapping.getOrDefault(type, "#00FF00")
            ));
        }
        //namedEntities können mehrere wörter sein
        // Sortieren nach Position NamedEntities zuerst wenn gleicher Beginn
        annotations.sort((anno1, anno2) -> {
            if (anno1.begin != anno2.begin)                                // wenn nichgt gleiche begin
                return Integer.compare(anno1.begin, anno2.begin);
            if (!anno1.level.equals(anno2.level))                           // wenn nicht gleiche type und gleiche begin
                return anno1.level.equals("NE") ? -1 : 1;
            return Integer.compare(anno2.end, anno1.end);                 // wenn gleiche type und gleiche begin, längere zuerst
        });

        int currentIndex = 0;
        Stack<Annotation> openTags = new Stack<>();     // Stack

        // string aufbau
        for (Annotation annotation : annotations) {
            if (annotation.begin > currentIndex) {
                fulltext.append(eineRede, currentIndex, annotation.begin);
                currentIndex = annotation.begin;
            }

            // Öffnende spanTags einfügen
            if (annotation.level.equals("NE")) {
                fulltext.append("<span class=\"secondary\" data-color=\"")
                        .append(annotation.color)
                        .append("\" style=\"background-color: ")
                        .append(annotation.color)
                        .append(";\">");
                openTags.push(annotation); // alle NE
            } else if (annotation.level.equals("POS")) {

                String word = eineRede.substring(annotation.begin, annotation.end);
                fulltext.append("<span class=\"primary\" data-color=\"")
                        .append(annotation.color)
                        .append("\" style=\"background-color: ")
                        .append(annotation.color)
                        .append(";\">")
                        .append(word)
                        .append("</span>");
                currentIndex = annotation.end;

                while (sentenceIndex < sentences.size()
                        && sentences.get(sentenceIndex).getInteger("end") <= currentIndex) {
                    double sentiment = Double.parseDouble(sentences.get(sentenceIndex).getString("sentiment"));
                    fulltext.append("<span class=\"sentiment-icon ")
                            .append("\" title=\"Sentiment: ")
                            .append(sentiment)
                            .append("\">ℹ️</span>");

                    sentenceIndex++;
                }

            }

            // Wenn NamedEntities endet und kein POS
            while (!openTags.isEmpty() && openTags.peek().end <= currentIndex) {
                fulltext.append("</span>");
                openTags.pop();
            }
        }

        //Reste des textes
        if (currentIndex < eineRede.length()) {
            fulltext.append(eineRede.substring(currentIndex));
        }

        while (!openTags.isEmpty()) {
            fulltext.append("</span>");
            openTags.pop();
        }
        return fulltext.toString();

    }


}
