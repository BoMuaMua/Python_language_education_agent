package com.python_language_education_agent.mapper;

import com.python_language_education_agent.entity.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户数据访问 (JdbcTemplate)
 */
@Repository
public class UserMapper {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<User> rowMapper = (ResultSet rs, int rowNum) -> {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setPhone(rs.getString("phone"));
        user.setName(rs.getString("name"));
        user.setAge(rs.getObject("age", Integer.class));
        user.setGender(rs.getObject("gender", Integer.class));
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getObject("role", Integer.class));
        user.setPassword(rs.getString("password"));
        user.setCreateTime(rs.getObject("create_time", LocalDateTime.class));
        return user;
    };

    public UserMapper(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public User findByPhone(String phone) {
        String sql = "SELECT * FROM users WHERE phone = ?";
        List<User> users = jdbcTemplate.query(sql, rowMapper, phone);
        return users.isEmpty() ? null : users.get(0);
    }

    public User findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        List<User> users = jdbcTemplate.query(sql, rowMapper, email);
        return users.isEmpty() ? null : users.get(0);
    }

    public User findById(Integer userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        List<User> users = jdbcTemplate.query(sql, rowMapper, userId);
        return users.isEmpty() ? null : users.get(0);
    }

    public List<User> findAll() {
        String sql = "SELECT * FROM users";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public Integer insert(User user) {
        user.setCreateTime(LocalDateTime.now());
        String sql = "INSERT INTO users (phone, name, age, gender, email, role, password, create_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, user.getPhone(), user.getName(), user.getAge(), user.getGender(),
                user.getEmail(), user.getRole(), user.getPassword(), user.getCreateTime());
        return user.getUserId();
    }

    public int update(User user) {
        String sql = "UPDATE users SET phone = ?, name = ?, age = ?, gender = ?, email = ?, role = ?, password = ? WHERE user_id = ?";
        return jdbcTemplate.update(sql, user.getPhone(), user.getName(), user.getAge(), user.getGender(),
                user.getEmail(), user.getRole(), user.getPassword(), user.getUserId());
    }

    public boolean existsByPhone(String phone) {
        String sql = "SELECT COUNT(*) FROM users WHERE phone = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, phone);
        return count != null && count > 0;
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }
}