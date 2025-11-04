package Teilnehmer;

/**
 * Person
 */
abstract class Person {
    protected String id;
    protected String surename;
    protected String lastname;
    protected String birthdate;
    protected Fraktion fraktion;

    /**
     * PersonInterface
     */
    interface PersonInterface {

        /**
         * Gibt ID zurück
         * @return
         */
        String getRednerID();
        /**
         * Gibt Surename zurück
         * @return
         */
        String getSurename();
        /**
         * Gibt Lastname zurück
         * @return
         */
        String getLastname();
        /**
         * Gibt Birthdate
         * @return
         */
        String getBirthdate();
        /**
         * Gibt Fraktion zurück
         * @return
         */
        Fraktion getFraktion();

        /**
         * Setzt Id ein
         * @param id
         */
        void setRednerID(String RednerID);

        /**
         * Setzt Surename ein
         * @param surename
         */
        void setSurename(String surename);

        /**
         * Setzt Lastname ein
         * @param lastname
         */
        void setLastname(String lastname);

        /**
         * Setzt Birthdate ein
         * @param birthdate
         */
        void setBirthdate(String birthdate);

        /**
         * Setzt Fraktion ein
         * @param fraktion
         */
        void setFraktion(Fraktion fraktion);
    }


}
