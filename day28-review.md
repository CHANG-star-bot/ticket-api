# Day 28 项目返工与 Maven 打包

## 遗留问题修复
- 完成 Day25 手动事务回滚实验
- ID 64、65 修改为 CLOSED 后成功回滚
- 回滚后恢复 IN_PROGRESS

## 构建验收
- JUnit 测试：57/57 通过
- Failures、Errors、Skipped 均为 0
- Maven package：BUILD SUCCESS
- 构建耗时：55.178s
- 原始 JAR：22451 字节
- 可执行 JAR：23818354 字节
- 已检查 BOOT-INF/classes 和 BOOT-INF/lib

## 运行验收
- 使用 java -jar 独立启动
- GET /tickets/75 返回 HTTP 200
- 数据库工单状态为 IN_PROGRESS

## 环境问题及解决
- Windows 原本默认使用 Java 8
- IDEA 构建环境使用 Java 21
- 通过 JAVA_HOME 和 PATH 解决版本冲突
- 保留 Java 8，默认使用 Java 21

## 待完善
- 项目完整运行说明
- HTTP 测试环境隔离及数据清理
- Maven 独立配置能力需要继续训练