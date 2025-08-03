package com.spring_ai.chatApi.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ai.OpenAIClient;
import org.springframework.ai.model.CompletionRequest;

@Service
public class AIService {

    @Autowired
    private OpenAIClient openAIClient;

    public String generateText(String prompt) {
        // Create a request object for the AI model
        CompletionRequest request = new CompletionRequest();
        request.setPrompt(prompt);
        request.setMaxTokens(100); // Limit the response to 100 tokens

        // Call the OpenAI model and return the result
        return openAIClient.createCompletion(request).getChoices().get(0).getText();
    }
}