package io.qibas.sidating_app_be;

import io.qibas.sidating_app_be.model.Role;
import io.qibas.sidating_app_be.model.UserProfile;
import io.qibas.sidating_app_be.repository.RoleRepository;
import io.qibas.sidating_app_be.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.github.javafaker.Faker;
import com.github.javafaker.Name;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Locale;
import java.util.UUID;

@SpringBootApplication
@EnableJpaAuditing
public class SidatingAppBeApplication {

    public static void main(String[] args) {
        SpringApplication.run(SidatingAppBeApplication.class, args);
    }

    @Component
    public static class DataInitializer {

        @Autowired
        private RoleRepository roleRepository;

        @Autowired
        private UserProfileRepository userProfileRepository;

        @PostConstruct
        @Transactional
        public void initializeDefaultUsers() {
            try {
                // Create roles if not exist
                if (roleRepository.count() == 0) {
                    Role adminRole = new Role();
                    adminRole.setRoleName("Admin");
                    roleRepository.saveAndFlush(adminRole);

                    Role userRole = new Role();
                    userRole.setRoleName("User");
                    roleRepository.saveAndFlush(userRole);

                    System.out.println("✓ Roles created successfully");
                }

                // Create default users if not exist
                if (userProfileRepository.count() == 0) {
                    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
                    Role adminRole = roleRepository.findByRoleName("Admin").orElse(null);
                    Role userRole = roleRepository.findByRoleName("User").orElse(null);

                    // Admin user
                    UserProfile admin = new UserProfile();
                    admin.setId(UUID.randomUUID());
                    admin.setUsername("admin");
                    admin.setPassword(encoder.encode("admin123"));
                    admin.setName("Admin");
                    admin.setNickname("Admin");
                    admin.setEmail("admin@sidating.app");
                    admin.setPhoneNumber("0000000000");
                    admin.setRole(adminRole);
                    admin.setActive(true);
                    admin.setCreatedAt(LocalDateTime.now());
                    admin.setUpdatedAt(LocalDateTime.now());
                    userProfileRepository.saveAndFlush(admin);

                    // Regular user
                    UserProfile user = new UserProfile();
                    user.setId(UUID.randomUUID());
                    user.setUsername("user");
                    user.setPassword(encoder.encode("user123"));
                    user.setName("User");
                    user.setNickname("User");
                    user.setEmail("user@sidating.app");
                    user.setPhoneNumber("0000000001");
                    user.setRole(userRole);
                    user.setActive(true);
                    user.setCreatedAt(LocalDateTime.now());
                    user.setUpdatedAt(LocalDateTime.now());
                    userProfileRepository.saveAndFlush(user);

                    System.out.println("✓ Default users initialized successfully");
                }
            } catch (Exception e) {
                System.err.println("✗ Error initializing default users: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @Bean
    public CommandLineRunner createDummyData(UserProfileRepository userProfileRepository, RoleRepository roleRepository) {
        return args -> {
            try {
                System.out.println("Generating dummy user profiles...");
                
                Role userRole = roleRepository.findByRoleName("User").orElse(null);
                if (userRole == null) {
                    System.err.println("✗ User role not found. Skipping dummy data generation.");
                    return;
                }

                Faker faker = new Faker(Locale.of("id_ID"));
                BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

                for (int i = 0; i < 10; i++) {
                    Name name = faker.name();
                    
                    // Check if username already exists
                    String username = name.username() + "_" + i;
                    if (userProfileRepository.findByUsername(username) != null) {
                        continue;
                    }

                    UserProfile userProfile = new UserProfile();
                    userProfile.setId(UUID.randomUUID());
                    userProfile.setUsername(username);
                    userProfile.setPassword(encoder.encode("password123"));
                    userProfile.setName(name.fullName());
                    userProfile.setNickname(name.firstName());
                    userProfile.setEmail(name.username() + i + "@apap.id");
                    userProfile.setPhoneNumber(faker.phoneNumber().phoneNumber());
                    userProfile.setLocation(faker.address().fullAddress());
                    userProfile.setBio(faker.witcher().quote());
                    userProfile.setInterests(faker.witcher().school());
                    userProfile.setGender(i % 2 == 0 ? "MALE" : "FEMALE");
                    userProfile.setBirthdate(
                        faker.date().birthday(20, 25).toInstant()
                            .atZone(ZoneId.systemDefault()).toLocalDate()
                    );
                    userProfile.setRole(userRole);
                    userProfile.setActive(true);
                    userProfile.setCreatedAt(LocalDateTime.now());
                    userProfile.setUpdatedAt(LocalDateTime.now());

                    userProfileRepository.saveAndFlush(userProfile);
                }

                System.out.println("✓ Dummy user profiles generation complete (10 users created)");
            } catch (Exception e) {
                System.err.println("✗ Error generating dummy data: " + e.getMessage());
                e.printStackTrace();
            }
        };
    }
}