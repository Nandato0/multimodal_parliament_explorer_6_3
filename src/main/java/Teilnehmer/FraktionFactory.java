package Teilnehmer;



import java.util.HashMap;
import java.util.Map;

/**
 * FraktionFactory
 */
public class FraktionFactory {
    private Map<String, Fraktion> fraktionMap = new HashMap<>();

    /**
     * Gibt die Fraktion zurück
     * @param name
     * @return
     */
    public Fraktion getFraktion(String name) {
        return fraktionMap.get(name);
    }

    /**
     * Erstellt eine Fraktion mit Name als Key
     * @param name
     * @return
     */
    public Fraktion createFraktion(String name) {
        return fraktionMap.computeIfAbsent(name, key -> new Fraktion(key));  // Nur neue Fraktionen erstellen
    }

    /**
     * Gibt FraktionMap zurück
     * @return
     */
    public Map<String, Fraktion> getFraktionMap() {
        return fraktionMap;
    }


}
