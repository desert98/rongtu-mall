# 环境

每台机器第一次开工先跑自检；缺项按下面补。全部通过才算就绪。

## 需要

| 组件 | 要求 | 参考机（desert98） |
|---|---|---|
| JDK（要带 `javac`，不是 JRE） | 17–25 | 已装 JRE 25，缺 `javac`，需装 JDK 25 |
| 构建 | 仓库自带 `./mvnw`（Maven Wrapper → Maven 3.10.2），不装全局 mvn | 同左 |
| 数据库 | MariaDB ≥10.6 或 MySQL ≥8.0 | MariaDB 11.8.8 |
| Git | ≥2.30 | — |
| python3 | 仅验收脚本使用 | — |
| 浏览器 | 现代 Chromium / Firefox | — |
| 网络 | 首次构建需访问 Maven Central | 已确认 |

不需要：Node.js、Docker、Redis、独立 Tomcat。Windows 用 Git Bash 或 WSL。

## 自检

```bash
git --version
java -version
javac -version
./mvnw -v
(mariadb --version || mysql --version)
mariadb -h127.0.0.1 -P3306 -umall -pmall123456 -e "select version()"   # 建库之后才有输出
curl -sS -o /dev/null -w '%{http_code}\n' https://repo.maven.apache.org/maven2/   # 期望 200
```

判读：

- `java -version` 在 17–25 之间。
- `javac -version` 存在且 17–25。只有 `java` 没有 `javac` 时，Maven 能启动，但编译报 `error: release version 17 not supported`——参考机踩过这个坑。
- `./mvnw -v` 第一次会下载 Maven 到 `~/.m2/wrapper`；看到 `Apache Maven 3.10.2` 且 `Java version` 在 17–25。
- 数据库那条能返回版本号。

## 缺了怎么补

**JDK**

- Fedora：`sudo dnf install -y java-25-openjdk-devel`（或 `java-21-openjdk-devel`）
- Ubuntu / Debian：`sudo apt install -y openjdk-21-jdk`
- Windows：`winget install EclipseAdoptium.Temurin.21.JDK`
- 多个版本时用 `JAVA_HOME` 指向需要的那个，再重跑 `./mvnw -v`。

**数据库**

- 启动：Fedora `sudo systemctl enable --now mariadb`；Ubuntu `sudo systemctl enable --now mysql`
- 安装：Fedora `sudo dnf install -y mariadb-server`；Ubuntu `sudo apt install -y mysql-server`
- 建库建账号（Fedora root 走 unix_socket）：

```bash
sudo mariadb <<'SQL'
CREATE DATABASE IF NOT EXISTS mall DEFAULT CHARACTER SET utf8mb4;
CREATE USER IF NOT EXISTS 'mall'@'localhost' IDENTIFIED BY 'mall123456';
CREATE USER IF NOT EXISTS 'mall'@'127.0.0.1' IDENTIFIED BY 'mall123456';
GRANT ALL PRIVILEGES ON mall.* TO 'mall'@'localhost';
GRANT ALL PRIVILEGES ON mall.* TO 'mall'@'127.0.0.1';
FLUSH PRIVILEGES;
SQL
```

Ubuntu 把 `sudo mariadb` 换成 `sudo mysql`。不要改 root 密码。

**网络 / 代理**

- 需要代理的机器在 shell 里设 `HTTPS_PROXY` / `HTTP_PROXY`；Maven 拉依赖仍失败就设 `MAVEN_OPTS="-Dhttps.proxyHost=... -Dhttps.proxyPort=..."`。不要改 `pom.xml`，不要把代理地址提交进仓库。

## 建库、启动、验收

```bash
# 建表 + 演示数据（会重建 4 张表）
mariadb -h127.0.0.1 -umall -pmall123456 mall < db/schema.sql
mariadb -h127.0.0.1 -umall -pmall123456 mall < db/seed.sql

# 构建、启动
./mvnw -q -DskipTests package
./mvnw spring-boot:run
# 或 java -jar target/youxuan-mall-0.0.1-SNAPSHOT.jar

# 另开终端跑验收（假设服务在 127.0.0.1:8080）
bash scripts/check.sh
```

`scripts/check.sh` 是最终验收门：四个模块都在 main 后要求全绿。中间阶段按 `docs/protocol.md` 第 3.3 节跑各角色的独立验收，不为 `check.sh` 没绿而停。

可用环境变量覆盖数据库连接：`DB_URL`、`DB_USER`、`DB_PASSWORD`（默认见 `application.yml`）。

## 版本红线

- Spring Boot 固定 3.5.16，Java 编译级别 17，运行 JDK 17–25。
- MyBatis Boot Starter 3.0.5；JDBC 驱动 MariaDB Connector/J（兼容 MariaDB 与 MySQL），默认连接串 `jdbc:mariadb://127.0.0.1:3306/mall`。
- 不用 Lombok、Spring Security、模板引擎、前端框架、JPA/Hibernate、Redis。
- 库名 `mall`，账号 `mall` / `mall123456`，端口 3306；数据库演示管理员 `admin` / `123456`（来自 seed）。
- 不接受 AI 建议升级到 Spring Boot 4.x 或降到 2.7。
