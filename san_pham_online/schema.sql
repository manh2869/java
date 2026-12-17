CREATE DATABASE IF NOT EXISTS quanly
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE quanly;

CREATE TABLE IF NOT EXISTS san_pham (
    ma_sp INT NOT NULL AUTO_INCREMENT,
    ten_sp VARCHAR(255) NOT NULL,
    loai VARCHAR(100),
    gia BIGINT NOT NULL,
    chat_lieu VARCHAR(100),
    mau_sac VARCHAR(100),
    size VARCHAR(50),
    xuat_xu VARCHAR(100),
    thuong_hieu VARCHAR(100),
    so_luong_ton INT NOT NULL DEFAULT 0,
    mo_ta TEXT,
    PRIMARY KEY (ma_sp)
) ENGINE=InnoDB
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
