package com.example.backendquanlichitieu.service;

import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.ListMessagesResponse;
import com.google.api.services.gmail.model.Message;
import com.google.api.services.gmail.model.MessagePart;
import com.google.api.services.gmail.model.MessagePartHeader;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GmailReaderTest {
    public static void main(String[] args) throws Exception {
        Gmail service = GmailServiceFactory.getGmailService();

        ListMessagesResponse response = service.users().messages().list("me")
                .setQ("from:vib.com.vn") // lọc rộng hơn
                .setMaxResults(20L)
                .execute();

        if (response.getMessages() != null) {
            for (Message m : response.getMessages()) {
                Message fullMessage = service.users().messages().get("me", m.getId()).setFormat("FULL").execute();
                String body = getPlainTextFromMessage(fullMessage);
                System.out.println("--------- EMAIL ---------");
                System.out.println(body);

                // Trích xuất số dư
                String soDu = extractSoDu(body);
                if (soDu != null) {
                    System.out.println(">>> Số dư tài khoản VIB: " + soDu);
                } else {
                    System.out.println(">>> Không tìm thấy số dư trong email này.");
                }
            }
        } else {
            System.out.println("Không tìm thấy email nào từ VIB!");
        }
    }

    private static String getPlainTextFromMessage(Message message) throws Exception {
        if (message.getPayload().getParts() != null) {
            for (MessagePart part : message.getPayload().getParts()) {
                if (part.getMimeType().equals("text/plain")) {
                    byte[] bodyBytes = Base64.getUrlDecoder().decode(part.getBody().getData());
                    return new String(bodyBytes, StandardCharsets.UTF_8);
                }
                // Nếu không có text/plain, thử lấy text/html
                if (part.getMimeType().equals("text/html")) {
                    byte[] bodyBytes = Base64.getUrlDecoder().decode(part.getBody().getData());
                    String html = new String(bodyBytes, StandardCharsets.UTF_8);
                    // Loại bỏ tag HTML để lấy text
                    return html.replaceAll("<[^>]*>", " ");
                }
            }
        }
        // Nếu không có parts, thử lấy trực tiếp từ payload
        if (message.getPayload().getBody() != null && message.getPayload().getBody().getData() != null) {
            byte[] bodyBytes = Base64.getUrlDecoder().decode(message.getPayload().getBody().getData());
            return new String(bodyBytes, StandardCharsets.UTF_8);
        }
        return "[No plain text]";
    }

    // Hàm regex trích xuất số dư
    private static String extractSoDu(String text) {
        // Ví dụ mẫu: "Số dư: 1.234.567 VND" hoặc "Số dư khả dụng: 1.234.567 VND"
        Pattern pattern = Pattern.compile("Số dư(?: khả dụng)?:?\\s*([\\d\\.]+)\\s*VND", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).replace(".", "");
        }
        return null;
    }

    public List<String> getLatestVibBalanceEmailsHtml(int maxResults) throws Exception {
        Gmail service = GmailServiceFactory.getGmailService();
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
                if (subject.toLowerCase().contains("biến động số dư") || subject.toLowerCase().contains("bien dong so du")) {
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

