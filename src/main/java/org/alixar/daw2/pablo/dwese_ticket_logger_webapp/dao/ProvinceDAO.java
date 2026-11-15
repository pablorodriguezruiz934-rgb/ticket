package org.alixar.daw2.pablo.dwese_ticket_logger_webapp.dao;

import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.entity.Province;

import java.sql.SQLException;
import java.util.List;

public interface ProvinceDAO {
    List<Province> listAllProvinces() throws SQLException;

    void insertProvince(Province province) throws SQLException;

    void updateProvince(Province province) throws SQLException;

    void deleteProvince(Long id) throws SQLException;

    Province getProvinceById(Long id) throws SQLException;

    boolean existsProvinceByCode(String code) throws SQLException;

    boolean existsProvinceByCodeAndNotId(String code, Long id) throws SQLException;
}
