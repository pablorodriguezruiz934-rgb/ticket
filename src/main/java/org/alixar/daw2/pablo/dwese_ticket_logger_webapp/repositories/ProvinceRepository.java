package org.alixar.daw2.pablo.dwese_ticket_logger_webapp.repositories;

import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.entities.Province;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProvinceRepository extends JpaRepository<Province,Long> {
    @Query("SELECT COUNT(r) > 0 FROM Province r WHERE r.code = :code AND r.id != :id")
    boolean existsProvinceByCodeAndNotId(@Param("code") String code, @Param("id") Long id);
    @Query("SELECT COUNT(r) > 0 FROM Province r WHERE r.code = :code")
    boolean existsProvinceByCode(@Param("code") String code);
}

