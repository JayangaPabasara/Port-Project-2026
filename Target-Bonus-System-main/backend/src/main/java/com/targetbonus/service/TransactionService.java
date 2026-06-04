package com.targetbonus.service;

import com.targetbonus.model.CargoType;
import com.targetbonus.model.DailyTransaction;
import com.targetbonus.model.User;
import com.targetbonus.model.Vessel;
import com.targetbonus.payload.request.TransactionRequest;
import com.targetbonus.repository.CargoTypeRepository;
import com.targetbonus.repository.DailyTransactionRepository;
import com.targetbonus.repository.UserRepository;
import com.targetbonus.repository.VesselRepository;
import com.targetbonus.payload.request.BonusRequestDTO;
import com.targetbonus.payload.response.BonusResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TransactionService {

    @Autowired
    private DailyTransactionRepository transactionRepository;

    @Autowired
    private CargoTypeRepository cargoTypeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VesselRepository vesselRepository;

    @Autowired
    private BonusCalculationService bonusCalculationService;

    public List<DailyTransaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public List<DailyTransaction> getTransactionsByDateRange(java.time.LocalDate startDate,
            java.time.LocalDate endDate) {
        return transactionRepository.findTransactionsInDateRange(startDate, endDate);
    }

    public List<DailyTransaction> getTransactionsByClerk(String username) {
        User clerk = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
        return transactionRepository.findByEnteredBy(clerk);
    }

    public Optional<DailyTransaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }

    public DailyTransaction createTransaction(TransactionRequest request, String username) {
        // Find cargo type
        CargoType cargoType = cargoTypeRepository.findByCargoCode(request.getCargoCode())
                .orElseThrow(() -> new IllegalArgumentException("Cargo code not found: " + request.getCargoCode()));

        if (!cargoType.getIsActive()) {
            throw new IllegalArgumentException("Cargo code is not active: " + request.getCargoCode());
        }

        // Find clerk user
        User clerk = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));

        // Calculate bonus
        BonusRequestDTO bonusReq = new BonusRequestDTO();
        bonusReq.setCargoId(cargoType.getId());
        bonusReq.setActualTonnage(request.getTonnage());
        bonusReq.setTargetPer8Hrs(request.getTargetPer8Hrs());
        bonusReq.setExcessMinutes(request.getExcessMinutes());
        bonusReq.setWorkDate(request.getTransactionDate());

        BonusResponseDTO bonusResp = bonusCalculationService.calculateBonus(bonusReq);
        java.math.BigDecimal calculatedBonus = bonusResp.getTotalBonus();

        // Find vessel if provided
        Vessel vessel = null;
        if (request.getVesselId() != null) {
            vessel = vesselRepository.findById(request.getVesselId())
                    .orElse(null); // Vessel is optional
        }

        // Create transaction
        DailyTransaction transaction = new DailyTransaction();
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setCargoType(cargoType);
        transaction.setTonnage(request.getTonnage());
        transaction.setCalculatedBonus(calculatedBonus);
        transaction.setEnteredBy(clerk);
        transaction.setVessel(vessel);
        transaction.setNotes(request.getNotes());

        return transactionRepository.save(transaction);
    }

    public DailyTransaction updateTransaction(Long id, TransactionRequest request, String username) {
        DailyTransaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found with id: " + id));

        // Verify clerk owns this transaction or is admin
        if (!transaction.getEnteredBy().getUsername().equals(username)) {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new IllegalArgumentException("User not found: " + username));
            if (user.getRole() != com.targetbonus.model.User.Role.ADMIN &&
                    user.getRole() != com.targetbonus.model.User.Role.SUPER_ADMIN) {
                throw new IllegalArgumentException("You can only update your own transactions");
            }
        }

        // Find cargo type
        CargoType cargoType = cargoTypeRepository.findByCargoCode(request.getCargoCode())
                .orElseThrow(() -> new IllegalArgumentException("Cargo code not found: " + request.getCargoCode()));

        // Recalculate bonus
        BonusRequestDTO bonusReq = new BonusRequestDTO();
        bonusReq.setCargoId(cargoType.getId());
        bonusReq.setActualTonnage(request.getTonnage());
        bonusReq.setTargetPer8Hrs(request.getTargetPer8Hrs());
        bonusReq.setExcessMinutes(request.getExcessMinutes());
        bonusReq.setWorkDate(request.getTransactionDate());

        BonusResponseDTO bonusResp = bonusCalculationService.calculateBonus(bonusReq);
        java.math.BigDecimal calculatedBonus = bonusResp.getTotalBonus();

        // Find vessel if provided
        Vessel vessel = null;
        if (request.getVesselId() != null) {
            vessel = vesselRepository.findById(request.getVesselId())
                    .orElse(null);
        }

        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setCargoType(cargoType);
        transaction.setTonnage(request.getTonnage());
        transaction.setCalculatedBonus(calculatedBonus);
        transaction.setVessel(vessel);
        transaction.setNotes(request.getNotes());

        return transactionRepository.save(transaction);
    }

    public void deleteTransaction(Long id) {
        if (!transactionRepository.existsById(id)) {
            throw new IllegalArgumentException("Transaction not found with id: " + id);
        }
        transactionRepository.deleteById(id);
    }
}
