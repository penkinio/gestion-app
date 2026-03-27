package com.gestion.mcpserverservice.mcp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class OllamaRequest {
    private String  model;
    private boolean stream;

    @JsonProperty("think")
    private boolean think;

    private List<Message> messages;
    private Options options;

    @Data
    @Builder
    public static class Message {
        private String role;     // system | user | assistant
        private String content;
    }

    @Data
    @Builder
    public static class Options {
        private Integer temperature;

        @JsonProperty("num_predict")
        private Integer numPredict;
    }
}
