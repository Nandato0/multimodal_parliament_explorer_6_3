package nlp;


import Sitzung.Rede;
import Sitzung.RedeFactory;
import database.MongoDBHandler;
import de.tudarmstadt.ukp.dkpro.core.api.lexmorph.type.pos.POS;
import org.apache.uima.fit.factory.JCasFactory;
import org.apache.uima.fit.util.JCasUtil;
import org.apache.uima.jcas.JCas;
import org.bson.Document;
import org.hucompute.textimager.uima.type.Sentiment;
import de.tudarmstadt.ukp.dkpro.core.api.ner.type.NamedEntity;
import de.tudarmstadt.ukp.dkpro.core.api.segmentation.type.Sentence;
import de.tudarmstadt.ukp.dkpro.core.api.segmentation.type.Token;
import de.tudarmstadt.ukp.dkpro.core.api.syntax.type.dependency.Dependency;
import org.apache.uima.jcas.tcas.Annotation;
import org.hucompute.textimager.uima.type.category.CategoryCoveredTagged;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * NLPSpeech
 */
public class NLPSpeech {
    /**
     * Analysiert und speichert NLP-Daten aus den Videos des Tagesordnungspunkts 16 der Sitzung 207 in einer MongoDB-Datenbank
     * @param nlpController
     * @param redeFactory
     * @param mongoDBHandler
     * @throws Exception
     */
    public void nlpSpeech(NLPController nlpController, RedeFactory redeFactory, MongoDBHandler mongoDBHandler) throws Exception {

        nlpController = new NLPController();

        List<Rede> redeNLP = new ArrayList<>();
        List<String> targetIds = Arrays.asList("ID2020717300", "ID2020717400" , "ID2020717500",  "ID2020717600", "ID2020717700", "ID2020717800");
        for (Rede rede : redeFactory.getRedeList()) {
            for (String targetId : targetIds) {
                if (rede.getRedeID().equals(targetId)) {
                    redeNLP.add(rede);
                }
            }
        }

        for (Rede rede : redeNLP) {
            JCas jcas = nlpController.toJCas(rede.getRede());
            nlpController.processJCas(jcas);
            nlpAnalyse(jcas, nlpController, rede.getRedeID(), mongoDBHandler);
        }
    }

    /**
     * nlpAnalyse verarbeitet eine Rede (JCas) extrahiert NLP-Daten (Named Entities,  Tokens, POS, Sätze, Abhängigkeitenn, Sentiment, Topics) und speicchert sie in MongoDB.
     * @param jCas
     * @param nlpController
     * @param redeID
     * @param mongoDBHandler
     * @throws Exception
     */
    public void nlpAnalyse(JCas jCas,NLPController nlpController, String redeID, MongoDBHandler mongoDBHandler) throws Exception {

        List<Document> namedEntities1 = getNamedEntities(jCas);
        Document update1 = new Document("$set", new Document("named_entities", namedEntities1));
        mongoDBHandler.getCollection("speeches").updateOne(new Document("_id", redeID), update1);

        List<Document> tokens1 = getTokens(jCas);
        Document updateToken1 = new Document("$set", new Document("tokens", tokens1));
        mongoDBHandler.getCollection("speeches").updateOne(new Document("_id", redeID), updateToken1);

        List<Document> pos1 = getpos(jCas);
        Document updatePos1 = new Document("$set", new Document("POS", pos1));
        mongoDBHandler.getCollection("speeches").updateOne(new Document("_id", redeID), updatePos1);

        List<Document> sentences1 = getSentences(jCas,nlpController);
        Document updateSentence1 = new Document("$set", new Document("sentences", sentences1));
        mongoDBHandler.getCollection("speeches").updateOne(new Document("_id", redeID), updateSentence1);


        List<Document> dependencies1 = getDependencies(jCas);
        Document dep1 = new Document("$set", new Document("Dependencies", dependencies1));
        mongoDBHandler.getCollection("speeches").updateOne(new Document("_id", redeID), dep1);


        Sentiment sentiment1 = getSentiment(jCas).get(0);
        mongoDBHandler.getCollection("speeches").updateOne(new Document("_id", redeID), new Document("$set", new Document("sentimentSpeech", String.valueOf(sentiment1.getSentiment()))));


        List<Document> topics1 = getTopics(jCas);
        Document updateTopic1 = new Document("$set", new Document("topics", topics1));
        mongoDBHandler.getCollection("speeches").updateOne(new Document("_id", redeID), updateTopic1);

    }


