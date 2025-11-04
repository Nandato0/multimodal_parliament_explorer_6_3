package VideoParser;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * @author Memet
 * Dises Klasse ist dafuer da, die Videos durch die URL-Links in den Ressource Ordner herunterzuladen.
 * Falls die Videos eine Speech Id besitzen bekommen sie die speechId + mp4 als Namen sonst die VideoId + mp4.
 */
public class VideoDownlaoder {
    private static String video_Folder = "src/main/resources/videos/";

    public static void downloadVideo(String videoUrl ,String speechId, String videoId) {
        try{
            File directory = new File(video_Folder);
            if (!directory.exists()) {
                directory.mkdir();
            }

            String fileName = (speechId != null) ? speechId : videoId;
            Path path = Paths.get(video_Folder + fileName + ".mp4");

            URL url = new URL(videoUrl);
            InputStream is = url.openStream();

            Files.copy(is, path, StandardCopyOption.REPLACE_EXISTING);
            is.close();

            System.out.println("Video Downloaded Successfully");
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }
}
