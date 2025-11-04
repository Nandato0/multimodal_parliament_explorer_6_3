package Rest;

import java.text.SimpleDateFormat;
import java.util.*;

import Sitzung.Rede;


import SpeechExport.PDFMaker;
import SpeechExport.SpeechToTex;
import Teilnehmer.Redner;
import XMI.RedenAufbereitung;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import database.MongoDBHandler;
import freemarker.template.Configuration;




import io.javalin.Javalin;


import io.javalin.openapi.plugin.OpenApiPlugin;
import io.javalin.openapi.plugin.redoc.ReDocPlugin;
import io.javalin.openapi.plugin.swagger.SwaggerPlugin;
import io.javalin.rendering.template.JavalinFreemarker;
import org.bson.Document;
import org.bson.types.ObjectId;
import XMI.datenAufbereitung;
import java.io.File;
import static com.mongodb.client.model.Projections.*;
import static io.javalin.apibuilder.ApiBuilder.*;


/**
 * @author Ziad
 * @author Yassine
 * @author Memet
 * RestHandler
 */
public class RestHandler {
    private Map<String, Rede> redeMap;
    private Map<String, Redner> rednerMap;
    //private Map<String, Comment> commentMap;
    private List<Rede> redeList;
    private MongoDBHandler mongoDBHandler;
    private List<Document> videosDocuments;
    private Map<String, Document> videosMap = new HashMap<>();
    private datenAufbereitung datenAufbereitung = new datenAufbereitung();
    private RedenAufbereitung redenAufbereitung = new RedenAufbereitung();


    /**
     * Konstruktor
     * @param redeMap
     * @param rednerMap
    /* @param commentMap
     */
    public RestHandler(List<Rede> redeList,Map<String, Rede> redeMap, Map<String, Redner> rednerMap,List<Document> videosDocuments, /*Map<String Comment> commentMap*/ MongoDBHandler mongoDBHandler) {
        this.redeList = redeList;
        this.redeMap = redeMap;
        this.rednerMap = rednerMap;
        this.videosDocuments = videosDocuments;
        //this.commentMap = commentMap;
        this.mongoDBHandler = mongoDBHandler;
    }

