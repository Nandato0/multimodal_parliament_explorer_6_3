package nlp;
import org.apache.uima.UIMAException;
import org.apache.uima.fit.factory.JCasFactory;
import org.apache.uima.jcas.JCas;
import org.texttechnologylab.DockerUnifiedUIMAInterface.DUUIComposer;
import org.texttechnologylab.DockerUnifiedUIMAInterface.driver.DUUIDockerDriver;
import org.texttechnologylab.DockerUnifiedUIMAInterface.driver.DUUIRemoteDriver;
import org.texttechnologylab.DockerUnifiedUIMAInterface.lua.DUUILuaContext;
import org.texttechnologylab.DockerUnifiedUIMAInterface.lua.DUUILuaSandbox;
import org.texttechnologylab.DockerUnifiedUIMAInterface.pipeline_storage.sqlite.DUUISqliteStorageBackend;


/**
 * NLPController
 */
public class NLPController {
    public DUUIComposer composer;

    /**
     * NLPController steuert NLP-Prozesse mit Docker
     * @throws Exception
     */
    public NLPController() throws Exception {
        int iWorkers = 1;
        DUUILuaContext ctx = new DUUILuaContext().withJsonLibrary();
        DUUISqliteStorageBackend sqliteStorageBackend = new DUUISqliteStorageBackend("sqlite.db").withConnectionPoolSize(iWorkers);

        ctx.withSandbox(new DUUILuaSandbox().withAllJavaClasses(true));

        composer = new DUUIComposer()
                .withLuaContext(ctx)
                .withWorkers(iWorkers)
                .withStorageBackend(sqliteStorageBackend)
                .withSkipVerification(true);
        DUUIDockerDriver dockerDriver = new DUUIDockerDriver().withTimeout(10000);
        DUUIRemoteDriver remoteDriver = new DUUIRemoteDriver(1000);

        composer.addDriver(dockerDriver, remoteDriver);

        composer.add(
                new DUUIDockerDriver.Component("docker.texttechnologylab.org/textimager-duui-spacy-single-de_core_news_sm:0.1.4")
                        .withScale(iWorkers)
                        .withImageFetching()
        );
        composer.add(
                new DUUIDockerDriver.Component("docker.texttechnologylab.org/duui-vader-sentiment:latest")
                        .withScale(iWorkers)
                        .withImageFetching()
                        .withParameter("selection", "text")
        );

        composer.add(
                new DUUIDockerDriver.Component("docker.texttechnologylab.org/parlbert-topic-german:latest")
                        .withScale(iWorkers)
                        .build()
        );
    }

    /**
     * Verarbeitet ein JCAS-Objekt mit NLP-Diensten
     * @param jcas
     */
    public void processJCas(JCas jcas) {
        try {
            composer.run(jcas, "cas");
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
    /**
     * Konvertiert einen Text in ein JCAS-Objekt.
     * @param text
     * @return
     */
    public JCas toJCas(String text) {
        try {
            JCas jCas = JCasFactory.createJCas();
            jCas.setDocumentText(text);
            jCas.setDocumentLanguage("de");
            return jCas;
        }
        catch (UIMAException e) {
            e.printStackTrace();
            return null;
        }
    }
}