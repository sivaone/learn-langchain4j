package com.github.sivaone.ai;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.http.client.jdk.JdkHttpClient;
import dev.langchain4j.http.client.jdk.JdkHttpClientBuilder;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.http.HttpClient;
import java.util.Scanner;

public class SimpleChatMemory {

    static Logger logger = LoggerFactory.getLogger(SimpleChatMemory.class);

    public static void chatMemoryExample() {
        ChatModel chatModel = getLocalChatModel();
        SystemMessage systemMessage = SystemMessage.from("You are a polite software consultant with deep " +
                "expertise in teaching AI and Machine Learning.");

        ChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(100);
        chatMemory.add(systemMessage);

        Scanner userInput;

        while (true) {
            System.out.print("prompt> ");
            userInput = new Scanner(System.in);
            String userMessage = userInput.nextLine();
            if (userMessage.isBlank()) {
                System.exit(0);
            }

            chatMemory.add(UserMessage.from(userMessage)); // create prompt with user message

            var aiResp = chatModel.chat(chatMemory.messages());
            var respTxt = aiResp.aiMessage().text();
            logger.info(respTxt);

            chatMemory.add(UserMessage.from(respTxt)); // Add response from AI to chat memory
        }
    }

    private static ChatModel getLocalChatModel() {
        // Local
        HttpClient.Builder httpClientBuilder = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1);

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
