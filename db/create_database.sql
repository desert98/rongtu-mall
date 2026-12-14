-- 创建数据库 mall 与本地开发账号 mall / mall123456。
-- 由数据库管理员（root）执行一次；之后用 mall 账号执行 db/schema.sql 与 db/seed.sql。
-- 用法（在仓库根目录）：
--   Linux(Fedora): sudo mariadb -e "source db/create_database.sql"
--   Linux(Ubuntu): sudo mysql -e "source db/create_database.sql"
--   Windows:       mariadb -u root -p -e "source db/create_database.sql"
--                  （或 mysql -u root -p -e "source db/create_database.sql"）
-- 客户端命令在 PATH 中才能直接用；Windows 下也可在 MySQL/MariaDB 的命令行客户端里执行。

CREATE DATABASE IF NOT EXISTS mall DEFAULT CHARACTER SET utf8mb4;

CREATE USER IF NOT EXISTS 'mall'@'localhost' IDENTIFIED BY 'mall123456';
CREATE USER IF NOT EXISTS 'mall'@'127.0.0.1' IDENTIFIED BY 'mall123456';

GRANT ALL PRIVILEGES ON mall.* TO 'mall'@'localhost';
GRANT ALL PRIVILEGES ON mall.* TO 'mall'@'127.0.0.1';
FLUSH PRIVILEGES;
