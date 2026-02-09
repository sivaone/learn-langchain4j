package com.github.sivaone.ai.transformers;

import com.github.sivaone.ai.ChatModels;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static dev.langchain4j.data.document.loader.FileSystemDocumentLoader.loadDocuments;

public class SimpleTransformer {

    public static void main(String[] args) {
        transform();
    }

    public static void transform() {
        List<Document> documents = loadDocuments(resourceDirectory(),
                FileSystems.getDefault().getPathMatcher("glob:*.txt"),
                new TextDocumentParser());
        System.out.println("Docs size: " + documents.size());

        int maxSegmentSize = 512;
        int maxOverlapSize = 100;
        DocumentSplitter splitter = new DocumentByParagraphSplitter(maxSegmentSize, maxOverlapSize);

        List<TextSegment> textSegments = documents
                .stream()
                .map(splitter::split)
                .flatMap(List::stream)
                .toList();
        System.out.println("Segments size: " + textSegments.size());

        OpenAiEmbeddingModel embeddingModel = new OpenAiEmbeddingModel.OpenAiEmbeddingModelBuilder()
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .baseUrl("https://api.openai.com/v1")
                .modelName("text-embedding-3-small")
                .build();

        List<Embedding> embeddings = embeddingModel.embedAll(textSegments).content();

        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        embeddingStore.addAll(embeddings, textSegments);

        Embedding embedding = embeddingModel.embed("How much money did microsoft raise?").content();

        EmbeddingSearchRequest embeddingSearchRequest = EmbeddingSearchRequest.builder()
                .maxResults(4)
                .queryEmbedding(embedding)
                .query("How much money did microsoft raise?") // optional, used for hybrid search
                .build();

        List<EmbeddingMatch<TextSegment>> matches = embeddingStore.search(embeddingSearchRequest).matches();
        String matchText = matches.stream()
                .map(EmbeddingMatch::embedded)
                .map(TextSegment::text)
                .collect(Collectors.joining("\n\n"));

        ChatModel chatModel = ChatModels.getLocalChatModel();
        Prompt prompt = PromptTemplate
                .from("Answer using only the context below. \n\nContext: \n {{context}}")
                .apply(Map.of("context", matchText));

        SystemMessage systemMessage = prompt.toSystemMessage();
        UserMessage userMessage = UserMessage.from("How much money did microsoft raise?");
        ChatResponse chatResponse = chatModel.chat(List.of(systemMessage, userMessage));
        System.out.println(chatResponse.aiMessage().text());

    }

    private static Path resourceDirectory() {
        String userDir = System.getProperty("user.dir");
        return Paths.get(userDir, "src/main/resources/articles");
    }
}
