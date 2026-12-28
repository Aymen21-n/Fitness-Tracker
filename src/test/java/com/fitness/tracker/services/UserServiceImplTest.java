package com.fitness.tracker.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fitness.tracker.entities.User;
import com.fitness.tracker.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class UserServiceImplTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registerTrimsUsernameNormalizesEmailAndEncodesPassword() {
        User user = userService.register("  runner  ", "  RUNNER@example.com ", "secret123");

        assertThat(user.getId()).isNotNull();
        assertThat(user.getUsername()).isEqualTo("runner");
        assertThat(user.getEmail()).isEqualTo("runner@example.com");
        assertThat(passwordEncoder.matches("secret123", user.getPassword())).isTrue();
        assertThat(user.getCreatedAt()).isNotNull();
    }

    @Test
    void registerRejectsMissingValuesAndDuplicateIdentity() {
        assertThatThrownBy(() -> userService.register(" ", "a@example.com", "secret123"))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Username is required.");
        assertThatThrownBy(() -> userService.register("runner", " ", "secret123"))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Email is required.");
        assertThatThrownBy(() -> userService.register("runner", "a@example.com", ""))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Password is required.");

        userService.register("runner", "a@example.com", "secret123");
        assertThatThrownBy(() -> userService.register("runner", "b@example.com", "secret123"))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Username already exists.");
        assertThatThrownBy(() -> userService.register("other", "A@example.com", "secret123"))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Email already exists.");
    }

    @Test
    void findByIdAndUsernameReturnUserOrNull() {
        User saved = userService.register("runner", "runner@example.com", "secret123");

        assertThat(userService.findById(saved.getId())).isEqualTo(saved);
        assertThat(userService.findByUsername(" runner ")).isEqualTo(saved);
        assertThat(userService.findById(null)).isNull();
        assertThat(userService.findById(-1L)).isNull();
        assertThat(userService.findByUsername(null)).isNull();
        assertThat(userService.findByUsername("unknown")).isNull();
        assertThat(userRepository.count()).isEqualTo(1);
    }
}
