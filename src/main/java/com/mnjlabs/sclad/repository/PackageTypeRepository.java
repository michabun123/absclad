package com.mnjlabs.sclad.repository;

import com.mnjlabs.sclad.domain.PackageType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PackageTypeRepository extends JpaRepository<PackageType, Long> {

    List<PackageType> findAllByOrderBySortOrderAscCodeAsc();

    List<PackageType> findByActiveTrueOrderBySortOrderAscCodeAsc();

    boolean existsByCodeIgnoreCase(String code);

    /** Report lines that use the type — such a type can only be deactivated, not deleted. */
    @Query("select count(l) from TallyLine l where upper(l.packageType) = upper(:code)")
    long countLinesUsing(@Param("code") String code);
}
