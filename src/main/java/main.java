
import Rest.UserService;
import Sitzung.CommentFactory;
import Sitzung.RedeFactory;
import Teilnehmer.RednerFactory;
import VideoParser.TopScrapper;
import WhisperX.WhisperX;
import XMLParser.RedenDownlaod;
import database.MongoDBHandler;
import Rest.RestHandler;
import nlp.NLPController;
import nlp.NLPSpeech;
import org.bson.Document;


import java.util.List;
import XMLParser.RedenDownlaod;


/**
 * Die main Klasse zum Ausführen
 * Bei Bedarf der einzelnen Methoden auskommentieren
 */
public class main {
    public static String stammdatencollection = "speaker";
    public static String redencollection = "speeches";
    public static String commentcollection = "comment";
    public static String Picturescollection = "Pictures";

    public static MongoDBHandler mongoDBHandler = new MongoDBHandler();
    public static RednerFactory rednerFactory = new RednerFactory(mongoDBHandler);
    public static RedeFactory redeFactory = new RedeFactory();
    public static CommentFactory commentFactory = new CommentFactory();

    public static RedenDownlaod redenDownlaod = new RedenDownlaod();
    public static NLPController nlpController;
    static {
        try {
            nlpController = new NLPController();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public static UserService userService = new UserService();
    public static NLPSpeech nlpSpeech = new NLPSpeech();
    public static WhisperX whisperX = new WhisperX();





    public static void main(String[] args) throws Exception {

        redenDownlaod.start();

        //XMIParser xmiParser = new XMIParser();
        //xmiParser.parser(mongoDBHandler);

        //Image.extractAndParseAbgeordnetenUrls(mongoDBHandler);

        System.out.println("MongoDB wird eingelesen...");
        List<Document> RednerDB = mongoDBHandler.readAllDocuments(stammdatencollection);
        List<Document> RedenDB = mongoDBHandler.readAllDocuments(redencollection);
        List<Document> videosDocuments = mongoDBHandler.readAllDocuments("videos");

        System.out.println("Listen werden erstellt...");
        rednerFactory.setRednerList(RednerDB);
        redeFactory.setRedeList(RedenDB);


        //Für das downloaden der Videos aus der BundestagsSeite
        TopScrapper topScrapper = new TopScrapper(redeFactory);
        topScrapper.videoFetch(mongoDBHandler);

        //System.out.println("NLP wird geladen...");
        //nlpSpeech.nlpSpeech(nlpController, redeFactory, mongoDBHandler);


        System.out.println("Frontend wird geladen...");
        UserService.setUsers(rednerFactory.getRednerMap());
        RestHandler restHandler = new RestHandler(redeFactory.getRedeList(), redeFactory.getRedeMap(), rednerFactory.getRednerMap(),videosDocuments, mongoDBHandler);
        restHandler.restStarter();



    }




}
