package com.devdesk.ai.service.knowledge;

import com.devdesk.ai.dto.CreateKnowledgeRequest;
import com.devdesk.ai.dto.KnowledgeResponse;
import com.devdesk.ai.dto.KnowledgeSearchResponse;
import com.devdesk.ai.dto.RagResponse;
import com.devdesk.ai.entity.KnowledgeDocument;
import com.devdesk.ai.repository.KnowledgeDocumentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KnowledgeServiceTest {

    @Mock
    private KnowledgeDocumentRepository knowledgeRepository;

    @Mock
    private VectorStore vectorStore;

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private ChatClient chatClient;

    @Mock
    private TokenTextSplitter tokenTextSplitter;

    private KnowledgeService knowledgeService;

    @BeforeEach
    void setUp() {
        when(chatClientBuilder.build()).thenReturn(chatClient);

        knowledgeService = new KnowledgeService(
                knowledgeRepository,
                vectorStore,
                chatClientBuilder,
                tokenTextSplitter
        );
    }

    @Test
    void addKnowledge_shouldSaveDocumentAndStoreChunks() {

        CreateKnowledgeRequest request = new CreateKnowledgeRequest();
        request.setTitle("Spring Boot Errors");
        request.setContent("Check application logs to troubleshoot errors.");
        request.setSource("Technical Notes");

        KnowledgeDocument savedDocument = new KnowledgeDocument();
        savedDocument.setId("knowledge-1");
        savedDocument.setTitle(request.getTitle());
        savedDocument.setContent(request.getContent());
        savedDocument.setSource(request.getSource());

        when(knowledgeRepository.save(any(KnowledgeDocument.class)))
                .thenReturn(savedDocument);

        Document chunk = new Document(
                request.getContent(),
                Map.of("title", request.getTitle())
        );

        when(tokenTextSplitter.split(any(Document.class)))
                .thenReturn(List.of(chunk));

        KnowledgeResponse response =
                knowledgeService.addKnowledge(request);

        assertNotNull(response);
        assertEquals("knowledge-1", response.getId());
        assertEquals("Spring Boot Errors", response.getTitle());

        verify(knowledgeRepository).save(any(KnowledgeDocument.class));
        verify(vectorStore).add(List.of(chunk));
    }

    @Test
    void searchKnowledge_shouldReturnMatchingDocuments() {

        Document document = new Document(
                "Check application logs.",
                Map.of(
                        "title", "Spring Boot Errors",
                        "source", "Technical Notes"
                )
        );

        when(vectorStore.similaritySearch(any(SearchRequest.class)))
                .thenReturn(List.of(document));

        KnowledgeSearchResponse response =
                knowledgeService.searchKnowledge("Spring Boot errors");

        assertNotNull(response);
        assertEquals("Spring Boot errors", response.getQuery());
        assertEquals(1, response.getResults().size());

        verify(vectorStore).similaritySearch(any(SearchRequest.class));
    }

    @Test
    void askQuestion_shouldReturnFallbackWhenNoDocumentsFound() {

        when(vectorStore.similaritySearch(any(SearchRequest.class)))
                .thenReturn(List.of());

        RagResponse response =
                knowledgeService.askQuestion("How do I configure Kubernetes?");

        assertNotNull(response);
        assertTrue(response.getAnswer().contains(
                "couldn't find relevant information"
        ));
        assertTrue(response.getSources().isEmpty());

        verify(vectorStore).similaritySearch(any(SearchRequest.class));
        verifyNoInteractions(chatClient);
    }
}
