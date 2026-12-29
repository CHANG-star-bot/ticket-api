package edu.student.ticketapi.integration;

import edu.student.ticketapi.TicketApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest( //启动 Spring Boot 的应用上下文，让 Spring 创建测试所需的组件
        classes = TicketApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE //WebEnvironment.NONE 表示本次测试不需要启动 HTTP 服务器
)

@ActiveProfiles("test")
public class JdbcConnectionTest {

    @Autowired
    private JdbcTemplate jdbcTemplate; //pring 自动创建 JdbcTemplate 对象，再将它提供给我们的测试类，不需要自己 new

    @Test
    public void testConnection(){

        Integer result = jdbcTemplate.queryForObject(
                "SELECT 1", Integer.class
        );

        assertEquals(1, result.intValue());
    }

    @Test
    public void testConnectedToTestDatabase(){
        String result=jdbcTemplate.queryForObject("SELECT DATABASE()",String.class);

        assertEquals("ticket_learning_test",result);
    }
}
