package com.targetbonus.controller;

import com.targetbonus.model.DailyTransaction;
import com.targetbonus.payload.request.BonusCalculationRequest;
import com.targetbonus.payload.request.TransactionRequest;
import com.targetbonus.payload.response.BonusCalculationResponse;
import com.targetbonus.payload.response.TransactionResponse;
import com.targetbonus.payload.request.BonusRequestDTO;
import com.targetbonus.payload.response.BonusResponseDTO;
import com.targetbonus.model.CargoType;
import com.targetbonus.repository.CargoTypeRepository;
import com.targetbonus.service.BonusCalculationService;
import com.targetbonus.service.TransactionService;
import com.targetbonus.util.UserUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private BonusCalculationService bonusCalculationService;

    @Autowired
    private CargoTypeRepository cargoTypeRepository;

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<TransactionResponse>> getAllTransactions() {
        List<DailyTransaction> transactions = transactionService.getAllTransactions();
        List<TransactionResponse> responses = transactions.stream()
                .map(TransactionResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/my-transactions")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<TransactionResponse>> getMyTransactions() {
        String username = UserUtil.getCurrentUsername();
        List<DailyTransaction> transactions = transactionService.getTransactionsByClerk(username);
        List<TransactionResponse> responses = transactions.stream()
                .map(TransactionResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<TransactionResponse>> getTransactionsByDateRange(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<DailyTransaction> transactions = transactionService.getTransactionsByDateRange(startDate, endDate);
        List<TransactionResponse> responses = transactions.stream()
                .map(TransactionResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<TransactionResponse> getTransactionById(@PathVariable Long id) {
        return transactionService.getTransactionById(id)
                .map(transaction -> ResponseEntity.ok(new TransactionResponse(transaction)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> createTransaction(@Valid @RequestBody TransactionRequest request) {
        try {
            String username = UserUtil.getCurrentUsername();
            DailyTransaction transaction = transactionService.createTransaction(request, username);
            return ResponseEntity.status(HttpStatus.CREATED).body(new TransactionResponse(transaction));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new com.targetbonus.payload.response.MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> updateTransaction(@PathVariable Long id, @Valid @RequestBody TransactionRequest request) {
        try {
            String username = UserUtil.getCurrentUsername();
            DailyTransaction transaction = transactionService.updateTransaction(id, request, username);
            return ResponseEntity.ok(new TransactionResponse(transaction));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new com.targetbonus.payload.response.MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> deleteTransaction(@PathVariable Long id) {
        try {
            transactionService.deleteTransaction(id);
            return ResponseEntity
                    .ok(new com.targetbonus.payload.response.MessageResponse("Transaction deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new com.targetbonus.payload.response.MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/calculate-bonus")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> calculateBonus(@Valid @RequestBody BonusCalculationRequest request) {
        try {
            // Find CargoType to get ID
            CargoType cargoType = cargoTypeRepository.findByCargoCode(request.getCargoCode())
                    .orElseThrow(() -> new IllegalArgumentException("Cargo code not found: " + request.getCargoCode()));

            BonusRequestDTO dto = new BonusRequestDTO();
            dto.setCargoId(cargoType.getId());
            dto.setActualTonnage(request.getTonnage());
            dto.setTargetPer8Hrs(request.getTargetPer8Hrs());
            dto.setExcessMinutes(request.getExcessMinutes());

            BonusResponseDTO serviceResponse = bonusCalculationService.calculateBonus(dto);

            BonusCalculationResponse response = new BonusCalculationResponse(
                    request.getCargoCode(),
                    request.getTonnage(),
                    serviceResponse.getTotalBonus() // Extract the total bonus amount
            );
            response.setMessage("Bonus calculated successfully");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(new BonusCalculationResponse());
        }
    }
}
