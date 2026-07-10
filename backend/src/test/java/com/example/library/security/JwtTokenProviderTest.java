package com.example.library.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenProviderTest {

    @Test
    void createTokenAndParseTokenShouldKeepLoginIdentity() {
        JwtTokenProvider provider = new JwtTokenProvider(
                "local-test-secret-key-must-be-long-enough",
                120
        );

        String token = provider.createToken(1L, "0911111111", "USER");
        CustomUserPrincipal principal = provider.parseToken(token);

        assertThat(principal.getUserId()).isEqualTo(1L);
        assertThat(principal.getUsername()).isEqualTo("0911111111");
        assertThat(principal.getRole()).isEqualTo("USER");
        assertThat(principal.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_USER");
    }

    @Test
    void constructorShouldRejectShortSecret() {
        assertThatThrownBy(() -> new JwtTokenProvider("short", 120))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("JWT_SECRET must be at least 32 bytes.");
    }
}
