package com.kaamkaaj.auth;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Reverse-OTP helpers: generate the one-time code shown in the prefilled WhatsApp message, and parse
 * incoming WhatsApp messages ("KAAMKAAJ LOGIN 4821") from the webhook.
 */
@Component
public class LoginMessageParser {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final Pattern pattern;
    private final String keyword;

    public LoginMessageParser(AuthProperties props) {
        this.keyword = props.loginKeyword().trim().toUpperCase(Locale.ROOT);
        this.pattern = Pattern.compile("^\\s*" + Pattern.quote(keyword) + "\\s+(\\d{4,6})\\s*$", Pattern.CASE_INSENSITIVE);
    }

    public String newCode() {
        return String.format("%04d", RANDOM.nextInt(10_000));
    }

    public String prefilledText(String code) {
        return keyword + " " + code;
    }

    /** Returns the code if the message is a login message, else empty (other messages go to support flows). */
    public Optional<String> extractCode(String messageText) {
        if (messageText == null) {
            return Optional.empty();
        }
        Matcher m = pattern.matcher(messageText);
        return m.matches() ? Optional.of(m.group(1)) : Optional.empty();
    }
}
