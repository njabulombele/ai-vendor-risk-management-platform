package com.vrm.userservice.config;

import com.vrm.userservice.domain.entity.User;
import com.vrm.userservice.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@platform.com")) {
            userRepository.save(User.builder()
                    .email("admin@platform.com")
                    .password(passwordEncoder.encode("admin123"))
                    .firstName("System")
                    .lastName("Admin")
                    .role(User.Role.ADMIN)
                    .department("IT")
                    .active(true)
                    .build());
            log.info("Default admin user created: admin@platform.com");
        }

        if (!userRepository.existsByEmail("analyst@platform.com")) {
            userRepository.save(User.builder()
                    .email("analyst@platform.com")
                    .password(passwordEncoder.encode("analyst123"))
                    .firstName("Risk")
                    .lastName("Analyst")
                    .role(User.Role.RISK_ANALYST)
                    .department("Risk Management")
                    .active(true)
                    .build());
            log.info("Default analyst user created: analyst@platform.com");
        }

        if (!userRepository.existsByEmail("compliance@platform.com")) {
            userRepository.save(User.builder()
                    .email("compliance@platform.com")
                    .password(passwordEncoder.encode("compliance123"))
                    .firstName("Compliance")
                    .lastName("Officer")
                    .role(User.Role.COMPLIANCE_OFFICER)
                    .department("Compliance")
                    .active(true)
                    .build());
            log.info("Default compliance officer created: compliance@platform.com");
        }
    }
}
