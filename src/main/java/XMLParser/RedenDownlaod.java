package XMLParser;

import database.MongoDBHandler;

/**
 * Klasse zum erstellen eines threads zum redenDownload parrallel zur Website
 * @author Ziad El Jomaa
 */
public class RedenDownlaod extends Thread {
    CheckReden checkReden = new CheckReden();
    MongoDBHandler mongoDBHandler = new MongoDBHandler();

    /**
     * Thread führt den Download  aus und wartet dann 6 stunden
     */
    public  void run(){ // checkt alle 6 stunden nach neuen reden auf der Bundestags Webisite
        while(true){
            checkReden.checkMongoDbReden(mongoDBHandler);
            try{
                Thread.sleep(21600000);
            }
            catch(Exception e){
                e.printStackTrace();
            }
        }


    }
}
