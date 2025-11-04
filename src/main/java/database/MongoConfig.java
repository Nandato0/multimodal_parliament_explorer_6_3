package database;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Konfiguriert die AnmeldeDaten für MongoDB
 */
public class MongoConfig extends Properties {

    /**
     * Nimmt ein Filepath und lädt die Datei mit den Zugangsdaten der MongoDB mit der Properties Klasse.
     * Mit den Gettern kann mach auf die einzelnen Properties zugreifen.
     * @param javalinFilepath
     */
    public MongoConfig(String javalinFilepath){
        try (FileInputStream javalinconfig = new FileInputStream(javalinFilepath)){
            this.load(javalinconfig);
        }catch(IOException e ){
            System.out.println(e);
        }
    }


    /**
     * Gibt den Remote Host zurück
     * @return
     */
    public String getRemote_host() {return this.getProperty("remote_host");
    }

    /**
     * Gibt Remote Database zurück
     * @return
     */
    public String getRemote_database(){
        return this.getProperty("remote_database");
    }

    /**
     * Gibt Remote User zurück
     * @return
     */
    public String getRemote_user(){
        return this.getProperty("remote_user");}

    /**
     * Gibt Remote Passwort zurück
     * @return
     */
    public String getRemote_password(){
        return this.getProperty("remote_password");}

    /**
     * Gibt Remote Port zurück
     * @return
     */
    public String getRemote_port(){
        return this.getProperty("remote_port");}

    /**
     * Gibt Die Remote Collection zurück
     * @return
     */
    public String getRemote_collection(){
        return this.getProperty("remote_speeches");}



}
