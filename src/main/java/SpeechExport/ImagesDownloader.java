package SpeechExport;


import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;

/**
 * @author Memet
 * Diese Klasse lädt Bilder, die für die Erstellung der PDF von nöten, sind lokal herunter. Man braucht das, weil LaTex nur Lokale Bilder erkennt.
 */

public class ImagesDownloader {
    public static String downloadImage(String imageUrl, String savePath) throws IOException {
        URL url = new URL(imageUrl);

        BufferedImage image = ImageIO.read(url);

        File outputFile = new File(savePath);
        ImageIO.write(image, "jpg", outputFile);

        return savePath;
    }
}