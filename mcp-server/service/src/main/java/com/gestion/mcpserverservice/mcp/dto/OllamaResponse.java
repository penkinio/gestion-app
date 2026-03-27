package com.gestion.mcpserverservice.mcp.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OllamaResponse {
    private Message message;

    @JsonProperty("done")
    private boolean done;

    @JsonProperty("total_duration")
    private Long totalDuration;

    @JsonProperty("eval_count")
    private Integer evalCount;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Message {
        private String role;
        private String content;
        private String thinking;   // bloc thinking retourné par deepseek-r1 / qwen3
    }
}
