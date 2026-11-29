package ma.emsi.lahlou.tp2;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.model.output.TokenUsage;

/**
 * Test 2 : coût en tokens d'une requête.
 * La question peut être passée en argument du programme (utilisé aussi au début du test 7).
 */
public class Test2Couts {

    /** Prix en dollars pour 1 million de tokens en entrée (gemini-3.5-flash-lite, au 21/10/2026). */
    private static final double PRIX_MILLION_ENTREE = 0.30;
    /** Prix en dollars pour 1 million de tokens en sortie (gemini-3.5-flash-lite, au 21/10/2026). */
    private static final double PRIX_MILLION_SORTIE = 2.50;

    public static void main(String[] args) {
        String cle = System.getenv("GEMINI_KEY");
        if (cle == null) {
            System.out.println("La variable d'environnement GEMINI_KEY n'est pas définie.");
            return;
        }

        ChatModel model = GoogleGenAiChatModel.builder()
                .apiKey(cle)
                .modelName("gemini-3.5-flash-lite")
                .temperature(0.7)
                .build();

        String question = args.length > 0
                ? String.join(" ", args)
                : "Quelle est la capitale du Maroc ? Réponds en une phrase.";

        // chat(ChatMessage...) retourne un ChatResponse qui contient aussi les métadonnées (tokens utilisés).
        ChatResponse response = model.chat(UserMessage.from(question));

        System.out.println("Question : " + question);
        System.out.println("Réponse  : " + response.aiMessage().text());

        TokenUsage usage = response.tokenUsage();
        int tokensEntree = usage.inputTokenCount();
        int tokensSortie = usage.outputTokenCount();
        System.out.println("Tokens en entrée : " + tokensEntree);
        System.out.println("Tokens en sortie : " + tokensSortie);
        System.out.println("Total tokens     : " + usage.totalTokenCount());

        double cout = tokensEntree * PRIX_MILLION_ENTREE / 1_000_000
                + tokensSortie * PRIX_MILLION_SORTIE / 1_000_000;
        System.out.printf("Coût de la requête : %.8f $%n", cout);
        System.out.printf("Nombre de requêtes similaires pour dépenser 1 $ : %d%n", (long) Math.floor(1 / cout));
    }
}
