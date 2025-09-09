package com.example.backendquanlichitieu.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import com.example.backendquanlichitieu.dto.ExpensDTO;
import com.example.backendquanlichitieu.entity.Category;
import com.example.backendquanlichitieu.entity.MoneyJar;
import com.example.backendquanlichitieu.entity.User;
import com.example.backendquanlichitieu.repository.CategoryRepo;
import com.example.backendquanlichitieu.repository.ExpensRepo;
import com.example.backendquanlichitieu.repository.MoneyJarRepo;
import com.example.backendquanlichitieu.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.backendquanlichitieu.entity.Expens;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ExpensesService {
    @Autowired
    private ExpensRepo expensRepo;

    @Autowired
    private UserRepo userRepo ;

    @Autowired
    private CategoryRepo categoryRepo;

    @Autowired
    private MoneyJarRepo moneyJarRepo;
    public List<ExpensDTO> getAllExpenses() {
        List<Expens> expenses = expensRepo.findAll();
        return expenses.stream()
                .map(expens -> new ExpensDTO(
                        expens.getId(),
                        expens.getUser().getUsername(),
                        expens.getCategory().getName(),
                        expens.getType(),
                        expens.getAmount(),
                        expens.getNote(),
                        expens.getSpentAt()))
                .toList();

    }
    //loc theo cac thuoc tinh trong ExpensDTO

    public List<ExpensDTO> getFilteredExpenses(Integer id,String type, Long categoryId, String fromDate, String toDate, String search) {
        // Giả sử bạn có JPA hoặc tự lọc trong list

        List<Expens> all = expensRepo.findAll();

        return all.stream()
                .filter(e -> e.getUser().getId() ==id) // Kiểm tra xem user có khác null không
                .filter(e -> type == null || e.getType().equals(type))
                .filter(e -> categoryId == null || (e.getCategory() != null && Objects.equals(e.getCategory().getId().longValue(), categoryId)))

                .filter(e -> fromDate == null || !e.getSpentAt().toLocalDate().isBefore(LocalDate.parse(fromDate)))
                .filter(e -> toDate == null || !e.getSpentAt().toLocalDate().isAfter(LocalDate.parse(toDate)))
                .filter(e -> search == null || e.getNote().toLowerCase().contains(search.toLowerCase()))
                .map(e -> new ExpensDTO(
                        e.getId(),
                        e.getUser().getUsername(),
                        e.getCategory() != null ? e.getCategory().getName() : "Chưa phân loại", // Kiểm tra xem category có khác null không
                        e.getType(),
                        e.getAmount(),
                        e.getNote(),
                        e.getSpentAt(),
                         e.getCategory() != null ? e.getCategory().getId() : null))
                .collect(Collectors.toList());
    }

    public void saveExpense(String type, Double amount, Long categoryId, String notes, String spentAt, Long userId, Long jarId, MultipartFile receipt) throws IOException {
        Expens expens = new Expens();

        expens.setType(type);
        expens.setAmount(BigDecimal.valueOf(amount));
        expens.setNote(notes);
        // Xử lý spentAt string để chuyển thành LocalDateTime
        if (spentAt.length() == 10) {
            expens.setSpentAt(LocalDateTime.parse(spentAt + "T00:00:00"));
        } else {
            expens.setSpentAt(LocalDateTime.parse(spentAt));
        }

        // Lấy user và category từ DB
        User user = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        Category category = categoryRepo.findById(categoryId).orElseThrow(() -> new RuntimeException("Không tìm thấy category"));

        expens.setUser(user);
        expens.setCategory(category);

        // Nếu có jarId thì set jar, nếu không thì để trigger tự động gán từ category
        if (jarId != null) {
            MoneyJar jar = moneyJarRepo.findById(jarId).orElseThrow(() -> new RuntimeException("Không tìm thấy money jar"));
            expens.setJar(jar);
        }

        // Nếu có file ảnh thì lưu vào thư mục server
        if (receipt != null && !receipt.isEmpty()) {
            String uploadDir = "uploads/";
            String fileName = UUID.randomUUID() + "_" + receipt.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, fileName);
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, receipt.getBytes());

//            expens.setReceiptPath(filePath.toString()); // giả sử bạn có field này
        }

        expensRepo.save(expens);
    }
    //delete method
    public void deleteExpense(Long id) {
        expensRepo.deleteById(id);
    }

    //edit method
   public Expens updateExpense(Long id, ExpensDTO updatedExpense) {
    Expens existingExpense = expensRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy giao dịch với ID: " + id));

    // Cập nhật các trường cần thiết
    existingExpense.setType(updatedExpense.getType());
    existingExpense.setAmount(updatedExpense.getAmount());
    existingExpense.setNote(updatedExpense.getNote());
    existingExpense.setSpentAt(updatedExpense.getSpentAt());
    existingExpense.setCategory(
            categoryRepo.findById(Long.valueOf(updatedExpense.getCategoryId()))
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy danh mục với ID: " + updatedExpense.getCategoryId()))
    );

    // Cập nhật jar nếu có jarId
    if (updatedExpense.getJarId() != null) {
        MoneyJar jar = moneyJarRepo.findById(updatedExpense.getJarId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy money jar với ID: " + updatedExpense.getJarId()));
        existingExpense.setJar(jar);
    }

    // Lưu lại giao dịch đã cập nhật
    return expensRepo.save(existingExpense); }

    //findUncategorizedExpensesByUserId
       public List<ExpensDTO> findUncategorizedExpensesByUserId( Long userId) {
        List<Expens> uncategorizedExpenses = expensRepo.findUncategorizedExpensesByUserId(userId);
        return uncategorizedExpenses.stream()
                .map(expens -> new ExpensDTO(
                        expens.getId(),
                        "Chưa phân loại", // Kiểm tra xem category có khác null không
                         // Không có category name
                        expens.getAmount(),
                        expens.getNote(),
                        expens.getSpentAt()))
                .collect(Collectors.toList());

}

    // Method để phân bổ thu nhập vào các hũ theo tỷ lệ phần trăm
    public void allocateIncomeToJars(Long userId, Double amount, String note, String spentAt) {
        // Lấy tất cả money jars của user
        List<MoneyJar> jars = moneyJarRepo.findAllByUserId(userId);
        
        if (jars.isEmpty()) {
            throw new RuntimeException("Không tìm thấy money jars cho user");
        }

        // Tạo expense thu nhập chung
        Expens incomeExpense = new Expens();
        incomeExpense.setType("income");
        incomeExpense.setAmount(BigDecimal.valueOf(amount));
        incomeExpense.setNote(note);
        // Xử lý spentAt string để chuyển thành LocalDateTime
        if (spentAt.length() == 10) {
            incomeExpense.setSpentAt(LocalDateTime.parse(spentAt + "T00:00:00"));
        } else {
            incomeExpense.setSpentAt(LocalDateTime.parse(spentAt));
        }
        
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        incomeExpense.setUser(user);
        
        // Lưu expense thu nhập
        expensRepo.save(incomeExpense);

        // Phân bổ vào từng hũ theo tỷ lệ phần trăm
        for (MoneyJar jar : jars) {
            BigDecimal allocatedAmount = BigDecimal.valueOf(amount)
                    .multiply(jar.getPercentage())
                    .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
            
            // Cập nhật current_amount của hũ
            jar.setCurrentAmount(jar.getCurrentAmount().add(allocatedAmount));
            moneyJarRepo.save(jar);
            
            // Tạo jar transaction
            // (Trigger sẽ tự động tạo jar transaction khi có expense)
        }
    }

}