package com.example.backendquanlichitieu.service;

import com.example.backendquanlichitieu.dto.MoneyJarDTO;
import com.example.backendquanlichitieu.entity.MoneyJar;
import com.example.backendquanlichitieu.repository.MoneyJarRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MoneyJarService {
    @Autowired
    private MoneyJarRepo moneyJarRepo;
    //getAllMoneyJars with MoneyJarDTO
     public List<MoneyJarDTO> getAllMoneyJars(Long userId) {
        return moneyJarRepo.findAllByUserId(userId).stream()
                .map(moneyJar -> {
                    MoneyJarDTO dto = new MoneyJarDTO();
                    dto.setId(moneyJar.getId());
                    dto.setUserId(Long.valueOf(moneyJar.getUser().getId()));
                    dto.setJarName(moneyJar.getJarName());
                    dto.setJarDisplayName(moneyJar.getJarDisplayName());
                    dto.setPercentage(moneyJar.getPercentage());
                    dto.setCreatedAt(moneyJar.getCreatedAt());
                    dto.setUpdatedAt(moneyJar.getUpdatedAt());
                    dto.setColor(moneyJar.getColor());
                    dto.setIcon(moneyJar.getIcon());
                    dto.setDescription(moneyJar.getDescription());
                    dto.setCurrentAmount(moneyJar.getCurrentAmount());
                    dto.setTargetAmount(moneyJar.getTargetAmount());
                    return dto;
                })
                .toList();
     }
     // lay tong quan sumary of money jars
    public MoneyJarDTO getMoneyJarSumary(Long userId) {
        System.out.println("Fetching money jar summary for user ID: " + userId);
         return new MoneyJarDTO(
                 moneyJarRepo.findProgressPercentageByUserId(userId),
                    moneyJarRepo.findTotalTargetAmountByUserId(userId),
                    moneyJarRepo.findTotalCurrentAmountByUserId(userId),
                    moneyJarRepo.findRemainingAmountByUserId(userId)

         );
    }

    // Method để chuyển tiền giữa các hũ
    public void transferBetweenJars(Long fromJarId, Long toJarId, Double amount, String note) {
        MoneyJar fromJar = moneyJarRepo.findById(fromJarId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hũ nguồn"));
        
        MoneyJar toJar = moneyJarRepo.findById(toJarId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hũ đích"));

        BigDecimal transferAmount = BigDecimal.valueOf(amount);
        
        // Kiểm tra số dư
        if (fromJar.getCurrentAmount().compareTo(transferAmount) < 0) {
            throw new RuntimeException("Số dư không đủ để chuyển");
        }

        // Thực hiện chuyển tiền
        fromJar.setCurrentAmount(fromJar.getCurrentAmount().subtract(transferAmount));
        toJar.setCurrentAmount(toJar.getCurrentAmount().add(transferAmount));

        moneyJarRepo.save(fromJar);
        moneyJarRepo.save(toJar);
    }

}
