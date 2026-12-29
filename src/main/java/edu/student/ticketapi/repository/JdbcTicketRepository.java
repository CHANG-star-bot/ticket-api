package edu.student.ticketapi.repository;
import edu.student.ticketapi.query.TicketListItem;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.exception.InvalidInputException;
import edu.student.ticketapi.exception.TicketNotFoundException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.EmptyResultDataAccessException;

import java.sql.Connection;
import java.util.*;
import edu.student.ticketapi.domain.Baseline;
import edu.student.ticketapi.domain.TicketStatus;

import org.springframework.jdbc.support.KeyHolder;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;

@Repository
public class JdbcTicketRepository implements TicketRepository, TicketQueryRepository{

    private final JdbcTemplate jdbcTemplate;

    private final TicketRowMapper rowMapper=new TicketRowMapper();

    private final TicketListItemRowMapper listRowMapper =
            new TicketListItemRowMapper();

    public JdbcTicketRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate=jdbcTemplate;
    }

    @Override
    public Ticket findById(long id){

        String sql="SELECT * FROM tickets WHERE id = ?";

        //为什么需要 try-catch？
        //因为 queryForObject() 要求查询结果恰好有一行。如果没有查到对应工单，它会抛出 EmptyResultDataAccessException。
        //而原来的 MemoryTicketRepository 查不到数据时，会返回 null。
        //所以我们捕获这个特定异常并返回 null，保持两个 Repository 的行为一致。不要捕获所有异常，否则数据库连接失败也可能被误认为工单不存在。
        try{
            return jdbcTemplate.queryForObject(sql,rowMapper,id);
        }catch (EmptyResultDataAccessException e){
            return null;
        }
    }

    @Override
    public List<Ticket> findAll(){
        String sql="SELECT * FROM tickets ORDER BY id ASC";
        return jdbcTemplate.query(sql,rowMapper);
    }

    @Override
    public void save(Ticket ticket) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public Ticket create(String title,String description){
        String normalizedTitle=Baseline.normalizeTitle(title);
        String normalizedDescription=description==null?"":description;

        if(normalizedDescription.length()>1000){
            throw new InvalidInputException("Description too long");
        }

        String sql="INSERT INTO tickets (title,description,status) VALUES (?,?,?)";

        KeyHolder keyHolder=new GeneratedKeyHolder(); //KeyHolder 获取自动生成的主键,可以理解成一个专门用于接收数据库生成主键的容器

        int rows=jdbcTemplate.update(Connection->{ //Lambda 表达式，Spring 提供连接，我们负责准备 SQL
            //rows是SQL 影响的行数
            PreparedStatement ps=Connection.prepareStatement(
                    sql,
                    Statement.RETURN_GENERATED_KEYS //要求 JDBC 返回生成的主键
            );
            //使用参数绑定，可以让 SQL 语句结构与用户输入的数据分离。即使用户输入了单引号等特殊字符，也不会因此改变 SQL 的语义。
            ps.setString(1,normalizedTitle); //绑定 normalizedTitle,对应第一个问号
            ps.setString(2,normalizedDescription);
            ps.setString(3,"OPEN");

            return ps; //将准备好的 SQL 对象交给 JdbcTemplate 执行
        },keyHolder);

        Number key=keyHolder.getKey(); //KeyHolder 获取自动生成的主键，是数据库生成的主键信息

        if(rows!=1||key==null||key.longValue()<=0){
            throw new DataRetrievalFailureException("Failed to create ticket or retrieve generated ID");
        }

        long id=key.longValue(); //将 Number 转换成 long

        return new Ticket(id,normalizedTitle,normalizedDescription);
    }

    @Override
    public void updateStatus(long id,TicketStatus status){
        String sql="UPDATE tickets SET status=? WHERE id=?";

        int rows = jdbcTemplate.update(sql, status.name(), id);

        if(rows==0) throw new TicketNotFoundException("Ticket not found");
    }

    @Override
    public void updateTitle(long id,String title){
        String sql="UPDATE tickets SET title=? WHERE id=?";

        int rows =jdbcTemplate.update(sql,title,id);

        if(rows==0) throw new TicketNotFoundException("Ticket not found");
    }

    private void appendSearchConditions(
            StringBuilder sql,
            List<Object> params,
            TicketStatus status,
            String keyword
    ) {
        String cleanKeyword=keyword ==null? "" :keyword.trim().toLowerCase(Locale.ROOT);//- Locale.ROOT：避免 Java 的大小写转换受到系统语言环境影响。

        if(status!=null){
            sql.append(" AND t.status = ?");
            params.add(status.name());
        }

        if(!cleanKeyword.isEmpty()){
            sql.append(" AND INSTR(CAST(LOWER(t.title) AS BINARY), ?) > 0 ");
            params.add(cleanKeyword);
            //- LOWER(title)：将标题转换成小写。
            //- CAST(... AS BINARY)：按照字节比较，避免数据库默认排序规则带来的额外等价匹配。
            //- INSTR()：检查是否包含指定关键词。
        }
    }

    @Override
    public List<Ticket> searchTicket(
            TicketStatus status,
            String keyword
    ) {
        StringBuilder sql = new StringBuilder(
                "SELECT t.* FROM tickets t WHERE 1=1"
        );

        List<Object> params = new ArrayList<>();

        appendSearchConditions(sql, params, status, keyword);

        sql.append(" ORDER BY t.id ASC");

        return jdbcTemplate.query(
                sql.toString(),
                rowMapper,
                params.toArray()
        );
    }

    @Override
    public List<TicketListItem> searchTicketList(
            TicketStatus status,
            String keyword
    ) {
        StringBuilder sql = new StringBuilder("""
            SELECT
                t.id,
                t.title,
                t.description,
                t.status,
                t.reporter_id,
                r.name AS reporter_name,
                t.assignee_id,
                a.name AS assignee_name
            FROM tickets t
            LEFT JOIN users r
                ON t.reporter_id = r.id
            LEFT JOIN users a
                ON t.assignee_id = a.id
            WHERE 1=1
            """);

        List<Object> params = new ArrayList<>();

        appendSearchConditions(sql, params, status, keyword);

        sql.append(" ORDER BY t.id ASC");

        return jdbcTemplate.query(
                sql.toString(),
                listRowMapper,
                params.toArray()
        );
    }
}
