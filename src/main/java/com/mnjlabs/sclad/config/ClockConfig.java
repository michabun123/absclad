package com.mnjlabs.sclad.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
@EnableConfigurationProperties(TallyProperties.class)
public class ClockConfig {

    /** Warehouse-local clock: containers run in UTC, but times on the tally are Israel time. */
    @Bean
    public Clock clock(TallyProperties props) {
        return Clock.system(ZoneId.of(props.zone()));
    }
}
