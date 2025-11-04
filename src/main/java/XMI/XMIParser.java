package XMI;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import database.MongoDBHandler;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * XMI protokoll parser
 * @author ziad
 */
public class XMIParser{
    /**
     * hilsklasse die zum vergleich/fetchen benutz wird
     */
    class Tokeninfo{
        int xmiId;
        int begin;
        int end;

        Tokeninfo(int xmiId, int begin, int end){
            this.xmiId = xmiId;
            this.begin = begin;
            this.end = end;
        }
    }
    /**
     * hilsklasse die zum vergleich/fetchen benutz wird
     * zugriff wird immer wieder benötigt
     */
    class LemmaInfo {
        int begin;
        int end;
        String value;
        int xmiId;

        LemmaInfo(int begin, int end, String value, int xmiId) {
            this.begin = begin;
            this.end = end;
            this.value = value;
            this.xmiId = xmiId;
        }
    }

    /**
     * hauptausführer
     * untertielt alle 21000 protokolle in 250 batches un gibt es weiter
     * @param mongoDBHandler
     */
    public void parser(MongoDBHandler mongoDBHandler) { // führt alles aus
        String folderPath = "src/main/resources/redentest";

        List<String> xmiFiles = listXMIFiles(folderPath);

        int batchSize = 250;

        for (int i = 0; i < xmiFiles.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, xmiFiles.size());
            List<String> batchFiles = xmiFiles.subList(i, endIndex);

            parseAndProcessXMIFiles(batchFiles, mongoDBHandler);
        }
    }

    /**
     * verwndelt den folderpath in ein liste
     * @param folderPath
     * @return List<Strings>
     */
    private static List<String> listXMIFiles(String folderPath) {// macht alle Xmi dateien in eine liste
        List<String> xmiFiles = new ArrayList<>();

        File folder = new File(folderPath);
        File[] files = folder.listFiles();

        if (files != null) {
            for (File file : files) {
                xmiFiles.add(file.getAbsolutePath());
            }
        }

        return xmiFiles;
    }

    /**
     * wandelt die files in dokuemnte um übergibt ein speechdocument
     * fügt das speechdocument (250 stück) in die datenbank ein
     * @param batchFiles
     * @param mongoDBHandler
     */
    private void parseAndProcessXMIFiles(List<String> batchFiles, MongoDBHandler mongoDBHandler) {// nimmt immer 250 dateien und vearbeitet Sie
        List<org.bson.Document> batchDocuments = new ArrayList<>();
        try {
            for (String filePath : batchFiles) {
                File inputFile = new File(filePath);
                DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
                DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
                Document document = dBuilder.parse(inputFile);
                document.getDocumentElement().normalize();

                org.bson.Document speechDocument = processXMIFile(document, mongoDBHandler);
                document = null;

                //System.gc(); // garbage collector --> speicher //zu viel Speicher verbraucht
                batchDocuments.add(speechDocument);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        mongoDBHandler.getCollection("XMISpeeches").insertMany(batchDocuments); // falls er versucht dokumente einzufügen die bereits drinne sind, stürzt er ab
    }

    /**
     * füllt eine liste mit lemma und Token klassen voll für den schnellen zugriff
     * führt alle einzelnen anno type methoden aus
     * @param document
     * @param mongoDBHandler
     * @return ein dokument --> eine rede
     */
    private  org.bson.Document processXMIFile(Document document, MongoDBHandler mongoDBHandler) {
        org.bson.Document speechDocument = new org.bson.Document();
        Element rootElement = document.getDocumentElement();

        NodeList documentMetaDataList = rootElement.getElementsByTagName("type4:DocumentMetaData");
        //System.out.println(documentMetaDataList);

        for (int i = 0; i < documentMetaDataList.getLength(); i++) {
            Element documentMetaDataElement = (Element) documentMetaDataList.item(i);
            String documentId = documentMetaDataElement.getAttribute("documentId"); // documentid
            speechDocument.append("_id", documentId);
        }

        NodeList DocumentText = rootElement.getElementsByTagName("cas:Sofa");
        Element sofaElement = (Element) DocumentText.item(0);
        String speechText = sofaElement.getAttribute("sofaString");
        speechDocument.append("text", speechText);

        //helper liste für topics zum nachgucken
        NodeList lemmaList = rootElement.getElementsByTagName("type7:Lemma");
        List<LemmaInfo> lemmaListClass = new ArrayList<>();
        for (int i = 0; i < lemmaList.getLength(); i++) {
            Element lemmaElement = (Element) lemmaList.item(i);
            int begin = Integer.parseInt(lemmaElement.getAttribute("begin"));
            int end = Integer.parseInt(lemmaElement.getAttribute("end"));
            String value = lemmaElement.getAttribute("value");
            int xmiID = Integer.parseInt(lemmaElement.getAttribute("xmi:id"));
            lemmaListClass.add(new LemmaInfo(begin, end, value, xmiID));
        }
        NodeList token = rootElement.getElementsByTagName("type7:Token");
        List<Tokeninfo> tokenListClass = new ArrayList<>();
        for (int i = 0; i < token.getLength(); i++) {
            Element tokenElement = (Element) token.item(i);
            int begin = Integer.parseInt(tokenElement.getAttribute("begin"));
            int end = Integer.parseInt(tokenElement.getAttribute("end"));
            int xmiID = Integer.parseInt(tokenElement.getAttribute("xmi:id"));
            tokenListClass.add(new Tokeninfo(xmiID, begin, end));
        }

        namedEntity(speechDocument, rootElement, lemmaListClass);
        tokensAndPOS(speechDocument, rootElement, lemmaListClass);
        sentencesSentiment(speechDocument,rootElement, lemmaListClass);
        dependencies(speechDocument,rootElement, lemmaListClass, tokenListClass);
        topics(speechDocument,rootElement, lemmaListClass);

    return speechDocument;
    }

    /**
     * stellt die Anno der namedEntities zusammen und fügt es dem Speechdocuemnt hinzu
     * @param speechDocument
     * @param rootElement
     * @param lemmaListClass
     */
    private static void namedEntity(org.bson.Document speechDocument, Element rootElement, List<LemmaInfo> lemmaListClass) {
        NodeList namedEntityList = rootElement.getElementsByTagName("type5:NamedEntity");

        List<org.bson.Document> namedEntitiesArray = new ArrayList<>();

        for (int i = 0; i < namedEntityList.getLength(); i++) {
            Element entityElement = (Element) namedEntityList.item(i);

            int begin = Integer.parseInt(entityElement.getAttribute("begin"));
            int end = Integer.parseInt(entityElement.getAttribute("end"));
            String entityType = entityElement.getAttribute("value");

            StringBuilder combinedLemma = new StringBuilder();

            for (LemmaInfo lemma : lemmaListClass) {
                if (lemma.begin >= begin && lemma.end <= end) {
                    combinedLemma.append(lemma.value).append(" ");
                }
            }


            String entityText = combinedLemma.toString().trim();

            org.bson.Document entityDoc = new org.bson.Document();
            entityDoc.append("entity", entityText);
            entityDoc.append("type", entityType);
            entityDoc.append("begin",begin);
            entityDoc.append("end",end);

            namedEntitiesArray.add(entityDoc);
        }

        speechDocument.append("named_entities", namedEntitiesArray);
    }

    /**
     * stellt die Anno der token und POS zusammen und fügt es dem Speechdocuemnt hinzu
     * @param speechDocument
     * @param rootElement
     * @param lemmaListClass
     */
    public static void tokensAndPOS(org.bson.Document speechDocument, Element rootElement, List<LemmaInfo> lemmaListClass){
        NodeList POSvalue = rootElement.getElementsByTagName("pos:POS");

        List<org.bson.Document> POSArray = new ArrayList<>();
        List<org.bson.Document> tokenArray = new ArrayList<>();

        for (LemmaInfo lemma : lemmaListClass) {
            org.bson.Document tokenDoc = new org.bson.Document();
            tokenDoc.append("token", lemma.value);
            tokenArray.add(tokenDoc);
        }
        for (int i = 0; i < POSvalue.getLength(); i++){ // hier kann man auch die vorderen teile immer abschneiden nach durchlauf
            Element pos = (Element) POSvalue.item(i);
            int posBegin = Integer.parseInt(pos.getAttribute("begin"));
            int posEnd = Integer.parseInt(pos.getAttribute("end"));
            String POS = pos.getAttribute("coarseValue");
            for(LemmaInfo lemma: lemmaListClass){
                if (lemma.begin == posBegin && lemma.end == posEnd) {
                    org.bson.Document POSDoc = new org.bson.Document();
                    POSDoc.append("token", lemma.value);
                    POSDoc.append("type", POS);
                    POSDoc.append("begin", posBegin);
                    POSDoc.append("end", posEnd);
                    POSArray.add(POSDoc);
                }
            }
        }

        speechDocument.append("tokens", tokenArray);
        speechDocument.append("POS",POSArray);
    }

    /**
     * stellt die Anno der satz Sentimente zusammen und fügt es dem Speechdocuemnt hinzu
     * @param speechDocument
     * @param rootElement
     * @param lemmaListClass
     */
    public static void sentencesSentiment(org.bson.Document speechDocument, Element rootElement, List<LemmaInfo> lemmaListClass){
        NodeList sentiment = rootElement.getElementsByTagName("type18:GerVaderSentiment");

        List<org.bson.Document> sentimentArray = new ArrayList<>();
        Boolean first = true;
        for (int i = 0; i < sentiment.getLength(); i++) {
            Element sentimentElement = (Element) sentiment.item(i);
            if (first == true){
                String sentimentFirst = sentimentElement.getAttribute("sentiment");
                speechDocument.append("sentimentSpeech", sentimentFirst);
                first = false;
            }
            else {
                int begin = Integer.parseInt(sentimentElement.getAttribute("begin"));
                int end = Integer.parseInt(sentimentElement.getAttribute("end"));
                String sentimentType = sentimentElement.getAttribute("sentiment");

                StringBuilder combinedLemma = new StringBuilder();

                for (LemmaInfo lemma : lemmaListClass) {
                    if (lemma.begin >= begin && lemma.end <= end) {
                        combinedLemma.append(lemma.value).append(" ");
                    }
                }

                String entityText = combinedLemma.toString().trim();


                org.bson.Document sentimentDoc = new org.bson.Document();
                sentimentDoc.append("sentence", entityText);
                sentimentDoc.append("sentiment", sentimentType);
                sentimentDoc.append("begin", begin);
                sentimentDoc.append("end", end);

                sentimentArray.add(sentimentDoc);
            }

        }
        speechDocument.append("sentences",sentimentArray);

    }

    /**
     * stellt die Anno der topics zusammen und fügt es dem Speechdocuemnt hinzu
     * @param speechDocument
     * @param rootElement
     * @param lemmaListClass
     */
    public void topics(org.bson.Document speechDocument, Element rootElement,List<LemmaInfo> lemmaListClass){
        NodeList topics = rootElement.getElementsByTagName("category:CategoryCoveredTagged");
        NodeList lemmaList = rootElement.getElementsByTagName("type7:Lemma");

        List<org.bson.Document> topicArray = new ArrayList<>();

        for (int i = 0; i < topics.getLength(); i++) {
            Element topicsElement = (Element) topics.item(i);

            int begin = Integer.parseInt(topicsElement.getAttribute("begin"));
            int end = Integer.parseInt(topicsElement.getAttribute("end"));
            String topic = topicsElement.getAttribute("value");
            String score = topicsElement.getAttribute("score");

            StringBuilder combinedLemma = new StringBuilder();

            for (LemmaInfo lemma : lemmaListClass) {
                if (lemma.begin >= begin && lemma.end <= end) {
                    combinedLemma.append(lemma.value).append(" ");
                }
            }

            String entityText = combinedLemma.toString().trim();

            org.bson.Document entityDoc = new org.bson.Document();
            entityDoc.append("topic", topic);
            entityDoc.append("score",score);
            entityDoc.append("coveredText", entityText);
            entityDoc.append("begin", begin);
            entityDoc.append("end", end);

            topicArray.add(entityDoc);
        }
        speechDocument.append("topics", topicArray);
    }

    /**
     * stellt die Anno der dependencies zusammen und fügt es dem Speechdocuemnt hinzu
     * @param speechDocument
     * @param rootElement
     * @param lemmaListClass
     * @param tokenListClass
     */
    public static void dependencies(org.bson.Document speechDocument, Element rootElement, List<LemmaInfo> lemmaListClass, List<Tokeninfo> tokenListClass){
        NodeList dependency = rootElement.getElementsByTagName("dependency:Dependency");

        List<org.bson.Document> dependencyArray = new ArrayList<>();
        for (int i = 0; i < dependency.getLength(); i++) {
            org.bson.Document entityDoc = new org.bson.Document();
            Element dependencyElement = (Element) dependency.item(i);

            String relation = dependencyElement.getAttribute("DependencyType");
            //int dependent = Integer.parseInt(dependencyElement.getAttribute("Dependent"));
            int begin = Integer.parseInt(dependencyElement.getAttribute("begin"));
            int end = Integer.parseInt(dependencyElement.getAttribute("end"));
            int head = Integer.parseInt(dependencyElement.getAttribute("Governor"));

            for (LemmaInfo lemma : lemmaListClass) {
                if (lemma.begin == begin && lemma.end == end) {
                    entityDoc.append("dependent", lemma.value);
                }
            }
            entityDoc.append("relation", relation);
            for (Tokeninfo token: tokenListClass){
                if(token.xmiId == head){
                    for(LemmaInfo lemma :lemmaListClass){
                        if(lemma.begin == token.begin && lemma.end == token.end){
                            entityDoc.append("head", lemma.value);
                        }
                    }

                }
            }

            dependencyArray.add(entityDoc);

        }
        speechDocument.append("Dependencies",dependencyArray);
    }

}
