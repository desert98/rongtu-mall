# 环境（Windows / macOS / Linux 通用）

所有开发、构建、运行、验收工具都不绑操作系统：

- 构建/运行用仓库自带的 Maven Wrapper：Linux/macOS 用 `./mvnw`，Windows 用 `mvnw.cmd`，不需要全局安装 Maven。
- 数据库访问由 JDBC 驱动完成，连接串是 `jdbc:mariadb://127.0.0.1:3306/mall`，与 OS 无关。
- 验收脚本是 `scripts/check.py`，只用 Python 3 标准库；**不依赖 bash、curl、`/tmp` 或系统路径**。
- 文本文件统一 UTF-8、LF 换行（`.gitattributes` 已处理），Windows 不需要 Git Bash 或 WSL。

## 需要

| 组件 | 要求 | 说明 |
|---|---|---|
| JDK（要带 `javac`，不是 JRE） | 17–25 | 构建和运行，Windows 装 21 或 25 都可以 |
| Python | 3.8+ | 只给 `scripts/check.py` 用；标准库，不需要 pip 装包 |
| 数据库 | MariaDB ≥10.6 或 MySQL ≥8.0 | 任选其一 |
| Git | ≥2.30 | — |
| 浏览器 | 现代 Chromium / Firefox | 页面联调 |
| 网络 | 首次构建访问 Maven Central | 已下载过依赖后可离线构建 |

不需要：Node.js、Docker、Redis、独立 Tomcat、全局 Maven、bash、curl。

参考机：Fedora 44 / OpenJDK 25 / MariaDB 11.8（**已验证**）。Windows 只要满足上表即可，不需要把这套 Linux 工具链搬过去。

## 自检

**Linux / macOS（bash）**

```bash
git --version
java -version
javac -version
./mvnw -v
mariadb --version || mysql --version
mariadb -h127.0.0.1 -P3306 -umall -pmall123456 -e "select version()"   # 建库建账号之后才有输出
python3 -c "import urllib.request; print(urllib.request.urlopen('https://repo.maven.apache.org/maven2/', timeout=15).status)"
```

**Windows（PowerShell 或 cmd）**

```bat
git --version
java -version
javac -version
mvnw.cmd -v
mariadb --version
mariadb -h127.0.0.1 -P3306 -umall -pmall123456 -e "select version()"
py -3 -c "import urllib.request; print(urllib.request.urlopen('https://repo.maven.apache.org/maven2/', timeout=15).status)"
```

判读：

- `java -version` 和 `javac -version` 都在 17–25 之间。只有 `java` 没有 `javac`（只装了 JRE）时，Maven 能启动但编译会报 `release version 17 not supported`。
- Maven Wrapper 第一次会下载 Maven 到用户目录的 `.m2/wrapper`，看到 `Apache Maven 3.10.2` 且 `Java version` 在 17–25 即可。
- 数据库那条能返回版本号。
- 最后一条返回 `200`。

Windows 下如果 `mariadb`/`mysql` 不是可识别命令：安装目录的 `bin` 目录可能没进 PATH，用完整路径调用，或把该目录加入 PATH。`py -3` 不可用时用 `python`。

## 缺了怎么补

**JDK**

- Windows：`winget install -e --id EclipseAdoptium.Temurin.21.JDK`（或从 adoptium.net 下载）
- Fedora：`sudo dnf install -y java-25-openjdk-devel`（或 `java-21-openjdk-devel`）
- Ubuntu / Debian：`sudo apt install -y openjdk-21-jdk`
- macOS：`brew install --cask temurin`
- 多个版本时用 `JAVA_HOME` 指向需要的那个；Windows 在 PowerShell 用 `$env:JAVA_HOME="..."`，cmd 用 `set JAVA_HOME=...`，然后重开终端。
- 再用 `mvnw.cmd -v` / `./mvnw -v` 确认 Java 版本正确。

**Python**

- Windows：`winget install -e --id Python.Python.3.12`（或从 python.org 下载）
- Fedora：`sudo dnf install -y python3`
- Ubuntu / Debian：`sudo apt install -y python3`
- macOS：`brew install python`
- 确认 `py -3 --version`（Windows）或 `python3 --version` 输出 3.8 以上。

**Git**

- Windows：`winget install -e --id Git.Git`
- Fedora：`sudo dnf install -y git`
- Ubuntu / Debian：`sudo apt install -y git`

**数据库**

- Windows：`winget install -e --id MariaDB.Server`（或从 mariadb.org 下载 MSI）；也可用 MySQL 8 的 MySQL Installer，或 `winget install -e --id Oracle.MySQL`。安装时记住 root 密码。
  - 安装器通常会注册并启动服务；没启动时在 PowerShell 里 `Get-Service *maria*` / `Get-Service *mysql*` 找到服务名后 `Start-Service <服务名>`。
- Fedora：`sudo dnf install -y mariadb-server`，然后 `sudo systemctl enable --now mariadb`
- Ubuntu / Debian：`sudo apt install -y mysql-server`，然后 `sudo systemctl enable --now mysql`
- macOS：`brew install mariadb`，然后 `brew services start mariadb`

