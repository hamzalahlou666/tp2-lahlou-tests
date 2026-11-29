package ma.emsi.lahlou.tp2;

import dev.langchain4j.service.SystemMessage;

/**
 * Assistant IA pour le test 7. L'implémentation est fournie par AiServices de LangChain4j.
 */
public interface AssistantMeteo {

    @SystemMessage("""
            Tu es un assistant généraliste : tu réponds à toutes les questions de l'utilisateur.
            Pour les questions sur la pluie dans une ville, utilise les outils à ta disposition.
            Si un outil indique qu'une ville n'existe pas, dis-le à l'utilisateur.
            """)
    String chat(String userMessage);
}
