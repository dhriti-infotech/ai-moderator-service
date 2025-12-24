package com.dhriti.infotech.model;

public class Draft {
    private String subject;
    private String body;
    private String recipient; // Will be null or empty for draft

    public Draft() {}

    public Draft(String subject, String body) {
        this.subject = subject;
        this.body = body;
        this.recipient = null;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }
}
