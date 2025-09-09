package com.example.backendquanlichitieu.dto;

import lombok.Data;

@Data
public class TransactionDTO {
    private String soHoaDon;
    private String trangThaiGiaoDich;
    private String ngayGiaoDich;
    private String tuTaiKhoan;
    private String denTaiKhoan;
    private String taiNganHang;
    private String soTien;
    private String dienGiai;
    // ... các trường khác nếu cần

    // getter, setter, constructor
}