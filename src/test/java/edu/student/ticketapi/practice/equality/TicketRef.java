package edu.student.ticketapi.practice.equality;

public final class TicketRef {

    private final long id;

    public TicketRef(long id){
        this.id=id;
    }

    public long getId(){
        return id;
    }

    @Override
    public boolean equals(Object obj){
        if(this==obj){ //判断是不是同一个对象
            return true;
        }

        if(obj==null||getClass()!=obj.getClass()){ //排除 null 和不同类型的对象
            return false;
        }

        TicketRef other =(TicketRef) obj; //向下类型转换

        return this.id==other.id;
    }

    @Override
    public int hashCode(){
        return Long.hashCode(id); //因为我们规定了 ID 相同的对象相等，所以也应该根据 ID 计算哈希值
    }
}
