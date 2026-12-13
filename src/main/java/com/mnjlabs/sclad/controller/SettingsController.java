package com.mnjlabs.sclad.controller;

import com.mnjlabs.sclad.config.TallyProperties;
import com.mnjlabs.sclad.dto.response.PackageTypeResponse;
import com.mnjlabs.sclad.service.PackageTypeService;
import com.mnjlabs.sclad.mail.ReportMailService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Settings the UI needs to build the tally table (active package types, columns, default quantity, photo limit). */
@RestController
@RequestMapping("/api/v1/settings")
public class SettingsController {

    public record Settings(List<PackageTypeResponse> packageTypes, int defaultQtyPerLoad, int minColumns, int maxColumns,
                           int maxPhotos, LocalDate today, boolean mailEnabled) {
    }

    private final TallyProperties props;
    private final Clock clock;
    private final ReportMailService mail;
    private final PackageTypeService packageTypes;

    public SettingsController(TallyProperties props, Clock clock, ReportMailService mail, PackageTypeService packageTypes) {
        this.props = props;
        this.clock = clock;
        this.mail = mail;
        this.packageTypes = packageTypes;
    }

    @GetMapping
    public Settings get() {
        return new Settings(packageTypes.active(), props.defaultQtyPerLoad(), props.minColumns(), props.maxColumns(),
                props.maxPhotos(), LocalDate.now(clock), mail.enabled());
    }
}
