package org.bookingsystem.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "booking")
public class BookingProperties {

    private int reservationTimeoutMinutes = 5;
    private int rateLimitingRequestsPerSecond = 10;
    private long lockTimeoutMs = 2000;
}