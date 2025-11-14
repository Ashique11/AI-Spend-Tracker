package com.example.aispendtracker;

import com.example.aispendtracker.service.GmailService;
import com.google.api.services.gmail.model.Message;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GmailTestRunner implements CommandLineRunner {

    private final GmailService gmailService;

    public GmailTestRunner(GmailService gmailService) {
        this.gmailService = gmailService;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Starting Gmail API test...");

        // Example: Search for messages from a specific sender
        // Replace "your_credit_card_company@example.com" with an actual sender email
        // and "credit card statement" with a relevant subject or keyword.
        String query = "from:your_credit_card_company@example.com subject:\"credit card statement\"";
        List<Message> messages = gmailService.searchMessages(query);

        if (messages.isEmpty()) {
            System.out.println("No messages found matching the query: " + query);
        } else {
            System.out.println("Found " + messages.size() + " messages:");
            for (Message message : messages) {
                System.out.println("  - Message ID: " + message.getId());
                // You can fetch more details about the message if needed
                // Message fullMessage = gmailService.gmail.users().messages().get("me", message.getId()).execute();
                // System.out.println("    Snippet: " + fullMessage.getSnippet());
            }
        }

        System.out.println("Gmail API test finished.");
    }
}
