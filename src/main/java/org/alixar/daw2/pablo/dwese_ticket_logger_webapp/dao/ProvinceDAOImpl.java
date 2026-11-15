package org.alixar.daw2.pablo.dwese_ticket_logger_webapp.dao;

import org.alixar.daw2.pablo.dwese_ticket_logger_webapp.entity.Province;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ProvinceDAOImpl implements ProvinceDAO {

    private final JdbcTemplate jdbcTemplate;

    public ProvinceDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @Override
    public List<Province> listAllProvinces() {
        String sql = "SELECT * FROM provinces";
        List<Province> provinces = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Province.class));
        return provinces;
    }


    @Override
    public void insertProvince(Province province) {
        String sql = "INSERT INTO provinces (code, name, id_region) VALUES (?, ?, ?)";
        int rowsAffected = jdbcTemplate.update(sql, province.getCode(), province.getName(), province.getId_region());
    }


    @Override
    public void updateProvince(Province province) {
        String sql = "UPDATE provinces SET code = ?, name = ?, id_region = ? WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql, province.getCode(), province.getName(), province.getId_region(), province.getId());
    }


    @Override
    public void deleteProvince(Long id) {
        String sql = "DELETE FROM provinces WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql, id);
    }


    @Override
    public Province getProvinceById(Long id) {
        String sql = "SELECT * FROM provinces WHERE id = ?";
        try {
            Province province = jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(Province.class), id);
            return province;
        } catch (Exception e) {
            return null;
        }
    }


    @Override
    public boolean existsProvinceByCode(String code) {
        String sql = "SELECT COUNT(*) FROM provinces WHERE UPPER(code) = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, code.toUpperCase());
        boolean exists = count != null && count > 0;
        return exists;
    }


    @Override
    public boolean existsProvinceByCodeAndNotId(String code, Long id) {
        String sql = "SELECT COUNT(*) FROM provinces WHERE UPPER(code) = ? AND id != ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, code.toUpperCase(), id);
        boolean exists = count != null && count > 0;
        return exists;
    }
}
