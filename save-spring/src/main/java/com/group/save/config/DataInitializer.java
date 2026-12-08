package com.group.save.config;

import com.group.save.entity.*;
import com.group.save.enums.ContractType;
import com.group.save.repository.*;
import com.group.save.services.CardService;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SettingRepository settingRepository;
    private final CardService  cardService;
    private final ContractRepository contractRepository;

    // Remplace @RequiredArgsConstructor
    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           SettingRepository settingRepository, CardRepository cardRepository, CardService cardService, ContractRepository contractRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.settingRepository = settingRepository;
        this.cardService = cardService;
        this.contractRepository = contractRepository;
    }

    private Role createRoleIfNotExists(String name) {

        return roleRepository.findByName(name)
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName(name);
                    return roleRepository.save(role);
                });
    }

    @PostConstruct
    @Transactional
    public void init() {

        Role adminRole = createRoleIfNotExists("ROLE_ADMIN");
        Role supadminRole = createRoleIfNotExists("ROLE_SUPADMIN");
        Role customerRole = createRoleIfNotExists("ROLE_CUSTOMER");

        // ===== CRÉATION DE L'ADMIN ET DE SON CONTRAT =====
        User admin = userRepository.findByUsername("admin")
                .orElseGet(() -> {
                    User newAdmin = new User();

                    newAdmin.setUsername("admin");
                    newAdmin.setEmail("admin@gmail.com");
                    newAdmin.setPassword(
                            passwordEncoder.encode("admin123")
                    );

                    newAdmin.getRoles().add(adminRole);
                    newAdmin.getRoles().add(supadminRole);
                    newAdmin.getRoles().add(customerRole);

                    UserProfile profile = new UserProfile();
                    profile.setUser(newAdmin);
                    newAdmin.setProfile(profile);

                    return userRepository.save(newAdmin);
                });

        // Créer le contrat uniquement si aucun contrat
        // n'existe encore pour cet administrateur.
        if (!contractRepository.existsByUser_Id(admin.getId())) {

            Contract contract = new Contract();

            contract.setUser(admin);
            contract.setAdmin(admin);

            contract.setStartDate(LocalDate.now());

            // Exemple : contrat d'un an
            contract.setEndDate(LocalDate.now().plusYears(1));

            contract.setMonthlySalary(new BigDecimal("300000.00"));

            // Remplacer par une valeur existante dans ton enum
            contract.setContractType(ContractType.CDD);

            contract.setCreatedAt(LocalDateTime.now());

            contractRepository.save(contract);
        }


        // ===== DEFAULT SETTING =====
        if (settingRepository.count() == 0) {

            Setting defaultSetting = new Setting();

            defaultSetting.setNameApp("APV");
            defaultSetting.setNameDev("EBATA-ATIPO Brunel");
            defaultSetting.setVersion("1.0.0");
            defaultSetting.setTheme("bg-secondary");
            defaultSetting.setBodyTheme("bg-secondary");
            defaultSetting.setMenuTheme("bg-black");
            defaultSetting.setHeadTheme("bg-black");
            defaultSetting.setFootTheme("bg-black");
            defaultSetting.setTextColor("text-white");
            defaultSetting.setCurrency("USD");
            defaultSetting.setAddress("20 rue de Gamboma");
            defaultSetting.setEmail("contact@ecommerce.com");
            defaultSetting.setPhone("+33 07570000");
            defaultSetting.setLogo("default-logo.png");
            defaultSetting.setWidth(200);
            defaultSetting.setHeight(100);
            defaultSetting.setMaxDeposit(32);
            defaultSetting.setMaxSpaceRemove(2);

            settingRepository.save(defaultSetting);
        }

        /*
        * Réinitialiser les date de passagre pour le retrait
         */
        cardService.resetExpiredPassageDates();
    }

}