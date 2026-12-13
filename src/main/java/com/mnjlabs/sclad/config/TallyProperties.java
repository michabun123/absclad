package com.mnjlabs.sclad.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Tally settings that change without a code change (application.yml or environment variables).
 * Package types, employees and job roles are managed by the admin in the app (database), not here.
 *
 * @param defaultQtyPerLoad packages per load/pallet suggested for a new line when its package type has no own default
 * @param minColumns        count columns always shown (paper form: 10)
 * @param maxColumns        upper limit; columns are added automatically as loads come in
 * @param zone              time zone for automatic start/end times and dates (the warehouse, not the server)
 * @param maxPhotos         damage photos per report
 */
@Validated
@ConfigurationProperties(prefix = "sclad.tally")
public record TallyProperties(
        @Min(1) @Max(10_000) int defaultQtyPerLoad,
        @Min(1) @Max(50) int minColumns,
        @Min(1) @Max(100) int maxColumns,
        @NotBlank String zone,
        @Min(0) @Max(200) int maxPhotos
) {
    public TallyProperties {
        if (maxColumns < minColumns) {
            throw new IllegalArgumentException("sclad.tally.max-columns must be >= min-columns");
        }
    }
}
