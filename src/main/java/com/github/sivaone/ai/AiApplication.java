package com.github.sivaone.ai;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.http.client.jdk.JdkHttpClient;
import dev.langchain4j.http.client.jdk.JdkHttpClientBuilder;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiChatModelName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;

public class AiApplication {

    static Logger logger = LoggerFactory.getLogger(AiApplication.class);

    public static void main(String[] args) {
//        chatCompletion();
//        chatCompletionWithMessage();
//        SimplePromptTemplate.studentTemplate();
        SimpleChatMemory.chatMemoryExample();
    }

    static void chatCompletion() {
        ChatModel chatModel = getChatModel();

        var response = chatModel.chat("What is the largest lake in USA?");
        logger.info(response);

        UserMessage userMessage = UserMessage.from("What is the capital city of Illinois?");
        ChatResponse answer = chatModel.chat(userMessage);
        logger.info(answer.aiMessage().text());
    }

    static void chatCompletionWithMessage() {
        ChatModel chatModel = getChatModel();
        UserMessage userMessage = UserMessage.from("Give details about Java");
        SystemMessage systemMessage = SystemMessage.from("You are an expert in teaching computer science");

        List<ChatMessage> messages = List.of(userMessage, systemMessage);

        ChatResponse answer = chatModel.chat(messages);
        logger.info(answer.aiMessage().text());
    }

    private static ChatModel getChatModel() {
        // Grok
        ChatModel chatModel = OpenAiChatModel.builder()
                .apiKey(System.getenv("AI_API_KEY"))
                .baseUrl("https://api.groq.com/openai/v1")
                .modelName("openai/gpt-oss-20b")
                // .modelName(OpenAiChatModelName.GPT_5_MINI)
                .temperature(0.3) // 0.0 to 2.0 for OpenAI
                .timeout(Duration.ofSeconds(60))
                .maxTokens(512)
                .build();
        logger.info("Model provider: {}", chatModel.provider().toString());
        return chatModel;
    }

    private static ChatModel getLocalChatModel() {
        // Local
        HttpClient.Builder httpClientBuilder = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1); // LM Studio doesn't support HTTP/2 which is default in langchain4j

        JdkHttpClientBuilder jdkHttpClientBuilder = JdkHttpClient.builder()
                .httpClientBuilder(httpClientBuilder);

        ChatModel chatModel = OpenAiChatModel.builder()
                .httpClientBuilder(jdkHttpClientBuilder)
                .apiKey("lm-studio")
                .baseUrl("http://127.0.0.1:1234/v1")
                .modelName("qwen3-4b-instruct-2507")
                .build();
        return chatModel;
    }


}
