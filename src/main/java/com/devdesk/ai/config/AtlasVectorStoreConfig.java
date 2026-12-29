
package com.devdesk.ai.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.mongodb.atlas.MongoDBAtlasVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration
public class AtlasVectorStoreConfig {

    @Value("${spring.data.mongodb.uri}")
    private String localMongoUri;

    @Value("${app.mongodb.atlas.uri}")
    private String atlasUri;

    // Local MongoDB connection for tickets
    @Bean
    @Qualifier("localMongoClient")
    public MongoClient localMongoClient() {
        return MongoClients.create(localMongoUri);
    }

    @Bean(name = "mongoTemplate")
    public MongoTemplate mongoTemplate(
            @Qualifier("localMongoClient") MongoClient mongoClient) {
        return new MongoTemplate(mongoClient, "test");
    }

    // Atlas connection for RAG
    @Bean
    @Qualifier("atlasMongoClient")
    public MongoClient atlasMongoClient() {
        return MongoClients.create(atlasUri);
    }

    @Bean
    public MongoTemplate atlasMongoTemplate(
            @Qualifier("atlasMongoClient") MongoClient mongoClient) {
        return new MongoTemplate(mongoClient, "devdesk");
    }

    @Bean
    public VectorStore vectorStore(
            @Qualifier("atlasMongoTemplate") MongoTemplate mongoTemplate,
            EmbeddingModel embeddingModel) {

        return MongoDBAtlasVectorStore.builder(
                        mongoTemplate, embeddingModel)
                .collectionName("knowledge_vectors")
                .vectorIndexName("knowledge_vector_index")
                .initializeSchema(true)
                .build();
    }
    @Bean
    public TokenTextSplitter tokenTextSplitter() {
        return TokenTextSplitter.builder()
                .withChunkSize(800)
                .withMinChunkSizeChars(350)
                .withMinChunkLengthToEmbed(10)
                .withMaxNumChunks(100)
                .withKeepSeparator(true)
                .build();
    }
}
