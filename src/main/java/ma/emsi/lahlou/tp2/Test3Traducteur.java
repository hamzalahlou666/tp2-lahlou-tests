package ma.emsi.lahlou.tp2;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;

import java.util.Map;

/**
 * Test 3 : un traducteur avec PromptTemplate et Prompt.
 */
public class Test3Traducteur {

    public static void main(String[] args) {
        String cle = System.getenv("GEMINI_KEY");
        if (cle == null) {
            System.out.println("La variable d'environnement GEMINI_KEY n'est pas définie.");
            return;
        }

        ChatModel model = GoogleGenAiChatModel.builder()
                .apiKey(cle)
                .modelName("gemini-3.5-flash-lite") // gemini-3.5-flash : quota gratuit journalier dépassé
                .temperature(0.7)
                .build();

        // Template avec 1 paramètre : le texte à traduire.
        PromptTemplate template1 = PromptTemplate.from("Traduis le texte suivant en anglais : {{texte}}");
        // Avec un seul paramètre, apply(Object) exige une variable nommée "it" :
        // on passe donc par une Map pour garder le nom "texte".
        Prompt prompt1 = template1.apply(Map.of("texte", "Le chat de Pierre dort sur le canapé depuis ce matin."));
        System.out.println("Prompt   : " + prompt1.text());
        System.out.println("Réponse  : " + model.chat(prompt1.text()));
        System.out.println("--------------------------------------------------");

        // Template avec 2 paramètres : la langue et le texte à traduire.
        PromptTemplate template2 = PromptTemplate.from("Traduis le texte suivant en {{langue}} : {{texte}}");
        Prompt prompt2 = template2.apply(Map.of(
                "langue", "espagnol",
                "texte", "Demain, nous irons à Rabat pour visiter la tour Hassan."));
        System.out.println("Prompt   : " + prompt2.text());
        System.out.println("Réponse  : " + model.chat(prompt2.text()));
    }
}
