package com.example.backendquanlichitieu.controller;

import com.example.backendquanlichitieu.dto.TransactionDTO;
import com.example.backendquanlichitieu.service.GmailServiceFactory;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/vib")
public class VibEmailController {
    @Autowired
    private final GmailServiceFactory gmailServiceFactory;

    public VibEmailController(GmailServiceFactory gmailServiceFactory) {
        this.gmailServiceFactory = gmailServiceFactory;
    }

    @GetMapping("/latest-transaction")
    public ResponseEntity<String> getLatestTransaction() throws Exception {
        // 1. Lấy HTML email VIB mới nhất
        String html = gmailServiceFactory.getLatestVibEmailHtml(); // bạn cần tự viết hàm này
        // 2. Parse HTML thành JSON
        String json = htmlTableToJson(html);
        return ResponseEntity.ok(json);
    }

    @PostMapping("/parse-email")
    public ResponseEntity<String> parseVibEmail(@RequestBody String html) {
        String json = htmlTableToJson(html);
        return ResponseEntity.ok(json);
    }

    @GetMapping("/latest-balance-emails")
    public ResponseEntity<List<TransactionDTO>> getLatestBalanceEmails() throws Exception {
        List<String> htmlList = gmailServiceFactory.getLatestVibBalanceEmailsHtml(10);
        List<TransactionDTO> transactions = htmlList.stream()
            .map(this::parseTransactionFromHtml)
            .collect(Collectors.toList());
        return ResponseEntity.ok(transactions);
    }

    // ❗ Bỏ @GetMapping đi vì đây là hàm nội bộ
    private String htmlTableToJson(String html) {
        Document doc = Jsoup.parse(html);
        Elements rows = doc.select("tr");
        JSONObject json = new JSONObject();
        for (Element row : rows) {
            Elements tds = row.select("td");
            if (tds.size() == 2) {
                String key = tds.get(0).text().trim();
                String value = tds.get(1).text().trim();
                json.put(key, value);
            }
        }
        return json.toString(2); // pretty print
    }

    private TransactionDTO parseTransactionFromHtml(String html) {
        Document doc = Jsoup.parse(html);
        Elements rows = doc.select("tr");
        TransactionDTO dto = new TransactionDTO();
        for (Element row : rows) {
            Elements tds = row.select("td");
            if (tds.size() == 2) {
                String key = tds.get(0).text().trim();
                String value = tds.get(1).text().trim();
                switch (key) {
                    case "Số hoá đơn": dto.setSoHoaDon(value); break;
                    case "Trạng thái giao dịch": dto.setTrangThaiGiaoDich(value); break;
                    case "Ngày giao dịch": dto.setNgayGiaoDich(value); break;
                    case "Từ tài khoản": dto.setTuTaiKhoan(value); break;
                    case "Đến tài khoản": dto.setDenTaiKhoan(value); break;
                    case "Tại ngân hàng": dto.setTaiNganHang(value); break;
                    case "Số tiền": dto.setSoTien(value); break;
                    case "Diễn giải": dto.setDienGiai(value); break;
                    // ... các trường khác nếu cần
                }
            }
        }
        return dto;
    }
}
