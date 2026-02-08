package com.github.sivaone.ai;

import dev.langchain4j.http.client.jdk.JdkHttpClient;
import dev.langchain4j.http.client.jdk.JdkHttpClientBuilder;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiChatModelName;

import java.net.http.HttpClient;
import java.time.Duration;

public class ChatModels {

    public static ChatModel getCloudChatModel() {
        // Grok
        ChatModel chatModel = OpenAiChatModel.builder()
                .apiKey(System.getenv("GROQ_AI_API_KEY"))
                .baseUrl("https://api.groq.com/openai/v1")
//                .modelName("openai/gpt-oss-20b")
                 .modelName(OpenAiChatModelName.GPT_5_MINI)
                .temperature(0.3) // 0.0 to 2.0 for OpenAI
                .timeout(Duration.ofSeconds(60))
                .maxTokens(512)
                .build();
        SimpleChatCompletion.logger.info("Model provider: {}", chatModel.provider().toString());
        return chatModel;
    }

    public static ChatModel getLocalChatModel() {
        // LM Studio currently doesn't support HTTP/2, which is default in langchain4j. Force HTTP/1.1
        HttpClient.Builder httpClientBuilder = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1);

        JdkHttpClientBuilder jdkHttpClientBuilder = JdkHttpClient.builder()
                .httpClientBuilder(httpClientBuilder);

        ChatModel chatModel = OpenAiChatModel.builder()
                .httpClientBuilder(jdkHttpClientBuilder)
                .apiKey(System.getenv("LOCAL_API_KEY"))
                .baseUrl("http://127.0.0.1:1234/v1")
                //.modelName("qwen3-4b-instruct-2507")
                .modelName("qwen3-4b-2507")
                .build();
        return chatModel;
    }
}
