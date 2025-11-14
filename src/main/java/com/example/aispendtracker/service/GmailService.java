package com.example.aispendtracker.service;

import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.ListMessagesResponse;
import com.google.api.services.gmail.model.Message;
import com.google.api.services.gmail.model.MessagePart;
import com.google.api.services.gmail.model.MessagePartBody;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

@Service
public class GmailService {

    private final Gmail gmail;

    public GmailService(Gmail gmail) {
        this.gmail = gmail;
    }

    public List<Message> searchMessages(String query) throws IOException {
        ListMessagesResponse response = gmail.users().messages().list("me").setQ(query).execute();
        List<Message> messages = new ArrayList<>();
        while (response.getMessages() != null) {
            messages.addAll(response.getMessages());
            if (response.getNextPageToken() != null) {
                response = gmail.users().messages().list("me").setQ(query).setPageToken(response.getNextPageToken()).execute();
            } else {
                break;
            }
        }
        return messages;
    }

    public List<InputStream> getAttachmentContent(String messageId, String attachmentId) throws IOException {
        Message message = gmail.users().messages().get("me", messageId).execute();
        List<InputStream> attachments = new ArrayList<>();

        if (message.getPayload() != null && message.getPayload().getParts() != null) {
            for (MessagePart part : message.getPayload().getParts()) {
                if (part.getFilename() != null && !part.getFilename().isEmpty() && Objects.equals(part.getPartId(), attachmentId)) {
                    MessagePartBody body = gmail.users().messages().attachments().get("me", messageId, part.getBody().getAttachmentId()).execute();
                    byte[] fileContent = Base64.getUrlDecoder().decode(body.getData());
                    attachments.add(new ByteArrayInputStream(fileContent));
                }
            }
        }
        return attachments;
    }

    public List<MessagePart> getAttachments(String messageId) throws IOException {
        Message message = gmail.users().messages().get("me", messageId).execute();
        List<MessagePart> attachments = new ArrayList<>();

        if (message.getPayload() != null && message.getPayload().getParts() != null) {
            for (MessagePart part : message.getPayload().getParts()) {
                if (part.getFilename() != null && !part.getFilename().isEmpty() && part.getBody().getAttachmentId() != null) {
                    attachments.add(part);
                }
            }
        }
        return attachments;
    }
}
