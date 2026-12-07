package edu.student.ticketapi.repository;

import edu.student.ticketapi.domain.Ticket;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;

public class JdbcTicketRepository implements TicketRepository{

    private final JdbcTemplate jdbcTemplate;

    private final TicketRowMapper rowMapper=new TicketRowMapper();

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
}
