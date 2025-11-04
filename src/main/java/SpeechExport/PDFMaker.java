package SpeechExport;



import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * @author Memet
 * In dieser Klasse wird der genrierte LaTex Code als eine tex datei im ressource ordner temporär zusammengefasst um diese dann als ein PDF zu komplieren und
 * dann als byte Array zurückzugeben.
 */

public class PDFMaker {

    public static byte[] generatePdf(String latexStructure) throws IOException, InterruptedException {
        String tempTex = "src/main/resources/temp";

        Files.createDirectories(Paths.get(tempTex));

        String texFilePath = tempTex + "/rede.tex";
        try (FileOutputStream fos = new FileOutputStream(texFilePath)) {
            fos.write(latexStructure.getBytes());
        }

        ProcessBuilder pb = new ProcessBuilder("pdflatex", "-interaction=nonstopmode", "-output-directory=" + tempTex, texFilePath);
        Process process = pb.start();
        process.waitFor();


        String pdfFilePath = tempTex + "/rede.pdf";
        if (!Files.exists(Paths.get(pdfFilePath))) {
            throw new IOException("PDF nicht erstellt");
        }

        byte[] pdfBytes = Files.readAllBytes(Paths.get(pdfFilePath));


        return pdfBytes;
    }
}
