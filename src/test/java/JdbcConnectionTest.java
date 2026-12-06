import edu.student.ticketapi.TicketApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest( //启动 Spring Boot 的应用上下文，让 Spring 创建测试所需的组件
        classes = TicketApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE //WebEnvironment.NONE 表示本次测试不需要启动 HTTP 服务器
)
public class JdbcConnectionTest {

    @Autowired
    private JdbcTemplate jdbcTemplate; //pring 自动创建 JdbcTemplate 对象，再将它提供给我们的测试类，不需要自己 new

    @Test
    public void testConnection(){

        Long count=jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM tickets",
                Long.class); //两个参数分别是需要执行的 SQL 语句，以及希望获得的 Java 数据类型
        System.out.println("工单数量："+count);
        assertEquals(Long.valueOf(5), count);
    }
}
