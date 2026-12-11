数据库启动：& "D:\mysql\server\bin\mysqld.exe" --defaults-file="D:\mysql\my.ini" --console
Test-NetConnection 127.0.0.1 -Port 3306
Test-Path Env:TICKET_DB_PASSWORD