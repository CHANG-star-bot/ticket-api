package edu.student.ticketapi.practice.generics;



import java.util.List;

public class PageResult<T> {
    private final int page; //当前页码
    private final int size; //每页容量
    private final long total; //总记录数
    private final List<T> items; //当前页数据
    public PageResult(int page, int size, long total, List<T> items) {
        if(page<=0||size<=0||total<0||items==null) throw new IllegalArgumentException("数值异常");
        this.page=page;
        this.size=size;
        this.total=total;
        this.items=items;
    }

    public int getPage(){
        return page;
    }

    public int getSize(){
        return size;
    }

    public long getTotal(){
        return total;
    }

    public List<T> getItems(){
        return items;
    }

    public long getTotalPages() {
        long totalPage=total/size;
        if(total%size>0) return totalPage+1;
        return totalPage;
    }
}