    /**
     * Startet Rest-Routen
     */
    public void restStarter() {
        Configuration cfg = new Configuration(Configuration.VERSION_2_3_23);

        try{
            cfg.setDirectoryForTemplateLoading(new File("templates/"));
        }
        catch (Exception e){
            e.printStackTrace();
        }


        Javalin app = Javalin.create(config ->{
            config.fileRenderer(new JavalinFreemarker(cfg));

            config.registerPlugin(new OpenApiPlugin(pluginConfig -> {
                pluginConfig.withDefinitionConfiguration((version, definition) -> {
                    definition.withOpenApiInfo(info -> info.setTitle("Javalin OpenAPI"));
                });
            }));
            config.registerPlugin(new SwaggerPlugin());
            config.registerPlugin(new ReDocPlugin());
            config.router.apiBuilder(() -> {
                path("User", () -> {
                    get(UserController::getAll);
                    path("{userId}", () -> {
                        get(UserController::getOne);
                    });
                });
            });
        }).start(7777);

        app.get("/", ctx -> {
            ctx.redirect("/menu");
        });


        app.post("/menu", ctx -> {
            String speakerName = ctx.formParam("speakerName");
            String text = ctx.formParam("text");
            List<Redner> redners = new ArrayList<>(rednerMap.values());

            if (speakerName != null && !speakerName.isEmpty()) {
                String speakerNameLowerCase = speakerName.toLowerCase();
                List<Redner> filteredRedners = new ArrayList<>();
                for (Redner redner : rednerMap.values()) {
                    String fullName = (redner.getSurename() + " " + redner.getLastname()).toLowerCase();
                    if (fullName.equals(speakerNameLowerCase)) {
                        System.out.println(redner.getSurename() + " " + redner.getLastname());
                        String rednerID = redner.getRednerID();
                        ctx.redirect("/speaker/" + rednerID);
                        return;
                    } else if (fullName.contains(speakerNameLowerCase)) {
                        filteredRedners.add(redner);
                    }
                }
                redners = filteredRedners;
            }
            List<Rede> redeList = new ArrayList<>();
            if (text != null && !text.isEmpty()) {
                for (Rede rede : redeMap.values()) {
                    if (rede.getRede().contains(text)) {
                        redeList.add(rede);
                    }
                }
            }
            Map<String, Object> model = new HashMap<>();
            model.put("redner", redners);
            model.put("rede", redeList);
            model.put("speakerName", speakerName != null ? speakerName : "");
            model.put("text", text != null ? text : "");
            ctx.render("menu.ftl", model);
        });


        app.get("/menu", ctx -> {
            List<Redner> redners = new ArrayList<>(rednerMap.values());
            Map<String, Object> model = new HashMap<>();
            model.put("redner", redners);
            model.put("rede", new ArrayList<>());
            model.put("speakerName", "");
            model.put("text", "");
            ctx.render("menu.ftl", model);
        });


        app.get("/speaker/{rednerID}", ctx -> {
            String rednerId = ctx.pathParam("rednerID");

            List<Rede> rednerReden = new ArrayList<>();
            List<Document> videosDocuments = new ArrayList<>();

            for (Rede rede : redeMap.values()) {
                if (rede.getRednerID().equals(rednerId)) {
                    rednerReden.add(rede);
                    getVideosMap();
                    Document videoDoc = videosMap.get(rede.getRedeID());
                    if (videoDoc != null && rede.getRedeID().equals(videoDoc.getString("speechId"))) {
                        videosDocuments.add(videoDoc);
                    }
                }
            }

            Redner redner = rednerMap.get(rednerId);

            Map<String, Object> model = new HashMap<>();
            model.put("redner", redner);
            model.put("reden", rednerReden);
            model.put("videos", videosDocuments);
            //model.put("anno", modelAnno);
            /*model.put("comments", comments);*/

            ctx.render("/speaker.ftl", model);
        });

        app.post("/speaker/{rednerID}", ctx -> {
            String rednerID = ctx.pathParam("rednerID");
            String newLink = ctx.formParam("newLink");

            mongoDBHandler.updateOneDoc("Pictures",
                    new Document("_id", new ObjectId(rednerMap.get(rednerID).getPicID())),
                    new Document(rednerID+".0.hq_picture", newLink)
            );
            ctx.redirect("/speaker/" + rednerID);
        });


        // Das ist die Rest route für die NLP Analysen
        app.get("/nlpAnalyse/{redeID}", ctx -> {
            String redeID = ctx.pathParam("redeID").trim();
            MongoCollection<Document> xmiSpeeches = mongoDBHandler.getCollection("XMISpeeches");
            FindIterable<Document> nlpData = xmiSpeeches.find(new Document("_id", redeID));


            String fullText = null;

            String namedEntityJson = "";
            String sentimentDataJson= "";
            String posDataJson = "";
            String topicsDataJson ="";


            Map<String, Object> model = new HashMap<>();

            Rede rede = redeMap.get(redeID);
            String rednerID = rede != null ? rede.getRednerID() : null;
            if (nlpData.first() != null){
                namedEntityJson = datenAufbereitung.namedEntitySunburst(nlpData);
                sentimentDataJson = datenAufbereitung.sentimentRadar(nlpData);
                posDataJson = datenAufbereitung.getPosData(nlpData);
                topicsDataJson = datenAufbereitung.getTopicsData(nlpData);

            }

            if (nlpData.first() != null) {
                fullText = redenAufbereitung.volltextVisualiserung(nlpData);
            }
            else {
                fullText = " </strong>Keine Aufbereitung gefunden" + "<br>" + "${rede.rede}";
            }

            List<Rede> rednerReden = new ArrayList<>();
            for (Rede speech : redeMap.values()) {
                if (speech.getRednerID().equals(rednerID)) {
                    rednerReden.add(speech);
                }
            }
            Redner redner = rednerMap.get(rednerID);

            model.put("redner", redner);
            model.put("redeID", redeID);
            model.put("posDataJson", posDataJson);
            model.put("rednerID", rednerID);
            model.put("namedEntity", namedEntityJson);
            model.put("sentimentJson", sentimentDataJson);
            model.put("topics", topicsDataJson);
            model.put("fullText",fullText);
            model.put("rede", rede);

            ctx.render("/nlpAnalyse.ftl", model);
        });


        //nlp analyse alle Reden
        app.get("/nlpAnalyse/", ctx -> {
            MongoCollection<Document> xmiSpeeches = mongoDBHandler.getCollection("XMISpeeches");
            // //////////////////////////////////////////       /////////////
            FindIterable<Document> nlpDataTest = xmiSpeeches.find().
                    projection(fields(include("named_entities", "sentences","POS","topics"), excludeId())).limit(500).batchSize(250);


            // ////////////////////////////////////////////////////////////////////7
            FindIterable<Document> nlpData = xmiSpeeches.find();

            String namedEntityJson = "";
            String sentimentDataJson= "";
            String posDataJson = "";
            String topicsDataJson ="";

            Map<String, Object> model = new HashMap<>();

            if (nlpData != null){
                namedEntityJson = datenAufbereitung.namedEntitySunburst(nlpDataTest);
                sentimentDataJson = datenAufbereitung.sentimentRadar(nlpDataTest);
                posDataJson = datenAufbereitung.getPosData(nlpDataTest);

                topicsDataJson = datenAufbereitung.getTopicsData(nlpDataTest);
                System.out.println("topicsData verarbeietet");
            }



            model.put("reden", nlpData);
            model.put("posDataJson", posDataJson);
            model.put("namedEntity", namedEntityJson);
            model.put("sentimentJson", sentimentDataJson);
            model.put("topics", topicsDataJson);

            ctx.render("analyseNlpAll.ftl", model);


        });
        // filter funktion für die Visualierungen Topics datum und partei
        app.post("/nlpAnalyse/", ctx -> {
            String startDate = ctx.formParam("startDate");
            String endDate = ctx.formParam("endDate");
            String party = ctx.formParam("party");
            String topics = ctx.formParam("topics");
            SimpleDateFormat format = new SimpleDateFormat("yyyy-mm-dd");
            Document filter = new Document();


            if(!startDate.isEmpty() && !endDate.isEmpty() && party.isEmpty()){
                Date start = format.parse(startDate);
                Date end = format.parse(endDate);
                filter = new Document("$expr", new Document("$and", Arrays.asList(
                        new Document("$gte", Arrays.asList(
                                new Document("$dateFromString", new Document("dateString", "$Datum")
                                        .append("format", "%d.%m.%Y")),
                                start
                        )),
                        new Document("$lte", Arrays.asList(
                                new Document("$dateFromString", new Document("dateString", "$Datum")
                                        .append("format", "%d.%m.%Y")),
                                end
                        ))
                )));
            }
            else if(!startDate.isEmpty() &&  !endDate.isEmpty() &&  !party.isEmpty()){
                Date start = format.parse(startDate);
                Date end = format.parse(endDate);
                filter = new Document("$expr", new Document("$and", Arrays.asList( // uhrzeit aus datenbank umwandeln
                        new Document("$gte", Arrays.asList(
                                new Document("$dateFromString", new Document("dateString", "$Datum")
                                        .append("format", "%d.%m.%Y")),
                                start
                        )),
                        new Document("$lte", Arrays.asList(
                                new Document("$dateFromString", new Document("dateString", "$Datum")
                                        .append("format", "%d.%m.%Y")),
                                end
                        )),
                        new Document("Partei", party)
                )));
            } else if ( startDate.isEmpty() && endDate.isEmpty() && !party.isEmpty() && topics.isEmpty()) {
                filter = new Document("Partei", party);

            } else if (startDate.isEmpty() && endDate.isEmpty() && party.isEmpty() && !topics.isEmpty()) {
                List<Document> highestTopic = new ArrayList<>();
                for (int i = 0; i < 2500; i += 21) {
                    highestTopic.add(new Document("topics." + i + ".topic", topics));
                }
                filter  = new Document("$or", highestTopic);
            }
            else if (startDate.isEmpty() && endDate.isEmpty() && !party.isEmpty() && !topics.isEmpty()) {
                List<Document> highestTopic = new ArrayList<>();
                for (int i = 0; i < 2500; i += 21) {
                    highestTopic.add(new Document("topics." + i + ".topic", topics));}
                filter = new Document("$and", Arrays.asList(
                        new Document("Partei", party),
                        new Document("$or", highestTopic)
                ));
            }


            MongoCollection xmiSpeeches = mongoDBHandler.getCollection("XMISpeeches");
            FindIterable<Document> nlpData = xmiSpeeches.find(filter).
                    projection(fields(include("named_entities", "sentences","POS","topics"), excludeId())).limit(500).batchSize(250);

            String namedEntityJson = "";
            String sentimentDataJson= "";
            String posDataJson = "";
            String topicsDataJson ="";

            Map<String, Object> model = new HashMap<>();

            if (nlpData != null){
                namedEntityJson = datenAufbereitung.namedEntitySunburst(nlpData);
                sentimentDataJson = datenAufbereitung.sentimentRadar(nlpData);
                posDataJson = datenAufbereitung.getPosData(nlpData);
                topicsDataJson = datenAufbereitung.getTopicsData(nlpData);
            }


            model.put("reden", nlpData);
            model.put("posDataJson", posDataJson);
            model.put("namedEntity", namedEntityJson);
            model.put("sentimentJson", sentimentDataJson);
            model.put("topics", topicsDataJson);

            ctx.render("analyseNlpAll.ftl", model);
        });

        // nlp analyse für alle reden eines Redners
        app.get("/nlpAnalyse/redner/{rednerID}", ctx -> {
            String rednerID = ctx.pathParam("rednerID").trim();

            MongoCollection<Document> xmiSpeeches = mongoDBHandler.getCollection("XMISpeeches");
            FindIterable<Document> nlpData = xmiSpeeches.find(new Document("speaker", rednerID));



            String namedEntityJson = "";
            String sentimentDataJson= "";
            String posDataJson = "";
            String topicsDataJson ="";


            Map<String, Object> model = new HashMap<>();



            if (nlpData != null){
                namedEntityJson = datenAufbereitung.namedEntitySunburst(nlpData);
                sentimentDataJson = datenAufbereitung.sentimentRadar(nlpData);
                posDataJson = datenAufbereitung.getPosData(nlpData);
                topicsDataJson = datenAufbereitung.getTopicsData(nlpData);
            }

            String fullText = "";


            Redner redner = rednerMap.get(rednerID);

            model.put("reden", nlpData);
            model.put("redner", redner);
            model.put("posDataJson", posDataJson);
            model.put("rednerID", rednerID);
            model.put("namedEntity", namedEntityJson);
            model.put("sentimentJson", sentimentDataJson);
            model.put("topics", topicsDataJson);
            model.put("fullText", fullText);

            ctx.render("/nlpAnalyse.ftl", model);

        });

        app.get("/export/pdf/{speakerId}", ctx -> {
            String rednerID = ctx.pathParam("speakerId").trim();

            rednerID = rednerID.replaceAll("\\D", "");

            MongoCollection<Document> xmiSpeeches = mongoDBHandler.getCollection("XMISpeeches");
            FindIterable<Document> redeData = xmiSpeeches.find(new Document("speaker", rednerID));

            MongoCollection<Document> speakerCollection = mongoDBHandler.getCollection("speaker");
            FindIterable<Document> speakerData = speakerCollection.find(new Document("_id", rednerID));

            MongoCollection<Document> pictureCollection = mongoDBHandler.getCollection("Pictures");


            String latexStructure = SpeechToTex.toTex(redeData, speakerData, pictureCollection);

            byte[] pdfBytes = PDFMaker.generatePdf(latexStructure);

            ctx.contentType("application/pdf");
            ctx.result(pdfBytes);
        });
    }

    /**
     * Gibt Video Map zurück
     * @return
     */
    public Map<String, Document> getVideosMap() {
        for (Document doc : videosDocuments) {
            videosMap.put(doc.getString("speechId"), doc);
        }
        return videosMap;
    }

}