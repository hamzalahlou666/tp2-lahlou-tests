package ma.emsi.lahlou.tp2;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.util.Scanner;

/**
 * RAG 2 : même chose que Test5Rag1 mais avec le PDF du support de cours sur le machine learning,
 * et une conversation avec plusieurs questions (taper "fin" pour arrêter).
 */
public class Test6Rag2 {

  // Assistant conversationnel
  interface Assistant {
    // Prend un message de l'utilisateur et retourne une réponse du LLM.
    String chat(String userMessage);
  }

  public static void main(String[] args) {
    String llmKey = System.getenv("GEMINI_KEY");
    if (llmKey == null) {
      System.out.println("La variable d'environnement GEMINI_KEY n'est pas définie.");
      return;
    }
    // Température basse pour le RAG.
    ChatModel model = GoogleGenAiChatModel.builder()
        .apiKey(llmKey)
        .modelName("gemini-3.5-flash-lite") // gemini-3.5-flash : quota gratuit journalier dépassé
        .temperature(0.3)
        .build();

    // Chargement du PDF, sous la forme d'embeddings, dans une base vectorielle en mémoire.
    // Le fichier est grand : il est découpé en segments et l'embedding de chaque segment est enregistré.
    String nomDocument = "ml.pdf";
    Document document = FileSystemDocumentLoader.loadDocument(nomDocument);
    EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
    // Phase 1 du RAG (ingestion).
    EmbeddingStoreIngestor.ingest(document, embeddingStore);

    // Création de l'assistant conversationnel, avec une mémoire de 10 messages.
    Assistant assistant =
        AiServices.builder(Assistant.class)
            .chatModel(model)
            .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
            .contentRetriever(EmbeddingStoreContentRetriever.from(embeddingStore))
            .build();

    // Phase 2 : conversation.
    conversationAvec(assistant);
  }

  private static void conversationAvec(Assistant assistant) {
    try (Scanner scanner = new Scanner(System.in)) {
      while (true) {
        System.out.println("==================================================");
        System.out.println("Posez votre question : ");
        String question = scanner.nextLine();
        if (question.isBlank()) {
          continue;
        }
        System.out.println("==================================================");
        if ("fin".equalsIgnoreCase(question)) {
          break;
        }
        String reponse = assistant.chat(question);
        System.out.println("Assistant : " + reponse);
        System.out.println("==================================================");
      }
    }
  }
}
