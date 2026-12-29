# Ticket API

## 1. 项目介绍

基于Java 21 和 Spring Boot 开发的工单管理后端系统，
通过 REST API 提供工单管理服务，使用 MySQL 实现数据持久化。

## 2. 技术栈

- Java 21
- Spring Boot 4.1.2
- MySQL 8.4
- JdbcTemplate
- Maven 3.9.16
- JUnit
- HTTP Client
- Git

## 3. 核心功能

- 工单创建于详情查询
- 工单状态及关键词组合筛选
- 工单状态更新与合法性校验
- MySQL 数据持久化
- 统一异常处理
- 单元测试、数据库集成测试和HTTP端到端测试

## 4. 项目结构

采用 Controller-Service-Repository 分层架构。

- web：处理 HTTP 请求及响应
- service：实现工单业务逻辑
- repository：负责数据访问与持久化
- domain：定义领域对象及业务规则
- exception：定义业务异常
- resources：存放应用配置
- test：存放自动化测试及历史学习练习，包结构见下方说明
- sql：存放数据库初始化脚本
- requests：存放 HTTP 请求及测试文件

### 测试源码结构

`src/test/java` 以 `edu.student.ticketapi` 为根包：

- `domain`、`repository`、`mapper`、`service`：领域、持久化、MyBatis 和业务层测试。
- `integration`：数据库连接测试与阶段一内存业务链路测试；其中 `StageOneTest` 不连接数据库。
- `practice.collections`、`practice.equality`、`practice.generics`、`practice.lambda`、`practice.stream`、`practice.io`、`practice.exception`、`practice.report`、`practice.mockito`：保留各阶段学习练习及配套测试，不属于正式业务源码。

移动文件后，目录应与 `package` 一致。跨包使用练习工具类时须显式导入；运行练习程序或按完整类名指定测试时，应使用新的包名。

全量回归使用 `./mvnw.cmd clean test`，清除旧默认包编译产物后重新发现测试。数据库测试仍使用原有 test profile 和数据库连接配置。

## 5. 环境准备

- JDK 21
- MySQL 8.4
- Git

项目使用 Maven Wrapper，无需单独安装 Maven。
Spring Boot、JdbcTemplate、JUnit 等依赖由 Maven 自动管理。

检查环境版本：

```powershell
java -version
javac -version
.\mvnw.cmd -v
```
 
## 6. 数据库初始化

### 6.1 启动 MySQL

以下为本机安装路径，其他开发者需要根据实际情况调整。

```powershell
& "D:\mysql\server\bin\mysqld.exe" --defaults-file="D:\mysql\my.ini" --console
```

检查数据库端口：

```powershell
Test-NetConnection 127.0.0.1 -Port 3306
```

### 6.2 初始化数据库

首次运行项目时，需要初始化开发数据库和测试数据库。

在项目根目录使用 MySQL 管理员账号登录：

```powershell
& "D:\mysql\server\bin\mysql.exe" -h 127.0.0.1 -P 3306 -u root -p
```

执行数据库初始化脚本：

```text
SOURCE sql/schema.sql;
```

创建项目使用的数据库账号：

```sql
CREATE USER IF NOT EXISTS 'ticket_user'@'localhost'
IDENTIFIED BY '替换为自己的密码';

GRANT SELECT, INSERT, UPDATE, DELETE
ON ticket_learning.*
TO 'ticket_user'@'localhost';

GRANT SELECT, INSERT, UPDATE, DELETE
ON ticket_learning_test.*
TO 'ticket_user'@'localhost';
```

如果账号已经存在，则继续使用原有密码。

数据库用途：

- ticket_learning：日常开发及 HTTP 端到端测试
- ticket_learning_test：JUnit 数据库集成测试

不要将真实数据库密码写入源码或提交到 Git。

### 6.3 配置数据库密码

在运行项目的终端中执行：

```powershell
$env:TICKET_DB_PASSWORD = Read-Host "请输入数据库密码"
```

检查环境变量是否存在：

```powershell
Test-Path Env:TICKET_DB_PASSWORD
```

数据库连接配置位于：

`src/main/resources/application.properties`

## 7. 项目测试与构建

