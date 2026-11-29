package ma.emsi.lahlou.tp2;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
// Depuis l'ajout de easy-rag (test 5), la dépendance bge-small-en-v15 est en commentaire dans pom.xml.
// On utilise la version "quantized" du même modèle, fournie par easy-rag.
// import dev.langchain4j.model.embedding.onnx.bgesmallenv15.BgeSmallEnV15EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.bgesmallenv15q.BgeSmallEnV15QuantizedEmbeddingModel;
import dev.langchain4j.model.google.genai.GoogleGenAiEmbeddingModel;
import dev.langchain4j.store.embedding.CosineSimilarity;

import java.time.Duration;

/**
 * Test 4 : similarité entre 2 phrases (cosinus des embeddings).
 * Compare un modèle d'embeddings intégré à LangChain4j (entraîné sur de l'anglais)
 * et un modèle externe de Google (multilingue).
 */
public class Test4Embeddings {

    private static final String[][] COUPLES = {
            // 1. Même sens
            {"Le chat dort sur le canapé.", "Le félin fait la sieste sur le sofa."},
            // 2. Sens opposés
            {"J'adore ce film, il est excellent.", "Je déteste ce film, il est nul."},
            // 3. Sujets sans rapport
            {"La capitale du Maroc est Rabat.", "Il faut changer l'huile du moteur tous les 10 000 km."},
            // 4. Même sens, langues différentes
            {"Il pleut beaucoup aujourd'hui.", "It is raining a lot today."},
            // 5. Même sujet, informations différentes
            {"Java est un langage de programmation orienté objet.", "Python est un langage de programmation interprété."},
            // 6. Mêmes mots, sens différent
            {"Le chien a mordu l'homme.", "L'homme a mordu le chien."}
    };

    public static void main(String[] args) {
        // Modèle intégré : ne coûte aucun token mais adapté surtout à l'anglais.
        // EmbeddingModel modeleIntegre = new BgeSmallEnV15EmbeddingModel();
        EmbeddingModel modeleIntegre = new BgeSmallEnV15QuantizedEmbeddingModel();
        System.out.println("===== Modèle intégré BgeSmallEnV15 =====");
        afficherSimilarites(modeleIntegre);

        String cle = System.getenv("GEMINI_KEY");
        if (cle == null) {
            System.out.println("La variable d'environnement GEMINI_KEY n'est pas définie.");
            return;
        }
        // Modèle externe de Google.
        EmbeddingModel modeleGoogle = GoogleGenAiEmbeddingModel.builder()
                .apiKey(cle)
                .modelName("gemini-embedding-001")
                .taskType(GoogleGenAiEmbeddingModel.TaskTypeEnum.SEMANTIC_SIMILARITY)
                // 100 ms puis 2 s étaient trop courts (TimeoutException) : augmenté à 10 s.
                .timeout(Duration.ofSeconds(10))
                .build();
        System.out.println("===== Modèle externe gemini-embedding-001 =====");
        afficherSimilarites(modeleGoogle);
    }

    private static void afficherSimilarites(EmbeddingModel model) {
        for (String[] couple : COUPLES) {
            Embedding e1 = model.embed(couple[0]).content();
            Embedding e2 = model.embed(couple[1]).content();
            double similarite = CosineSimilarity.between(e1, e2);
            System.out.printf("%.4f  |  %s  /  %s%n", similarite, couple[0], couple[1]);
        }
    }
}
