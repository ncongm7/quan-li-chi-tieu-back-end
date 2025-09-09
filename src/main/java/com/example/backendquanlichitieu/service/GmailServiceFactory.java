package com.example.backendquanlichitieu.service;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.GmailScopes;
import com.google.api.services.gmail.model.ListMessagesResponse;
import com.google.api.services.gmail.model.Message;
import com.google.api.services.gmail.model.MessagePart;
import com.google.api.services.gmail.model.MessagePartHeader;
import com.google.api.client.json.jackson2.JacksonFactory;

import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

import org.springframework.stereotype.Service;

@Service
public class GmailServiceFactory {

    private static final String APPLICATION_NAME = "Gmail Banking Sync";
    private static final java.io.File CREDENTIALS_FILE =
            new java.io.File("src/main/resources/credentials.json");

    private static final String TOKENS_DIRECTORY_PATH = "tokens";

    public static Gmail getGmailService() throws Exception {
        GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(
                JacksonFactory.getDefaultInstance(),
                new FileReader(CREDENTIALS_FILE)
        );

        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JacksonFactory.getDefaultInstance(),
                clientSecrets,
                Collections.singleton(GmailScopes.GMAIL_READONLY)
        ).setAccessType("offline")
                .setDataStoreFactory(new FileDataStoreFactory(new java.io.File(TOKENS_DIRECTORY_PATH)))
                .build();

        LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();

        Credential credential = new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");

        return new Gmail.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                JacksonFactory.getDefaultInstance(),
                credential
        ).setApplicationName(APPLICATION_NAME).build();
    }

    // Hàm lấy HTML email VIB mới nhất
    public String getLatestVibEmailHtml() throws Exception {
        Gmail service = getGmailService();
        ListMessagesResponse response = service.users().messages().list("me")
                .setQ("from:vib.com.vn") // lọc email từ VIB
                .setMaxResults(10L)
                .execute();
        if (response.getMessages() != null && !response.getMessages().isEmpty()) {
            String messageId = response.getMessages().get(0).getId();
            Message fullMessage = service.users().messages().get("me", messageId).setFormat("FULL").execute();
            // Lấy phần HTML body
            if (fullMessage.getPayload().getParts() != null) {
                for (MessagePart part : fullMessage.getPayload().getParts()) {
                    if (part.getMimeType().equals("text/html")) {
                        byte[] bodyBytes = Base64.getUrlDecoder().decode(part.getBody().getData());
                        return new String(bodyBytes, StandardCharsets.UTF_8);
                    }
                }
            }
            // Nếu không có part text/html, thử lấy trực tiếp từ payload
            if (fullMessage.getPayload().getBody() != null && fullMessage.getPayload().getBody().getData() != null) {
                byte[] bodyBytes = Base64.getUrlDecoder().decode(fullMessage.getPayload().getBody().getData());
                return new String(bodyBytes, StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    public List<String> getLatestVibBalanceEmailsHtml(int maxResults) throws Exception {
        Gmail service = getGmailService();
        ListMessagesResponse response = service.users().messages().list("me")
                .setQ("from:vib.com.vn")
                .setMaxResults((long) maxResults)
                .execute();
        List<String> result = new ArrayList<>();
        if (response.getMessages() != null && !response.getMessages().isEmpty()) {
            for (Message msg : response.getMessages()) {
                Message fullMessage = service.users().messages().get("me", msg.getId()).setFormat("FULL").execute();
                String subject = "";
                if (fullMessage.getPayload().getHeaders() != null) {
                    for (MessagePartHeader header : fullMessage.getPayload().getHeaders()) {
                        if ("Subject".equalsIgnoreCase(header.getName())) {
                            subject = header.getValue();
                            break;
                        }
                    }
                }
                // Lọc theo subject hoặc nội dung đặc trưng
                if (subject.toLowerCase().contains("chuyển tiền nhanh đến tài khoản ngân hàng nội địa thành công")
                    || subject.toLowerCase().contains("chuyen tien nhanh den tai khoan ngan hang noi dia thanh cong")) {
                    // Lấy phần HTML body
                    if (fullMessage.getPayload().getParts() != null) {
                        for (MessagePart part : fullMessage.getPayload().getParts()) {
                            if (part.getMimeType().equals("text/html")) {
                                byte[] bodyBytes = Base64.getUrlDecoder().decode(part.getBody().getData());
                                result.add(new String(bodyBytes, StandardCharsets.UTF_8));
                                break;
                            }
                        }
                    }
                    // Nếu không có part text/html, thử lấy trực tiếp từ payload
                    else if (fullMessage.getPayload().getBody() != null && fullMessage.getPayload().getBody().getData() != null) {
                        byte[] bodyBytes = Base64.getUrlDecoder().decode(fullMessage.getPayload().getBody().getData());
                        result.add(new String(bodyBytes, StandardCharsets.UTF_8));
                    }
                }
            }
        }
        return result;
    }
}

