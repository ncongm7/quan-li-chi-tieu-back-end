package com.example.backendquanlichitieu.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
@NoArgsConstructor
public class ExpensDTO {
    // viet lai cac thuoc tinh tuong ung voi entity Expens
    private Integer id;
    private String userName;
    private String categoryName;
    private String type;
    private BigDecimal amount;
    private String note;
    private LocalDateTime spentAt;

    public ExpensDTO(Integer id, String userName, String categoryName, String type, BigDecimal amount, String note, LocalDateTime spentAt) {
        this.id = id;
        this.userName = userName;
        this.categoryName = categoryName;
        this.type = type;
        this.amount = amount;
        this.note = note;
        this.spentAt = spentAt;
    }

    private Integer categoryId;
    private Long jarId;


    public ExpensDTO(Integer id, String userName, String categoryName, String type, BigDecimal amount, String note, LocalDateTime spentAt,  Integer categoryId) {
        this.id = id;
        this.userName = userName;
        this.categoryName = categoryName;
        this.type = type;
        this.amount = amount;
        this.note = note;
        this.spentAt = spentAt;
        this.categoryId = categoryId;
    }

    public ExpensDTO(Integer id, String type, Double amount, Long categoryId, String notes, String spentAt, Long jarId) {
        this.id = id;
        this.type = type;
        this.amount = BigDecimal.valueOf(amount);
        this.categoryId = categoryId.intValue();
        this.note = notes;
        this.jarId = jarId;
        if (spentAt != null && !spentAt.isEmpty()) {
            // Nếu chỉ có ngày (yyyy-MM-dd) thì thêm thời gian 00:00:00
            if (spentAt.length() == 10) {
                this.spentAt = LocalDateTime.parse(spentAt + "T00:00:00");
            } else {
                this.spentAt = LocalDateTime.parse(spentAt);
            }
        } else {
            this.spentAt = LocalDateTime.now(); // Default to now if spentAt is null or empty
        }
    }

    public ExpensDTO(Integer id, String categoryName, BigDecimal amount, String note, LocalDateTime spentAt) {
        this.id = id;
        this.categoryName = categoryName;
        this.amount = amount;
        this.note = note;
        this.spentAt = spentAt;
    }
}
