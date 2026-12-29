package com.devdesk.ai.service.knowledge;

import com.devdesk.ai.dto.CreateKnowledgeRequest;
import com.devdesk.ai.dto.KnowledgeResponse;
import com.devdesk.ai.dto.KnowledgeSearchResponse;
import com.devdesk.ai.dto.RagResponse;
import com.devdesk.ai.entity.KnowledgeDocument;
import com.devdesk.ai.repository.KnowledgeDocumentRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class KnowledgeService {

    private final KnowledgeDocumentRepository knowledgeRepository;
    private final VectorStore vectorStore;
    private final ChatClient chatClient;
    private final TokenTextSplitter tokenTextSplitter;

    public KnowledgeService(
            KnowledgeDocumentRepository knowledgeRepository,
            VectorStore vectorStore,
            ChatClient.Builder chatClientBuilder,
            TokenTextSplitter tokenTextSplitter) {

        this.knowledgeRepository = knowledgeRepository;
        this.vectorStore = vectorStore;
        this.chatClient = chatClientBuilder.build();
        this.tokenTextSplitter = tokenTextSplitter;
    }

    public KnowledgeResponse addKnowledge(CreateKnowledgeRequest request) {

        // Save original knowledge document
        KnowledgeDocument knowledge = new KnowledgeDocument();
        knowledge.setTitle(request.getTitle());
        knowledge.setContent(request.getContent());
        knowledge.setSource(request.getSource());
        knowledge.setCreatedAt(LocalDateTime.now());

        KnowledgeDocument savedKnowledge =
                knowledgeRepository.save(knowledge);

        // Convert content into a Spring AI Document
        Document document = new Document(
                savedKnowledge.getContent(),
                Map.of(
                        "knowledgeId", savedKnowledge.getId(),
                        "title", savedKnowledge.getTitle(),
                        "source", savedKnowledge.getSource() == null
                                ? "Unknown"
                                : savedKnowledge.getSource()
                )
        );

        // Generate embeddings and store them in Atlas
        List<Document> chunks = tokenTextSplitter.split(document);
        vectorStore.add(chunks);

        return mapToResponse(savedKnowledge);
    }

    private KnowledgeResponse mapToResponse(KnowledgeDocument knowledge) {

        KnowledgeResponse response = new KnowledgeResponse();

        response.setId(knowledge.getId());
        response.setTitle(knowledge.getTitle());
        response.setContent(knowledge.getContent());
        response.setSource(knowledge.getSource());
        response.setCreatedAt(knowledge.getCreatedAt());

        return response;
    }

    public KnowledgeSearchResponse searchKnowledge(String query) {

        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(3)
                        .build()
        );

        List<KnowledgeSearchResponse.KnowledgeResult> results =
                documents.stream()
                        .map(document ->
                                new KnowledgeSearchResponse.KnowledgeResult(
                                        document.getText(),
                                        (String) document.getMetadata().get("title"),
                                        (String) document.getMetadata().get("source"),
                                        document.getScore() == null
                                                ? 0.0
                                                : document.getScore()
                                )
                        )
                        .toList();

        return new KnowledgeSearchResponse(query, results);
    }

    public RagResponse askQuestion(String question) {

        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(3)
                        .similarityThreshold(0.65)
                        .build()
        );

        if (documents == null || documents.isEmpty()) {
            return new RagResponse(
                    question,
                    "I couldn't find relevant information in the knowledge base to answer this question.",
                    List.of()
            );
        }

        String context = documents.stream()
                .map(Document::getText)
                .collect(java.util.stream.Collectors.joining("\n\n"));

        String answer = chatClient.prompt()
                .system("""
                    You are DevDesk AI, a technical knowledge assistant.

                    Answer the user's question using only the provided context.
                    If the context does not contain enough information, clearly
                    state that you do not have enough information.

                    Do not invent technical facts.
                    """)
                .user("""
                    Context:
                    %s

                    Question:
                    %s
                    """.formatted(context, question))
                .call()
                .content();

        List<String> sources = documents.stream()
                .map(document ->
                        (String) document.getMetadata().get("title"))
                .distinct()
                .toList();

        return new RagResponse(question, answer, sources);
    }
}
