# Day 25 事务复盘

## 已完成实验
- MySQL 双工单事务提交实验
- Spring 声明式事务原理学习
- Spring 事务代理机制学习
- 测试事务与业务事务的区别

## 测试结果
- Tests run: 57
- Failures: 0
- Errors: 0
- Skipped: 0
- BUILD SUCCESS

## 核心知识
- COMMIT 提交事务修改
- ROLLBACK 撤销未提交的事务修改
- Service 层负责完整业务的事务边界
- Spring 测试事务默认回滚
- Spring 业务事务正常结束时默认提交
- 自行 new 出来的 Service 不具备 Spring 事务代理

## 待验证及未完成
- 手动回滚实验结果待核对
- 工单历史记录双表事务（选做，暂缓）