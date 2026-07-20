package com.tnf.commondto.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;

/**
 * Message payload exchanged between the producer and consumer services
 * over Kafka. Shared via the {@code commonDto} library so both sides
 * serialize/deserialize the exact same type.
 *
 * <p>Written as a plain POJO (no Lombok) to keep the shared library free of
 * annotation-processor/JDK-version coupling.
 */
public class MessageDto {

    @NotBlank(message = "Sender cant be empty")
    private String sender;

    @NotBlank(message = "Receiver cant be empty")
    private String receiver;

    @NotBlank(message = "Subject cant be empty")
    private String subject;

    @NotBlank(message = "Message cant be empty")
    private String message;

    private LocalDateTime createdAt;

    public MessageDto() {
    }

    public MessageDto(String sender, String receiver, String subject, String message, LocalDateTime createdAt) {
        this.sender = sender;
        this.receiver = receiver;
        this.subject = subject;
        this.message = message;
        this.createdAt = createdAt;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "MessageDto{" +
                "sender='" + sender + '\'' +
                ", receiver='" + receiver + '\'' +
                ", subject='" + subject + '\'' +
                ", message='" + message + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
