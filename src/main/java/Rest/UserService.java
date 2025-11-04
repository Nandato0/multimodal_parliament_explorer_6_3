package Rest;

import Teilnehmer.Redner;
import Teilnehmer.RednerFactory;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * UserService
 */
public class UserService {
    private static RednerFactory rednerFactory;
    private static Map<String, Redner> users;
    private static AtomicInteger lastId;


    /**
     * Gibt alle Redner in einer Collection zurück
     * @return
     */
    public static Collection<Redner> getAll() {
        return users.values();
    }

    /**
     * findet einen Redner anhand der RednerID
     * @param userId
     * @return
     */
    public static Redner findById(int userId) {
        return users.get(userId);
    }

    /**
     * Setzt einen Redner
     * @param users
     */
    public static void setUsers(Map<String, Redner> users) {
        UserService.users = users;
    }



}