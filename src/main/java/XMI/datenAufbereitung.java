package XMI;

import com.google.gson.Gson;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.json.JSONObject;
import database.*;

import javax.json.Json;
import javax.print.Doc;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * @author Ziad
 * @author Yassine
 * @author Memet
 * Beritet die Daten für die Visualsiereung vor
 */
public class datenAufbereitung {
    /**
     * zählt das vorkommen von namedEntities jeweil für jeden type
     * und bereitet die struktur für 3d.js vor
     * @param xmiData
     * @return String json
     */
    public String namedEntitySunburst(FindIterable<Document> xmiData) {
        Map<String, Map<String, Integer>> groupedEntities = new HashMap<>();

        for (Document rede : xmiData ) {
            List<Document> namedEntities = (List<Document>) rede.get("named_entities");
            for (Document namedEntity : namedEntities) {
                String type = namedEntity.getString("type");
                String entity = namedEntity.getString("entity");

                groupedEntities.computeIfAbsent(type, k -> new HashMap<>());
                Map<String, Integer> entityCountMap = groupedEntities.get(type);
                entityCountMap.put(entity, entityCountMap.getOrDefault(entity, 0) + 1);
            }
        }

        Gson gson = new Gson();

        Map<String, Object> root = new HashMap<>();
        root.put("name", "NamedEntities");

        List<Map<String, Object>> children = new ArrayList<>();
        for (Map.Entry<String, Map<String, Integer>> entry : groupedEntities.entrySet()) {
            Map<String, Object> typeNode = new HashMap<>();
            typeNode.put("name", entry.getKey());

            List<Map<String, Object>> entityNodes = new ArrayList<>();
            for (Map.Entry<String, Integer> entity : entry.getValue().entrySet()) {
                Map<String, Object> entityNode = new HashMap<>();
                entityNode.put("name", entity.getKey());
                entityNode.put("value", entity.getValue());
                entityNodes.add(entityNode);
            }

            typeNode.put("children", entityNodes);
            children.add(typeNode);
        }
        root.put("children", children);
        String namedEntityDataJson = gson.toJson(root);

    return namedEntityDataJson;
    }

    /**
     * Holt sich dich die Sentiment Werte aus der Rede Datei und teilt diese anhand des Werts in 5 Kategorien und gibt diese dann als+
     * Json zurück
     * @param redeData
     * @return
     */
    public String sentimentRadar(FindIterable<Document> redeData) {
        List<Double> sentimentValues = new ArrayList<>();

        for (Document rede : redeData) {
            List<Document> sentences = rede.get("sentences", List.class);
            if (sentences != null) {
                for (Document sentence : sentences) {
                    String sentimentStr = sentence.getString("sentiment");
                    if (sentimentStr != null) {
                        try {
                            Double sentiment = Double.parseDouble(sentimentStr);
                            sentimentValues.add(sentiment);
                        } catch (NumberFormatException e) {
                            System.err.println("Ungültiger Sentiment-Wert: " + sentimentStr);
                        }
                    }
                }
            }
        }


        int[] counts = new int[5];
        for (Double sentiment : sentimentValues) {
            //Positiv
            if (sentiment >= 0.6 && sentiment <= 1) {
                counts[4]++;
                // Leicht Positiv
            } else if (sentiment >= 0.1 && sentiment < 0.6) {
                counts[3]++;
                // Neutral
            } else if (sentiment >= -0.1 && sentiment < 0.1) {
                counts[2]++;
                //Leicht negativ
            } else if (sentiment >= -0.5 && sentiment < -0.1) {
                counts[1]++;
                //Negativ
            } else if (sentiment >= - 1 && sentiment < -0.5) {
                counts[0]++;
            }
        }

        Map<String, Integer> sentimentData = new HashMap<>();
        sentimentData.put("Negativ", counts[0]);
        sentimentData.put("Leicht negativ", counts[1]);
        sentimentData.put("Neutral", counts[2]);
        sentimentData.put("Leicht positiv", counts[3]);
        sentimentData.put("Positiv", counts[4]);

        Gson gson = new Gson();
        String sentimentDataJson = gson.toJson(sentimentData);

        return sentimentDataJson;
    }


    /**
     * Holt sich die POS-Tags aus der Rede Datei und gibt sie mit der Häufigkeit als JSon zurück.
     * @param redeData
     * @return
     */
    public String getPosData(FindIterable<Document> redeData) {
        Map<String, Integer> posCount = new HashMap<>();

        for (Document rede : redeData) {
            List<Document> posTags = rede.get("POS", List.class);
            if (posTags != null) {
                for (Document posValue : posTags) {
                    String posType = posValue.getString("type");
                    if (posType != null) {
                        posCount.put(posType, posCount.getOrDefault(posType, 0) + 1);
                    }
                }
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : posCount.entrySet()) {
            Map<String, Object> posData = new HashMap<>();
            posData.put("pos", entry.getKey());
            posData.put("count", entry.getValue());
            result.add(posData);
        }
        Gson gson = new Gson();
        String posDataJson = gson.toJson(result);

        return posDataJson;
    }


    /**
     * Holt die Topics aus der rede Datei summiert die Werte und gibt als Json-String aus.
     * @param redeData
     * @return
     */
    public String getTopicsData(FindIterable<Document> redeData) {
        Map<String, Double> topicCount = new HashMap<>();

        for (Document rede : redeData) {
            List<Document> topics = rede.get("topics", List.class);
            if (topics != null) {
                for (Document topic : topics) {
                    String type = topic.getString("topic");
                    Double score = Double.valueOf(topic.getString("score"));
                    if (type != null && score != null) {
                        topicCount.put(type, topicCount.getOrDefault(type,Double.valueOf(0)) + score);
                    }
                }
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Double> entry : topicCount.entrySet()) {
            Map<String, Object> topicData = new HashMap<>();
            topicData.put("topic", entry.getKey());
            topicData.put("score",  (int) Math.round(entry.getValue()));
            result.add(topicData);
        }
        Gson gson = new Gson();
        String topicsDataJson = gson.toJson(result);
        System.out.println(topicsDataJson);
        return topicsDataJson;
    }

}
