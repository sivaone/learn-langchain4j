package com.github.sivaone.ai;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.github.sivaone.ai.ChatModels.*;

public class SimpleChatCompletion {

    static Logger logger = LoggerFactory.getLogger(SimpleChatCompletion.class);

    public static void main(String[] args) {
        chatCompletion();
    }

    static void chatCompletion() {
        ChatModel chatModel = getLocalChatModel();
        // ChatModel chatModel = getCloudChatModel();
        UserMessage userMessage = UserMessage.from("What is the capital city of Illinois?");
        ChatResponse answer = chatModel.chat(userMessage);
        logger.info(answer.aiMessage().text());
    }

}
