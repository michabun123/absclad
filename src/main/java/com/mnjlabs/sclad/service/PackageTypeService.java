package com.mnjlabs.sclad.service;

import com.mnjlabs.sclad.domain.PackageType;
import com.mnjlabs.sclad.dto.request.PackageTypeRequest;
import com.mnjlabs.sclad.dto.response.PackageTypeResponse;
import com.mnjlabs.sclad.exception.ConflictException;
import com.mnjlabs.sclad.exception.NotFoundException;
import com.mnjlabs.sclad.repository.PackageTypeRepository;
import com.mnjlabs.sclad.security.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/** "סוגי אריזה" — managed by the admin; report lines store the code. */
@Service
@Transactional(readOnly = true)
public class PackageTypeService {

    private static final Logger log = LoggerFactory.getLogger(PackageTypeService.class);

    private final PackageTypeRepository types;
    private final CurrentUser currentUser;

    public PackageTypeService(PackageTypeRepository types, CurrentUser currentUser) {
        this.types = types;
        this.currentUser = currentUser;
    }

    public List<PackageTypeResponse> list() {
        return types.findAllByOrderBySortOrderAscCodeAsc().stream().map(PackageTypeResponse::of).toList();
    }

    /** Offered in the form's drop-down. */
    public List<PackageTypeResponse> active() {
        return types.findByActiveTrueOrderBySortOrderAscCodeAsc().stream().map(PackageTypeResponse::of).toList();
    }

    /** Any known code is accepted on a line — also a deactivated one, so older reports stay editable. */
    public boolean isKnown(String code) {
        return code != null && types.existsByCodeIgnoreCase(code.strip());
    }

    public String activeCodes() {
        return String.join(", ", active().stream().map(PackageTypeResponse::code).toList());
    }

    @Transactional
    public PackageTypeResponse create(PackageTypeRequest req) {
        String code = req.code().strip().toUpperCase(Locale.ROOT);
        if (types.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("error.packageType.exists", "Package type " + code + " already exists", code);
        }
        PackageType p = new PackageType();
        p.setCode(code);
        apply(req, p);
        if (req.sortOrder() == null) {
            p.setSortOrder(types.findAll().stream().mapToInt(PackageType::getSortOrder).max().orElse(0) + 10);
        }
        PackageType saved = types.save(p);
        log.info("Package type {} created by {}", code, currentUser.username());
        return PackageTypeResponse.of(saved);
    }

    /** The code cannot change (report lines refer to it); everything else can. */
    @Transactional
    public PackageTypeResponse update(Long id, PackageTypeRequest req) {
        PackageType p = find(id);
        apply(req, p);
        log.info("Package type {} updated by {}", p.getCode(), currentUser.username());
        return PackageTypeResponse.of(p);
    }

    @Transactional
    public void delete(Long id) {
        PackageType p = find(id);
        long used = types.countLinesUsing(p.getCode());
        if (used > 0) {
            throw new ConflictException("error.packageType.inUse", "Package type " + p.getCode() + " is used on "
                    + used + " lines", p.getCode(), String.valueOf(used));
        }
        types.delete(p);
        log.info("Package type {} deleted by {}", p.getCode(), currentUser.username());
    }

    private PackageType find(Long id) {
        return types.findById(id).orElseThrow(() -> new NotFoundException("error.packageType.notFound", id));
    }

    private static void apply(PackageTypeRequest req, PackageType p) {
        p.setName(JobRoleService.blankToNull(req.name()));
        p.setNameEn(JobRoleService.blankToNull(req.nameEn()));
        p.setNameRu(JobRoleService.blankToNull(req.nameRu()));
        p.setIcon(JobRoleService.blankToNull(req.icon()));
        p.setDefaultQty(req.defaultQty());
        if (req.sortOrder() != null) {
            p.setSortOrder(req.sortOrder());
        }
        if (req.active() != null) {
            p.setActive(req.active());
        }
    }
}
