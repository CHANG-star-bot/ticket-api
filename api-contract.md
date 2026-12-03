# edu.student.ticketapi.domain.Ticket API 接口约定

## 1. 基础信息

- 数据交换格式：JSON
- 工单 ID 由服务端生成
- 默认工单状态：OPEN
- 当前阶段：已实现内存版工单 API，尚未接入 MySQL。

## 2. 接口列表

| 功能 | HTTP 方法 | 路径 | 参数位置 | 成功状态码 |
|---|---|---|---|---|
| 创建工单 | POST | /tickets | 请求体 | 201 |
| 查询详情 | GET | /tickets/{id} | 路径参数 | 200 |
| 条件筛选 | GET | /tickets | 查询参数 | 200 |
| 修改状态 | PUT | /tickets/{id}/status | 路径参数、请求体 | 200 |

## 3. 请求示例

创建工单：

POST /tickets

    {
        "title": "Printer broken",
        "description": "Room A"
    }

查询详情：

GET /tickets/18

条件筛选：

GET /tickets?status=OPEN&keyword=printer

status 和 keyword 均为可选参数，查询结果按 ID 升序排列，无匹配时返回空数组。

修改状态：

PUT /tickets/18/status

    {
        "status": "IN_PROGRESS"
    }

## 4. 业务规则

- 标题去除首尾空格后长度为 1–60。
- description 最大长度为 1000。
- 状态仅允许 OPEN → IN_PROGRESS → CLOSED。
- 允许重复设置当前状态。
- 非法操作不得改变原有状态。

## 5. 异常响应

| 异常场景 | HTTP 状态码 |
|---|---|
| 标题不合法 | 400 |
| JSON 格式错误 | 400 |
| 缺少必填参数 | 400 |
| 工单不存在 | 404 |
| 非法状态转换 | 409 |

## 6. Day 8 实测记录

执行命令：curl.exe -i https://example.com

实际响应：

    HTTP/1.1 200 OK
    Content-Type: text/html; charset=utf-8
    Transfer-Encoding: chunked
    Connection: keep-alive
    Server: cloudflare

验证结果：成功发送 HTTP GET 请求，获取响应头和 HTML 响应体。此验证针对外部网页，不代表工单 API 已经实现。