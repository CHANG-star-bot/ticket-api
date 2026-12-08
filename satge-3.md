# Stage 3 — MySQL 持久化阶段验收

## 已完成功能

- 实现 JDBC 数据库读取、写入及状态更新。
- 使用 RowMapper 完成数据库记录与 Java 对象的映射。
- 使用 PreparedStatement 绑定 SQL 参数。
- 使用 KeyHolder 获取 MySQL 自动生成的主键。
- 重构 Repository 接口及 Service 层。
- 将 Spring 运行时存储切换为 JdbcTicketRepository。
- 保留 MemoryTicketRepository 用于业务单元测试。

## 验收结果

- POST /tickets：201，成功创建 ID 为 22 的工单。
- GET /tickets/22：200，成功查询工单。
- 组合条件查询：200，筛选结果符合预期。
- PUT /tickets/22/status：200，成功更新为 IN_PROGRESS。
- 不存在的工单：404。
- 非法状态操作：409。
- 空白标题：已有单元测试，本轮 HTTP 未重复验证。
- MySQL 数据核对：通过（个人实测确认）。
- Java 服务重启后数据持久化：通过（个人实测确认）。
- 完整回归测试：通过（具体测试数量待补录）。

## 后续改进

- 将 Java 内存筛选改为 SQL 条件查询。
- 完善数据库异常处理。
- 实现测试数据隔离与可重复测试。
- 整理尚未实现的 save 方法及旧接口。
- 后续学习并发状态更新与事务控制。

## 学习总结

初步理解了面向接口编程、依赖注入、分层架构以及 HTTP 请求到数据库的完整调用过程。能够在指导下完成持久化层切换，并独立完成部分业务代码、接口测试与 Debug 排查。仍需加强独立开发能力及框架原理的理解。