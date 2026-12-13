package com.mnjlabs.sclad.repository;

import com.mnjlabs.sclad.domain.TallyReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** {@code q} must be non-null and lower-case; an empty string matches every report. */
public interface TallyReportRepository extends JpaRepository<TallyReport, Long> {

    @Query("""
            select r from TallyReport r
            where lower(r.containerNumber) like concat('%', :q, '%')
               or lower(r.vesselName)      like concat('%', :q, '%')
               or lower(r.customer)        like concat('%', :q, '%')
               or lower(r.manifest)        like concat('%', :q, '%')
            """)
    Page<TallyReport> search(@Param("q") String query, Pageable pageable);
}