    /**
     * Gibt die NamedEntities zurück
     * @param jCas
     * @return
     */
    public List<Document> getNamedEntities(JCas jCas) {
        List<Document> namedEntities = new ArrayList<>();
        for (NamedEntity namedEntity : JCasUtil.select(jCas, NamedEntity.class)) {
            String entityText = jCas.getDocumentText().substring(namedEntity.getBegin(), namedEntity.getEnd());
            String entityType = namedEntity.getValue();
            namedEntities.add(new Document("entity", entityText).append("type", entityType));
        }
        return namedEntities;
    }



    /**
     * Gibt die Tokens zurück
     * @param jCas
     * @return
     */
    public List<Document> getTokens(JCas jCas) {
        List<Document> tokens = new ArrayList<>();
        for (Token token : JCasUtil.select(jCas, Token.class)) {
            String tokenText = token.getLemmaValue();
            tokens.add(new Document("token", tokenText));
        }
        return tokens;
    }

    /**
     * Gibt POS zurück
     * @param jCas
     * @return
     */
    public List<Document> getpos(JCas jCas) {
        List<Document> tokens = new ArrayList<>();
        for (Token token : JCasUtil.select(jCas, Token.class)) {
            String tokenText = token.getLemmaValue();
            String tokenType = token.getPos().getCoarseValue();
            tokens.add(new Document("token", tokenText).append("type", tokenType));
        }
        return tokens;
    }

    /**
     * Gibt die Sätze zurück
     * @param jCas
     * @param nlpController
     * @return
     */
    public List<Document> getSentences(JCas jCas, NLPController nlpController) {
        List<Document> sentences = new ArrayList<>();
        for (Sentence sentence : JCasUtil.select(jCas, Sentence.class)) {
            String sentenceText = jCas.getDocumentText().substring(sentence.getBegin(), sentence.getEnd());
            //sentences.add(new Document("sentence", sentenceText));
            JCas jCasSentence = nlpController.toJCas(sentenceText);
            nlpController.processJCas(jCasSentence);
            for (Sentiment sentiment : JCasUtil.select(jCasSentence, Sentiment.class)) {
                sentences.add(new Document("sentence", sentenceText).append("sentiment", sentiment.getSentiment()));
            }
        }
        return sentences;
    }


    /**
     * Gibt die Dependencies zurück
     * @param jCas
     * @return
     */
    public List<Document> getDependencies(JCas jCas) {
        List<Document> dependencies = new ArrayList<>();
        for (Dependency dep : JCasUtil.select(jCas, Dependency.class)) {
            String dependent = dep.getDependent().getCoveredText();
            String head = dep.getGovernor() != null ? dep.getGovernor().getCoveredText() : "";
            String relation = dep.getDependencyType();
            dependencies.add(new Document("dependent", dependent)
                    .append("relation", relation)
                    .append("head", head));
        }
        return dependencies;
    }


    /**
     * Gibt das sentiment zurück
     * @param jCas
     * @return
     */
    public List<Sentiment> getSentiment(JCas jCas) {
        List<Sentiment> sentiments = new ArrayList<>();
        for (Sentiment sentiment : JCasUtil.select(jCas, Sentiment.class)) {
            sentiments.add(sentiment);
        }
        return sentiments;
    }

    /**
     * Gibt die Topics zurueck
     * @param jCas
     * @return
     */

    public List<Document> getTopics(JCas jCas) {
        List<Document> topics = new ArrayList<>();
        for (CategoryCoveredTagged topic : JCasUtil.select(jCas, CategoryCoveredTagged.class)){
            String topicText = topic.getValue();
            double score = topic.getScore();
            int begin = topic.getBegin();
            int end = topic.getEnd();
            String coveredText = jCas.getDocumentText().substring(begin, end);
            topics.add(new Document("topic", topicText)
                    .append("score", score)
                    .append("coveredText", coveredText)
                    .append("begin", begin)
                    .append("end", end));
        }
        return topics;

    }
}


