package com.retailhub.infrastructure.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordConfigTest {

    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder = new PasswordConfig().passwordEncoder();
    }

    @Test
    void shouldEncodePassword() {
        String rawPassword = "RetailHub@123";

        String encodedPassword =
                passwordEncoder.encode(rawPassword);

        assertThat(encodedPassword)
                .isNotEqualTo(rawPassword)
                .startsWith("$2");
    }

    @Test
    void shouldGenerateDifferentHashForSamePassword() {
        String rawPassword = "RetailHub@123";

        String firstHash =
                passwordEncoder.encode(rawPassword);

        String secondHash =
                passwordEncoder.encode(rawPassword);

        assertThat(firstHash).isNotEqualTo(secondHash);
    }

    @Test
    void shouldMatchCorrectPassword() {
        String rawPassword = "RetailHub@123";

        String encodedPassword =
                passwordEncoder.encode(rawPassword);

        assertThat(
                passwordEncoder.matches(
                        rawPassword,
                        encodedPassword
                )
        ).isTrue();
    }

    @Test
    void shouldRejectIncorrectPassword() {
        String encodedPassword =
                passwordEncoder.encode("RetailHub@123");

        assertThat(
                passwordEncoder.matches(
                        "WrongPassword",
                        encodedPassword
                )
        ).isFalse();
    }
}