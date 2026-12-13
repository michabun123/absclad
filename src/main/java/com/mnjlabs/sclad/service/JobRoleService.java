package com.mnjlabs.sclad.service;

import com.mnjlabs.sclad.domain.JobRole;
import com.mnjlabs.sclad.dto.request.JobRoleRequest;
import com.mnjlabs.sclad.dto.response.JobRoleResponse;
import com.mnjlabs.sclad.exception.ConflictException;
import com.mnjlabs.sclad.exception.NotFoundException;
import com.mnjlabs.sclad.repository.EmployeeRepository;
import com.mnjlabs.sclad.repository.JobRoleRepository;
import com.mnjlabs.sclad.security.CurrentUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** "תפקידים" — job roles the admin can add, rename, re-order, deactivate and delete. */
@Service
@Transactional(readOnly = true)
public class JobRoleService {

    private static final Logger log = LoggerFactory.getLogger(JobRoleService.class);
    static final String NOT_FOUND = "error.jobRole.notFound";

    private final JobRoleRepository roles;
    private final EmployeeRepository employees;
    private final CurrentUser currentUser;

    public JobRoleService(JobRoleRepository roles, EmployeeRepository employees, CurrentUser currentUser) {
        this.roles = roles;
        this.employees = employees;
        this.currentUser = currentUser;
    }

    public List<JobRoleResponse> list() {
        Map<Long, Long> counts = new HashMap<>();
        employees.countPerRole().forEach(row -> counts.put((Long) row[0], (Long) row[1]));
        return roles.findAllByOrderBySortOrderAscNameAsc().stream()
                .map(r -> JobRoleResponse.of(r, counts.getOrDefault(r.getId(), 0L))).toList();
    }

    @Transactional
    public JobRoleResponse create(JobRoleRequest req) {
        String name = req.name().strip();
        if (roles.existsByNameIgnoreCase(name)) {
            throw new ConflictException("error.jobRole.exists", "Job role " + name + " already exists", name);
        }
        JobRole r = new JobRole();
        apply(req, r, name);
        if (req.sortOrder() == null) {
            r.setSortOrder(nextSortOrder());
        }
        JobRole saved = roles.save(r);
        log.info("Job role '{}' created by {}", saved.getName(), currentUser.username());
        return JobRoleResponse.of(saved, 0);
    }

    @Transactional
    public JobRoleResponse update(Long id, JobRoleRequest req) {
        JobRole r = find(id);
        String name = req.name().strip();
        if (roles.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ConflictException("error.jobRole.exists", "Job role " + name + " already exists", name);
        }
        apply(req, r, name);
        log.info("Job role {} '{}' updated by {}", id, name, currentUser.username());
        return JobRoleResponse.of(r, 0);
    }

    /** Employees keep their other roles; the link to this one is removed (ON DELETE CASCADE). */
    @Transactional
    public void delete(Long id) {
        JobRole r = find(id);
        roles.delete(r);
        log.info("Job role {} '{}' deleted by {}", id, r.getName(), currentUser.username());
    }

    JobRole find(Long id) {
        return roles.findById(id).orElseThrow(() -> new NotFoundException(NOT_FOUND, id));
    }

    private void apply(JobRoleRequest req, JobRole r, String name) {
        r.setName(name);
        r.setIcon(blankToNull(req.icon()));
        r.setReportField(req.reportField());
        if (req.sortOrder() != null) {
            r.setSortOrder(req.sortOrder());
        }
        if (req.active() != null) {
            r.setActive(req.active());
        }
    }

    private int nextSortOrder() {
        return roles.findAll().stream().mapToInt(JobRole::getSortOrder).max().orElse(0) + 10;
    }

    static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.strip();
    }
}
