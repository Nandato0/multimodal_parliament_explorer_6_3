package WhisperX;

import nlp.NLPController;
import org.apache.commons.io.FileUtils;
import org.apache.uima.fit.factory.JCasFactory;
import org.apache.uima.jcas.JCas;
import org.texttechnologylab.DockerUnifiedUIMAInterface.driver.DUUIRemoteDriver;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

/**
 * Nimmt ein path von einer mp4 und transkribiert es
 * @author yassine
 */
public class WhisperX {

    /**
     * Transkribiert ein Video mithilfe der DUUI-Pipeline und gibt den Text zurück.
     * @param nlpController
     * @param path
     * @return
     * @throws Exception
     */
    public String transciptVideo(NLPController nlpController,String path) throws Exception {
        nlpController.composer.resetPipeline();
        URL resourceUrl = getClass().getClassLoader().getResource(path);
        if (resourceUrl == null) {
            throw new FileNotFoundException("Die Datei wurde nicht gefunden");
        }
        File fVideo = new File(resourceUrl.toURI());

        byte[] bFile = FileUtils.readFileToByteArray(fVideo);
        String encodedString = Base64.getEncoder().encodeToString(bFile);
        String pMimeType = Files.probeContentType(Path.of(fVideo.getPath()));

        JCas cas = JCasFactory.createJCas();
        cas.setDocumentText("");
        cas.setDocumentLanguage("de");

        JCas videoCas = cas.createView("video");
        videoCas.setSofaDataString(encodedString, pMimeType);
        videoCas.setDocumentLanguage("de");

        JCas transcriptCas = cas.createView("transcript");
        transcriptCas.setDocumentLanguage("de");

        nlpController.composer.add(
                new DUUIRemoteDriver.Component("http://whisperx.lehre.texttechnologylab.org/")
                        .withScale(1)
                        .withSourceView("video")
                        .withTargetView("transcript")
                        .build()
        );
        nlpController.composer.run(cas, "cas");

        JCas transcriptView = cas.getView("transcript");
        String transcriptSpeech = transcriptView.getView("transcript").getDocumentText();
        //System.out.println(transcriptSpeech);
        return transcriptSpeech;
    }
}
