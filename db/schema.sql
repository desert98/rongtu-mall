-- 绒途商城（宠物用品商城）建表脚本（4 张表，字段按任务书，不得擅自增删）
-- 用法：mariadb -h127.0.0.1 -umall -pmall123456 mall < db/schema.sql

CREATE DATABASE IF NOT EXISTS mall DEFAULT CHARACTER SET utf8mb4;

USE mall;

DROP TABLE IF EXISTS orders_goods;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS goods;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id         INT          NOT NULL AUTO_INCREMENT,
    name       VARCHAR(64)  NOT NULL,
    password   VARCHAR(64)  NOT NULL,
    address    VARCHAR(255) NOT NULL,
    Is_admin   BOOLEAN      NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE goods (
    id           INT          NOT NULL AUTO_INCREMENT,
    name         VARCHAR(128) NOT NULL,
    price        DOUBLE       NOT NULL,
    picture_url  VARCHAR(255) NOT NULL,
    release_time DATETIME     NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE orders (
    id           INT          NOT NULL AUTO_INCREMENT,
    user_id      INT          NOT NULL,
    order_time   DATETIME     NOT NULL,
    total_amount DOUBLE       NOT NULL,
    status       BOOLEAN      NOT NULL,
    address      VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE orders_goods (
    order_id          INT NOT NULL,
    good_id           INT NOT NULL,
    purchase_quantity INT NOT NULL,
    PRIMARY KEY (order_id, good_id),
    CONSTRAINT fk_og_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_og_good FOREIGN KEY (good_id) REFERENCES goods (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
