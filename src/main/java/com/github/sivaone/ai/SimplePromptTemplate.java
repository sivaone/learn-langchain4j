package com.github.sivaone.ai;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class SimplePromptTemplate {
    static Logger logger = LoggerFactory.getLogger(SimplePromptTemplate.class);

    public static void main(String[] args) {
        studentTemplate();
    }

    public static void studentTemplate() {
        ChatModel chatModel = ChatModels.getLocalChatModel();

        String myTemplate = "Please explain {{topic}} to a {{student_type}} using a clear, succinct language";
        PromptTemplate promptTemplate = PromptTemplate.from(myTemplate);

        Map<String, Object> variables = Map.of(
                "topic", "baking a sponge cake",
                "student_type", "high school student"
        );
        Prompt prompt = promptTemplate.apply(variables);
        String response = chatModel.chat(prompt.text());
        logger.info(response);
    }

}
