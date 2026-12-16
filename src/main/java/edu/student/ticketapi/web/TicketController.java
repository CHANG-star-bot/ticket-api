package edu.student.ticketapi.web;

import edu.student.ticketapi.domain.Ticket;
import edu.student.ticketapi.domain.TicketStatus;
import edu.student.ticketapi.exception.TicketNotFoundException;
import edu.student.ticketapi.service.TicketService;

import edu.student.ticketapi.web.dto.CreateTicketRequest;
import edu.student.ticketapi.web.dto.UpdateTicketStatusRequest;
import edu.student.ticketapi.web.dto.UpdateTicketTitleRequest;
import org.apache.coyote.Request;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TicketController {

    private final TicketService service;

    public TicketController(TicketService service){
        this.service=service;
    }

    @GetMapping("/tickets/{id}")
    public ResponseEntity<Ticket> getTicket(@PathVariable("id") long id){
        Ticket ticket=service.getTicket(id);
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/tickets")
    public ResponseEntity<Ticket> createTicket(@RequestBody CreateTicketRequest request){ //告诉 Spring MVC 从 HTTP 请求体获取方法参数/它就会借助Jackson，将JSON转换成CreateTicketRequest对象。
        String title=request.getTitle();
        String description=request.getDescription();
        Ticket ticket= service.createTicket(title,description);
        return ResponseEntity.status(201).body(ticket);
    }

    @GetMapping("/tickets")
    public ResponseEntity<List<Ticket>> searchTicket(
            //Spring MVC 获取查询参数，并自动将字符串转换为枚举类型。
            @RequestParam(value="status",required = false) //工单系统允许用户不输入关键词，也就是查询全部工单
            TicketStatus status,//Spring MVC 可以自动将字符串 "OPEN" 转换成对应的枚举值 TicketStatus.OPEN。这里不需要 Jackson，也不需要 DTO
            @RequestParam(value="keyword",required = false)
            String keyword
    ){
        List<Ticket> tickets=service.searchTicket(status,keyword);
        return ResponseEntity.status(200).body(tickets); //返回 HTTP 200，Jackson 将 List<Ticket> 序列化为 JSON 数组
    }

    @PutMapping("/tickets/{id}/status")
    public ResponseEntity<Ticket> updateTicketStatus(
            @PathVariable("id") long id,
            @RequestBody UpdateTicketStatusRequest request){
        TicketStatus status=request.getStatus();
        Ticket ticket=service.updateStatus(id,status);
        return ResponseEntity.status(200).body(ticket);
    }

    @PutMapping("/tickets/{id}/title")
    public ResponseEntity<Ticket> updateTicketTitle(
            @PathVariable("id") long id,
            @RequestBody UpdateTicketTitleRequest request){
        String title= request.getTitle();
        Ticket ticket=service.updateTitle(id,title);
        return ResponseEntity.status(200).body(ticket);
    }
}
