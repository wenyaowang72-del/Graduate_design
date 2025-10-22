package com.example.des.models.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

public class Message {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private String action;           // The type of action, like create_user, join_room, send_message
    private Map<String, String> data; // Metadata related to the action, such as username, room name, etc.
    private String text;             // The actual text content of the message, such as chat messages or notifications

    // Constructor
    @JsonCreator
    public Message(@JsonProperty("action") String action, @JsonProperty("data") Map<String, String> data,@JsonProperty("text") String text) {
        this.action = action;
        this.data = data;
        this.text = text;
    }

    // Getters and Setters
    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Map<String, String> getData() {
        return data;
    }

    public void setData(Map<String, String> data) {
        this.data = data;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    // Optional: Override toString() for debugging
    @Override
    public String toString() {
        return "Message{" +
                "action='" + action + '\'' +
                ", data=" + data +
                ", text='" + text + '\'' +
                '}';
    }

    public static Message jsonStrToMessage(String message) throws JsonProcessingException {
        return objectMapper.readValue(message, Message.class);
    }
}
