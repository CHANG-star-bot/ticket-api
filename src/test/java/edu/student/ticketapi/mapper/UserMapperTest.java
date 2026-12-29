package edu.student.ticketapi.mapper;

import edu.student.ticketapi.TicketApplication;
import edu.student.ticketapi.domain.User;
import edu.student.ticketapi.domain.UserRole;
import edu.student.ticketapi.mapper.UserMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = TicketApplication.class)
@ActiveProfiles("test")
@Transactional
class UserMapperTest {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;
    private Long testUserId;
    private final String testName = "TestUser";
    private final UserRole testRole = UserRole.STUDENT;

    @BeforeEach
    void setUp() {
        // 1. 确认连接的是测试数据库
        String database = jdbcTemplate.queryForObject(
                "SELECT DATABASE()",
                String.class
        );

        assertEquals("ticket_learning_test", database);

        // 2. 准备 SQL 和主键容器
        String sql = "INSERT INTO users (name, role) VALUES (?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        // 3. 插入测试用户
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, testName);
            ps.setString(2, testRole.name());

            return ps;
        }, keyHolder);

        // 4. 获取数据库生成的 ID
        assertNotNull(keyHolder.getKey());
        testUserId = keyHolder.getKey().longValue();
    }

    @Test
    void shouldUseTestDatabase() {
        String database = jdbcTemplate.queryForObject(
                "SELECT DATABASE()",
                String.class
        );

        assertEquals("ticket_learning_test", database);
    }

    @Test
    void shouldFindUserById() {
        User user = userMapper.findById(testUserId);

        assertNotNull(user);

        System.out.println(user.getId());
        System.out.println(user.getName());
        System.out.println(user.getRole());
    }

    @Test
    void shouldFindAllUsers() {
        List<User> users = userMapper.findAll();

        assertFalse(users.isEmpty());

        assertTrue(users.stream().anyMatch(user ->
                testUserId.equals(user.getId())
                        && testName.equals(user.getName())
                        && testRole == user.getRole()
        ));
    }

    @Test
    void shouldReturnNullWhenUserNotFound() {
        User user = userMapper.findById(-1L);

        assertNull(user);
    }

    @Test
    void shouldReturnSameResultAsJdbcTemplate() {
        Long id = testUserId;

        // 方式一：MyBatis
        User mybatisUser = userMapper.findById(id);

        // 方式二：JdbcTemplate
        User jdbcUser = jdbcTemplate.queryForObject(
                "SELECT id, name, role FROM users WHERE id = ?",
                (rs, rowNum) -> {
                    User u = new User();
                    u.setId(rs.getLong("id"));
                    u.setName(rs.getString("name"));
                    u.setRole(
                            UserRole.valueOf(rs.getString("role"))
                    );
                    return u;
                },
                id
        );

        // 比较两种查询结果
        assertNotNull(mybatisUser);
        assertNotNull(jdbcUser);

        assertEquals(jdbcUser.getId(), mybatisUser.getId());
        assertEquals(jdbcUser.getName(), mybatisUser.getName());
        assertEquals(jdbcUser.getRole(), mybatisUser.getRole());
    }

    @Test
    void shouldCompareMissingUserBehavior() {
        Long id = -1L;

        // MyBatis：直接返回 null
        assertNull(userMapper.findById(id));

        // JdbcTemplate：抛出异常
        assertThrows(
                EmptyResultDataAccessException.class,
                () -> jdbcTemplate.queryForObject(
                        "SELECT id FROM users WHERE id = ?",
                        Long.class,
                        id
                )
        );
    }
}