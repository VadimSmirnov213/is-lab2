package ru.itmo.citysystem.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.itmo.citysystem.domain.AppUser;
import ru.itmo.citysystem.domain.Role;
import ru.itmo.citysystem.repository.AppUserRepository;

@Configuration
@Profile("local")
public class DataInitializer {
    @Bean
    CommandLineRunner seedUsers(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!appUserRepository.existsByUsernameIgnoreCase("admin")) {
                appUserRepository.save(new AppUser("admin", passwordEncoder.encode("admin"), Role.ADMIN));
            }
            if (!appUserRepository.existsByUsernameIgnoreCase("user")) {
                appUserRepository.save(new AppUser("user", passwordEncoder.encode("user"), Role.USER));
            }
        };
    }
}
