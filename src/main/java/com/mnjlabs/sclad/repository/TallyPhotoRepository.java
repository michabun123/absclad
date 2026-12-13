package com.mnjlabs.sclad.repository;

import com.mnjlabs.sclad.domain.TallyPhoto;
import com.mnjlabs.sclad.dto.response.PhotoResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TallyPhotoRepository extends JpaRepository<TallyPhoto, Long> {

    /** Metadata only — the image bytes are not read. */
    @Query("""
            select new com.mnjlabs.sclad.dto.response.PhotoResponse(p.id, p.lineNo, p.caption, p.contentType,
                   p.sizeBytes, p.width, p.height, p.createdAt, p.createdBy)
            from TallyPhoto p where p.report.id = :reportId order by p.lineNo asc nulls last, p.id asc""")
    List<PhotoResponse> listByReport(@Param("reportId") Long reportId);

    /** With the image bytes, for PDF / Word export. */
    @Query("select p from TallyPhoto p where p.report.id = :reportId order by p.lineNo asc nulls last, p.id asc")
    List<TallyPhoto> findWithDataByReport(@Param("reportId") Long reportId);

    Optional<TallyPhoto> findByIdAndReportId(Long id, Long reportId);

    long countByReportId(Long reportId);
}
