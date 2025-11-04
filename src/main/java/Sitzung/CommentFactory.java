package Sitzung;

import org.bson.Document;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * CommentFactory
 */
public class CommentFactory {
    private List<Comment> commentList = new ArrayList<Comment>();
    private Map<String, Comment> commentMap = new HashMap<String, Comment>();

    /**
     * Gibt die CommentMap zurück
     * @return
     */
    public Map<String, Comment> getCommentMap() {
        for (Comment comment : commentList) {
            commentMap.put(comment.getId(), comment);
        }
        return commentMap;
    }


    /**
     * Setzt die Commentliste ein
     * @param documentList
     */
    public void setCommentList(List<Document> documentList) {
        for (Document document : documentList) {
            Comment comment = createComment(document);
            commentList.add(comment);
        }
    }

    /**
     * Erstellt Kommentare von der Datenbank
     * @param document
     * @return
     */
    public Comment createComment(Document document) {
        String id = document.getString("_id");
        String speechID = document.getString("speech");
        String text = document.getString("text");
        String speakerID = document.getString("speaker");

        return new Comment(id, speechID, text, speakerID);
    }

    /**
     * Gibt Kommentar zurück
     * @param speechID
     * @return
     */
    public Comment getComment(String speechID) {
        return commentMap.get(speechID);
    }

    /**
     * Gibt die Kommentarenliste zurück
     * @return
     */
    public List<Comment> getCommentList() {
        return commentList;
    }


}
