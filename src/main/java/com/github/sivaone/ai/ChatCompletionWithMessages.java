package com.github.sivaone.ai;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static com.github.sivaone.ai.ChatModels.*;

public class ChatCompletionWithMessages {

    static Logger logger = LoggerFactory.getLogger(ChatCompletionWithMessages.class);

    public static void main(String[] args) {
        chat();
    }

    static void chat() {
        ChatModel chatModel = getLocalChatModel();
        UserMessage userMessage = UserMessage.from("What are the advantages of Java?");
        SystemMessage systemMessage = SystemMessage.from("You are an expert in teaching computer science");

        List<ChatMessage> messages = List.of(userMessage, systemMessage);

        ChatResponse answer = chatModel.chat(messages);
        logger.info(answer.aiMessage().text());
    }

}
