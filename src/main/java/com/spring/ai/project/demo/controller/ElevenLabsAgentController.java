package com.spring.ai.project.demo.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Bridges the frontend to ElevenLabs Conversational AI.
 * The API key never leaves the backend — the frontend only ever
 * receives a short-lived signed WebSocket URL (valid 15 minutes).
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // tighten this to your actual frontend origin in production
public class ElevenLabsAgentController {

    @Value("${elevenlabs.api-key}")
    private String apiKey;

    @Value("${elevenlabs.agent-id}")
    private String agentId;

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://api.elevenlabs.io")
            .build();

    @GetMapping("/get-signed-url")
    public ResponseEntity<String> getSignedUrl() {
        try {
            String response = restClient.get()
                    .uri("/v1/convai/conversation/get-signed-url?agent_id={agentId}", agentId)
                    .header("xi-api-key", apiKey)
                    .retrieve()
                    .body(String.class);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(response);

        } catch (HttpClientErrorException ex) {
            // Bubbles up ElevenLabs' own error body (e.g. invalid agent_id / api key)
            return ResponseEntity.status(ex.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(ex.getResponseBodyAsString());
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("{\"status\":\"UP\"}");
    }
}
