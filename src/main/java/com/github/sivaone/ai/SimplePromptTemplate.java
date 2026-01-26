package com.github.sivaone.ai;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Map;

public class SimplePromptTemplate {
    static Logger logger = LoggerFactory.getLogger(SimplePromptTemplate.class);

    public static void studentTemplate() {
        ChatModel chatModel = getChatModel();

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

    private static ChatModel getChatModel() {
        ChatModel chatModel = OpenAiChatModel.builder()
                .apiKey(System.getenv("AI_API_KEY"))
                .baseUrl("https://api.groq.com/openai/v1")
                .modelName("qwen/qwen3-32b")
                // .modelName(OpenAiChatModelName.GPT_5_MINI)
                .temperature(0.3) // 0.0 to 2.0 for OpenAI
                .timeout(Duration.ofSeconds(60))
                .maxTokens(512)
                .build();
        return chatModel;
    }

}
