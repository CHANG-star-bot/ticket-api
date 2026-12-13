数据库启动：& "D:\mysql\server\bin\mysqld.exe" --defaults-file="D:\mysql\my.ini" --console
Test-NetConnection 127.0.0.1 -Port 3306
Test-Path Env:TICKET_DB_PASSWORD
$env:TICKET_DB_PASSWORD = Read-Host "请输入数据库密码"
& "D:\mysql\server\bin\mysql.exe" -h 127.0.0.1 -P 3306 -u ticket_user -p ticket_learning