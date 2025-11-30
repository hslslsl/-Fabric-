CREATE DATABASE IF NOT EXISTS trace CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE trace;

DROP TABLE IF EXISTS users;
CREATE TABLE users (
  user_id INT AUTO_INCREMENT PRIMARY KEY,
  user_name VARCHAR(64),
  password VARCHAR(64),
  role VARCHAR(32),
  user_phone VARCHAR(32) UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS produce;
CREATE TABLE produce (
  pid INT AUTO_INCREMENT PRIMARY KEY,
  paccount VARCHAR(32) UNIQUE,
  ppassword VARCHAR(64),
  pname VARCHAR(64),
  pemail VARCHAR(128),
  ptime VARCHAR(64)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS transport;
CREATE TABLE transport (
  tid INT AUTO_INCREMENT PRIMARY KEY,
  taccount VARCHAR(32) UNIQUE,
  tpassword VARCHAR(64),
  tname VARCHAR(64),
  temail VARCHAR(128),
  ttime VARCHAR(64)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS sale;
CREATE TABLE sale (
  sid INT AUTO_INCREMENT PRIMARY KEY,
  saccount VARCHAR(32) UNIQUE,
  spassword VARCHAR(64),
  sname VARCHAR(64),
  semail VARCHAR(128),
  stime VARCHAR(64)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS trace;
CREATE TABLE trace (
  traid INT AUTO_INCREMENT PRIMARY KEY,
  gname VARCHAR(128),
  pname VARCHAR(64),
  paddress VARCHAR(128),
  ptime VARCHAR(64),
  pperson VARCHAR(64),
  tperson VARCHAR(64),
  tbeginaddress VARCHAR(128),
  tarriveaddress VARCHAR(128),
  tname VARCHAR(64),
  sperson VARCHAR(64),
  stime VARCHAR(64),
  saddress VARCHAR(128),
  sname VARCHAR(64),
  gimage VARCHAR(255),
  qrtext VARCHAR(128) UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO users (user_name,password,role,user_phone) VALUES ('consumerA','123456','消费者','13900000000');

DROP TABLE IF EXISTS cost;
CREATE TABLE cost (
  orderid INT AUTO_INCREMENT PRIMARY KEY,
  oldid INT,
  thing VARCHAR(128),
  time VARCHAR(64),
  money INT,
  name VARCHAR(64),
  orderstatus VARCHAR(64)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS pic_show;
CREATE TABLE pic_show (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pic_name VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO produce (paccount,ppassword,pname,pemail,ptime) VALUES ('13900000001','123456','生产企业A','produceA@example.com','2025-11-22');
INSERT INTO transport (taccount,tpassword,tname,temail,ttime) VALUES ('13900000002','123456','运输企业A','transportA@example.com','2025-11-22');
INSERT INTO sale (saccount,spassword,sname,semail,stime) VALUES ('13900000003','123456','零售门店A','saleA@example.com','2025-11-22');