### 7.1 执行 JUnit 测试

```powershell
.\mvnw.cmd test
```

### 7.2 查看测试报告

```powershell
Select-String -Path "target\surefire-reports\*.txt" -Pattern "Tests run:"
```

### 7.3 Maven 打包

```powershell
.\mvnw.cmd package
```

构建成功后，在 target 目录生成可执行 JAR：

`ticket-api-1.0-SNAPSHOT.jar`

## 8. 项目启动

启动前确保 MySQL 正常运行，并且当前终端已经配置数据库密码环境变量。

### 方式一：Maven 启动

```powershell
.\mvnw.cmd spring-boot:run
```

### 方式二：JAR 独立启动

```powershell
java -jar target/ticket-api-1.0-SNAPSHOT.jar
```

默认服务地址：`http://127.0.0.1:18090`

### 验证服务

在另一个终端执行：

```powershell
curl.exe -i "http://127.0.0.1:18090/tickets"
```

预期返回 HTTP 200 及工单列表。

## 9. API 接口说明

| 请求方法 | 请求路径 | 功能 | 成功状态码 |
|---|---|---|---|
| POST | /tickets | 创建工单 | 201 |
| GET | /tickets/{id} | 查询指定工单 | 200 |
| GET | /tickets | 查询工单列表，支持状态和关键词筛选 | 200 |
| PUT | /tickets/{id}/status | 更新工单状态 | 200 |

### 工单状态流转

OPEN → IN_PROGRESS → CLOSED

不允许逆向状态流转，重复设置相同状态属于幂等操作。

### 异常响应

| 状态码 | 含义 |
|---|---|
| 400 | 请求参数不合法 |
| 404 | 工单不存在 |
| 409 | 非法状态流转 |
| 500 | 服务端内部错误 |

## 10. 自动化测试说明

项目包含三类自动化测试。

### 10.1 单元测试

使用 JUnit 验证 Java 基础逻辑、工单业务规则、
输入合法性及异常处理。

### 10.2 数据库集成测试

验证 JdbcTemplate、SQL 查询、数据持久化等功能。

使用独立测试数据库 ticket_learning_test，
数据库集成测试通过测试事务实现自动回滚。

运行测试：

```powershell
.\mvnw.cmd test
```

截至 Day 28，共57个 JUnit 测试全部通过。

### 10.3 HTTP 端到端测试

使用 IntelliJ IDEA HTTP Client 执行：

`requests/ticket-e2e.http`

共包含13个 HTTP 请求，覆盖：

- 工单创建与查询
- 状态更新
- 非法状态流转
- 非法输入
- 查询不存在的工单
- 组合条件筛选
- 空列表
- 特殊字符边界测试

HTTP 测试需要提前启动 Spring Boot 和 MySQL。

注意：当前 HTTP 测试使用开发数据库 ticket_learning，
不会自动回滚，每轮完整测试新增三张工单。

## 11. 常见问题及解决方案

### 11.1 Java 版本不一致

检查 Java 和 Maven 实际使用的版本：

```powershell
java -version
javac -version
.\mvnw.cmd -v
where.exe java
```

确保项目使用 Java 21。

如果版本不正确，检查 JAVA_HOME 和 PATH 环境变量。

### 11.2 数据库连接失败

检查 MySQL 是否已经启动：

```powershell
Test-NetConnection 127.0.0.1 -Port 3306
```

检查数据库密码环境变量是否存在：

```powershell
Test-Path Env:TICKET_DB_PASSWORD
```

如果密码错误，在启动应用的同一个终端重新设置：

```powershell
$env:TICKET_DB_PASSWORD = Read-Host "请输入数据库密码"
```

### 11.3 应用端口被占用

本项目默认使用18090端口。

检查端口占用情况：

```powershell
netstat -ano | findstr :18090
```

确认占用端口的进程，停止旧的应用实例，
或者通过启动参数指定其他端口：

```powershell
java -jar target/ticket-api-1.0-SNAPSHOT.jar --server.port=18092
```

### 11.4 Maven 构建失败

检查终端中的错误日志以及：

`target/surefire-reports/`

定位并修复失败的测试，不通过跳过测试来掩盖问题。