package com.github.sivaone.ai;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

import static com.github.sivaone.ai.ChatModels.getLocalChatModel;

public class ChatCompletionWithMemory {

    static Logger logger = LoggerFactory.getLogger(ChatCompletionWithMemory.class);

    public static void main(String[] args) {
        chat();
    }

    public static void chat() {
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

}
