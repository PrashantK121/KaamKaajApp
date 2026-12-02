package com.kaamkaaj.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LoginMessageParserTest {

    private final LoginMessageParser parser =
            new LoginMessageParser(new AuthProperties(300, false, "KAAMKAAJ LOGIN", null));

    @Test
    void extractsCodeFromLoginMessage() {
        assertThat(parser.extractCode("KAAMKAAJ LOGIN 4821")).contains("4821");
        assertThat(parser.extractCode("  kaamkaaj login 0042 ")).contains("0042");
    }

    @Test
    void ignoresOtherMessages() {
        assertThat(parser.extractCode("Namaste, mujhe plumber chahiye")).isEmpty();
        assertThat(parser.extractCode("KAAMKAAJ LOGIN abcd")).isEmpty();
    }

    @Test
    void newCodeRoundTrips() {
        String code = parser.newCode();
        assertThat(code).hasSize(4);
        assertThat(parser.extractCode(parser.prefilledText(code))).contains(code);
    }
}
