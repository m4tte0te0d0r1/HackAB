package it.unicam.hackhub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class HackHubApplication {
    public static void main(String[] args) {
        SpringApplication.run(HackHubApplication.class, args);
    }

    @Bean @Profile("!demo")
    Clock orologio() { return Clock.tickMillis(ZoneOffset.UTC); }

    @Bean @Profile("demo")
    OrologioDemo simulazione() { return new OrologioDemo(Instant.now()); }
}
