package com.agrolink.shared.seed;

import com.agrolink.product.entity.ProductDefinition;
import com.agrolink.product.entity.ProductItem;
import com.agrolink.product.repository.ProductDefinitionRepository;
import com.agrolink.product.repository.ProductItemRepository;
import com.agrolink.user.entity.Role;
import com.agrolink.user.entity.RoleName;
import com.agrolink.user.entity.User;
import com.agrolink.user.repository.RoleRepository;
import com.agrolink.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Seeds initial roles, demo users (admin, proveedor, agricultor) and a few products.
 * Idempotent: only inserts missing rows.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final ProductDefinitionRepository definitionRepository;
    private final ProductItemRepository itemRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${agrolink.seed.enabled:true}")
    private boolean enabled;

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled) return;

        log.info("Running AgroLink data seeder...");
        for (RoleName rn : RoleName.values()) {
            roleRepository.findByName(rn).orElseGet(() -> roleRepository.save(Role.builder().name(rn).build()));
        }

        User admin    = ensureUser("admin@agrolink.com",     "Admin AgroLink",          "Admin123!",    null,             RoleName.ADMIN);
        User provider = ensureUser("proveedor@agrolink.com", "Insumos del Valle SRL",   "Proveedor1!",  "5491100000001",  RoleName.PROVEEDOR);
        ensureUser("agricultor@agrolink.com", "Juan Agricultor",         "Agricultor1!", "5491100000002",  RoleName.AGRICULTOR);

        if (definitionRepository.count() == 0) {
            ProductDefinition maiz = definitionRepository.save(ProductDefinition.builder()
                    .name("Maiz Hibrido Premium")
                    .category("Semillas")
                    .description("Semilla de maiz hibrido de alto rendimiento, resistente a sequia.")
                    .suggestedPrice(new BigDecimal("180.00"))
                    .imageUrl("https://images.unsplash.com/photo-1601498442862-7d4ec1b6f72e?w=800")
                    .providerId(provider.getId())
                    .build());

            ProductDefinition fert = definitionRepository.save(ProductDefinition.builder()
                    .name("Fertilizante NPK 15-15-15")
                    .category("Fertilizantes")
                    .description("Fertilizante balanceado para cultivos extensivos. Bolsa 50 kg.")
                    .suggestedPrice(new BigDecimal("95.00"))
                    .imageUrl("https://diproagro.com/wp-content/uploads/2021/06/SLIDE-TRIPLE15-03-SECCION-MOV.jpg")
                    .providerId(provider.getId())
                    .build());

            ProductDefinition herb = definitionRepository.save(ProductDefinition.builder()
                    .name("Herbicida Glifosato 48%")
                    .category("Agroquimicos")
                    .description("Herbicida no selectivo de amplio espectro. Bidon 20 L.")
                    .suggestedPrice(new BigDecimal("210.00"))
                    .imageUrl("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSRPO2XFSIX8ToX6gfLeKV2UHkUxyBFPhi8tQ&s")
                    .providerId(provider.getId())
                    .build());

            itemRepository.save(ProductItem.builder().definition(maiz)
                    .price(new BigDecimal("175.00")).stock(120).batch("MZ-2025-01")
                    .expirationDate(LocalDate.now().plusYears(2)).build());
            itemRepository.save(ProductItem.builder().definition(fert)
                    .price(new BigDecimal("92.50")).stock(80).batch("FT-2025-04")
                    .expirationDate(LocalDate.now().plusYears(3)).build());
            itemRepository.save(ProductItem.builder().definition(herb)
                    .price(new BigDecimal("205.00")).stock(40).batch("HB-2025-02")
                    .expirationDate(LocalDate.now().plusYears(2)).build());
        }
        log.info("Seed complete.");
    }

    private User ensureUser(String email, String fullName, String password, String phone, RoleName role) {
        return userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            Role r = roleRepository.findByName(role).orElseThrow();
            Set<Role> roles = new HashSet<>();
            roles.add(r);
            return userRepository.save(User.builder()
                    .fullName(fullName)
                    .email(email)
                    .passwordHash(passwordEncoder.encode(password))
                    .phone(phone)
                    .businessName(role == RoleName.PROVEEDOR ? fullName : null)
                    .active(true)
                    .roles(roles)
                    .build());
        });
    }
}
