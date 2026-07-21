package com.email.AI_Email_Assistant.service;

import com.email.AI_Email_Assistant.model.dto.EmailRequestDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Service
public class EmailGenerateService {
 private final WebClient webClient;

     @Value("${gemini.api.url}")
    private String  geminiApiUrl;

     @Value("@${gemini.api.key}")
     private String geminiAPikey;

    public EmailGenerateService(WebClient webClient) {
        this.webClient = webClient;
    }

    public String generateEmailReply(EmailRequestDto emailRequestDto){
         String prompt = buildPrompt(emailRequestDto);
         Map<String , Object> requestBody = Map.of(
                 "Contents" , new Object[]{
                    Map.of("parts", new Object[]{
                            Map.of("text" , prompt)
                    })
                 }
         );
    String response = webClient.post()
            .uri(geminiApiUrl + geminiApiKey)
            .header("Content-Type","application/json")
            .retrieve()
            .bodyToMono(String.class)
            .block();

     return  extractResponseContent(response);
     }
     public String extractResponseContent(String response){
        try{
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(response);
            return rootNode.path("")
        }catch (Exception e){
            return  "Errror processing request:  "+ e.getMessage();
        }

    }

     private String buildPrompt(EmailRequestDto emailRequestDto){
         StringBuilder prompt = new StringBuilder();
         prompt.append("Generate a professional email reply for the following email content. Please don't generate a subject line ");
           if(emailRequestDto.getTone()!= null && emailRequestDto.getTone().isEmpty()){
               prompt.append("Use a ").append(emailRequestDto.getTone()).append(" tone.");
           }
           prompt.append("\n Original email: \n ").append(emailRequestDto.getEmailContent());
         return prompt.toString();
     }


}