## 建库、建表、启动

全部在仓库根目录执行。

**1. 创建库和账号（root 执行一次）**

```bash
# Linux Fedora
sudo mariadb --default-character-set=utf8mb4 -e "source db/create_database.sql"
# Linux Ubuntu / Debian
sudo mysql --default-character-set=utf8mb4 -e "source db/create_database.sql"
# macOS（root 无密码时；有密码则加 -p）
mariadb -u root --default-character-set=utf8mb4 -e "source db/create_database.sql"
```

```bat
:: Windows（PowerShell 或 cmd）
mariadb -u root -p --default-character-set=utf8mb4 -e "source db/create_database.sql"
:: 或 mysql -u root -p --default-character-set=utf8mb4 -e "source db/create_database.sql"
```

这条命令只创建 `mall` 库和本地账号 `mall` / `mall123456`；脚本在 `db/create_database.sql`。

**2. 建表 + 演示数据（用 mall 账号）**

```bash
mariadb -h127.0.0.1 -umall -pmall123456 --default-character-set=utf8mb4 -e "source db/schema.sql"
mariadb -h127.0.0.1 -umall -pmall123456 --default-character-set=utf8mb4 -e "source db/seed.sql"
```

Windows 把 `mariadb` 换成 `mysql` 也可以。`source` 相对当前目录读取 SQL；在仓库根目录执行。schema 会重建 4 张表，seed 会插入 admin 与 12 个宠物用品。

**3. 构建、启动**

Linux / macOS：

```bash
./mvnw -q -DskipTests package
./mvnw spring-boot:run
```

Windows：

```bat
mvnw.cmd -q -DskipTests package
mvnw.cmd spring-boot:run
```

也可直接运行 jar：`java -jar target/rongtu-mall-0.0.1-SNAPSHOT.jar`。

服务默认 `http://127.0.0.1:8080`。

## 验收脚本

`scripts/check.py` 是跨平台验收脚本（Python 标准库）：

```bash
# Linux / macOS
python3 scripts/check.py            # 默认 full
python3 scripts/check.py user-independent

# Windows
py -3 scripts/check.py              # 默认 full
py -3 scripts/check.py user-independent
```

可用 `--base http://127.0.0.1:8080` 改服务地址，或设置环境变量 `BASE`。

| 套件 | 用途 | 需要哪些模块已合入 |
|---|---|---|
| `user-independent` | 用户独立验收 | user |
| `good-independent` | 商品独立验收 | good |
| `cart-independent` | 购物车独立验收 | cart |
| `order-independent` | 订单独立验收 | order |
| `user-query` | `/user/query` 购物车数据（集成） | user、good、cart |
| `good-admin` | 管理员上架/商品列表（集成） | user、good |
| `cart-flow` | 登录后加购/购物车/地址（集成） | user、good、cart |
| `order-flow` | 下单/订单列表/后台发货（集成） | user、good、cart、order |
| `pages` | 8 个静态页面可访问 | — |
| `full` | 以上全部 | 全部 |

`full` 是最终验收门：四个模块都在 main 后必须全绿。中间阶段按 `docs/protocol.md` 第 3.3 节跑对应角色的独立验收，不为 `full` 没绿而停。

数据库连接可用环境变量覆盖：`DB_URL`、`DB_USER`、`DB_PASSWORD`（默认见 `application.yml`）。Windows 在 PowerShell 用 `$env:DB_URL="..."`，cmd 用 `set DB_URL=...`。

## 脚本约定

- 仓库内自动化脚本用 Python 3 标准库或 Java/Maven 写，不引入 bash/curl 依赖。
- 脚本不依赖 `/tmp`、`sed`、`awk`、`grep`、`sudo` 等系统工具；需要系统命令时先探测再调用，并给 Windows 写法。
- 必须分系统的，只做薄启动包装（`.sh` / `.cmd`），调用同一份跨平台逻辑，不要写两份实现。
- `scripts/check.py` 是唯一验收脚本；新增检查加套件。

## 版本红线

- Spring Boot 固定 3.5.16，Java 编译级别 17，运行 JDK 17–25。
- MyBatis Boot Starter 3.0.5；JDBC 驱动 MariaDB Connector/J（兼容 MariaDB 与 MySQL），默认连接串 `jdbc:mariadb://127.0.0.1:3306/mall`。
- 不用 Lombok、Spring Security、模板引擎、前端框架、JPA/Hibernate、Redis。
- 库名 `mall`，账号 `mall` / `mall123456`，端口 3306；数据库演示管理员 `admin` / `123456`（来自 seed）。
- 不接受 AI 建议升级到 Spring Boot 4.x 或降到 2.7。

## 让 AI 跑自检的用法

把本文件整段发给 Agent，要求它逐条执行、记录实际输出、缺项按上面补齐、补完重跑。把结论贴到 `docs/status/<模块>.md` 第一行：

```
环境：JDK 21 ✓ / Maven 3.10.2 ✓ / MariaDB 11.8 ✓ / Python 3 ✓ / Maven Central 200 ✓
```
