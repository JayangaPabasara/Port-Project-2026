package com.targetbonus;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.targetbonus.model.User;
import com.targetbonus.model.Vessel;
import com.targetbonus.model.CargoType;
import com.targetbonus.model.DailyTransaction;
import com.targetbonus.model.SlabConfiguration;
import com.targetbonus.repository.UserRepository;
import com.targetbonus.repository.VesselRepository;
import com.targetbonus.repository.CargoTypeRepository;
import com.targetbonus.repository.DailyTransactionRepository;
import com.targetbonus.repository.SlabConfigurationRepository;
import com.targetbonus.service.UserService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VesselRepository vesselRepository;

    @Autowired
    private CargoTypeRepository cargoTypeRepository;

    @Autowired
    private DailyTransactionRepository dailyTransactionRepository;

    @Autowired
    private SlabConfigurationRepository slabConfigurationRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Always ensure Super Admin exists with correct password
        var existingUser = userRepository.findByUsername("superadmin");
        
        if (existingUser.isEmpty()) {
            // Create new super admin
            userService.createUser("superadmin", "admin123", User.Role.SUPER_ADMIN);
            System.out.println("==========================================");
            System.out.println("Super Admin Created Successfully!");
            System.out.println("Username: superadmin");
            System.out.println("Password: admin123");
            System.out.println("==========================================");
        } else {
            // Update existing super admin password to ensure it's correct
            User user = existingUser.get();
            String encodedPassword = passwordEncoder.encode("admin123");
            user.setPassword(encodedPassword);
            user.setRole(User.Role.SUPER_ADMIN);
            userRepository.save(user);
            
            // Verify password
            boolean matches = passwordEncoder.matches("admin123", user.getPassword());
            System.out.println("==========================================");
            System.out.println("Super Admin Updated!");
            System.out.println("Username: superadmin");
            System.out.println("Password: admin123");
            System.out.println("Password Matches: " + matches);
            System.out.println("Password Hash: " + user.getPassword());
            System.out.println("==========================================");
        }

        // --- Seed a test Vessel (vessel number '12') and a DailyTransaction in January 2026 if not present ---
        String testVesselNumber = "12";
        if (!vesselRepository.existsByVesselNumber(testVesselNumber)) {
            Vessel v = new Vessel(testVesselNumber, "Test Vessel 12", LocalDate.of(2026,1,10), null, 0.0);
            vesselRepository.save(v);
            System.out.println("Seeded test vessel with vesselNumber=12");
        }

        Vessel vessel = vesselRepository.findByVesselNumber(testVesselNumber).orElse(null);
        if (vessel != null) {
            // Ensure a cargo type exists
            String defaultCargoCode = "DEFAULT";
            CargoType cargoType = cargoTypeRepository.findByCargoCode(defaultCargoCode).orElse(null);
            if (cargoType == null) {
                cargoType = new CargoType(defaultCargoCode, "Default seeded cargo type", CargoType.EmployeeGroup.LABOUR);
                cargoType.setCreatedBy(userRepository.findByUsername("superadmin").orElse(null));
                cargoTypeRepository.save(cargoType);
                System.out.println("Seeded default CargoType");
            }

            // Check for daily transactions in Jan 2026 for this vessel
            LocalDate start = LocalDate.of(2026,1,1);
            LocalDate end = LocalDate.of(2026,1,31);
            List<DailyTransaction> txs = dailyTransactionRepository.findByVesselAndTransactionDateBetween(vessel, start, end);
            if (txs == null || txs.isEmpty()) {
                DailyTransaction dt = new DailyTransaction();
                dt.setTransactionDate(LocalDate.of(2026,1,15));
                dt.setCargoType(cargoType);
                dt.setTonnage(new BigDecimal("1200.000"));
                dt.setWorkingHours(new BigDecimal("8.5"));
                dt.setSlab1(new BigDecimal("100.000"));
                dt.setSlab2(new BigDecimal("600.000"));
                dt.setRatePerTon(new BigDecimal("50.0000"));
                dt.setCalculatedBonus(new BigDecimal("0.00"));
                dt.setEnteredBy(userRepository.findByUsername("superadmin").orElse(null));
                dt.setVessel(vessel);
                dailyTransactionRepository.save(dt);
                System.out.println("Seeded DailyTransaction for vessel 12 on 2026-01-15");
            } else {
                System.out.println("DailyTransaction already present for vessel 12 in Jan 2026");
            }

            // Seed Slab Configurations for "DEFAULT" cargo if not present
            List<SlabConfiguration> slabs = slabConfigurationRepository.findByCargoTypeAndIsActiveTrueOrderBySlabOrderAsc(cargoType);
            if (slabs.isEmpty()) {
                SlabConfiguration slab1 = new SlabConfiguration(
                    cargoType,
                    1, // slabOrder
                    new BigDecimal("100.000"), // limitTons for slab 1
                    new BigDecimal("1.5") // ratePerKg for slab 1
                );

                SlabConfiguration slab2 = new SlabConfiguration(
                    cargoType,
                    2, // slabOrder
                    new BigDecimal("500.000"), // limitTons for slab 2
                    new BigDecimal("2.5") // ratePerKg for slab 2
                );

                slabConfigurationRepository.saveAll(List.of(slab1, slab2));
                System.out.println("Seeded SlabConfiguration for DEFAULT CargoType");
            }
        }
    }
}
