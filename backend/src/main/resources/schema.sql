-- Music Player Database Schema
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色: 0-普通用户, 1-管理员',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-正常',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 歌手表
CREATE TABLE IF NOT EXISTS `artist` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL COMMENT '歌手名',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `introduction` TEXT DEFAULT NULL COMMENT '简介',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌手表';

-- 专辑表
CREATE TABLE IF NOT EXISTS `album` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL COMMENT '专辑名',
    `artist_id` BIGINT DEFAULT NULL COMMENT '歌手ID',
    `cover` VARCHAR(255) DEFAULT NULL COMMENT '封面',
    `release_date` DATE DEFAULT NULL COMMENT '发行日期',
    `description` TEXT DEFAULT NULL COMMENT '描述',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_artist_id` (`artist_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='专辑表';

-- 歌曲表
CREATE TABLE IF NOT EXISTS `song` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(200) NOT NULL COMMENT '歌曲名',
    `artist_id` BIGINT DEFAULT NULL COMMENT '歌手ID',
    `album_id` BIGINT DEFAULT NULL COMMENT '专辑ID',
    `file_path` VARCHAR(255) NOT NULL COMMENT '文件路径',
    `cover` VARCHAR(255) DEFAULT NULL COMMENT '封面',
    `duration` INT DEFAULT 0 COMMENT '时长(秒)',
    `lyrics` TEXT DEFAULT NULL COMMENT '歌词',
    `play_count` BIGINT DEFAULT 0 COMMENT '播放次数',
    `tag` VARCHAR(50) DEFAULT NULL COMMENT '标签: new-上新, hot-最热, recommend-推荐',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-下架, 1-正常',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_artist_id` (`artist_id`),
    KEY `idx_album_id` (`album_id`),
    KEY `idx_tag` (`tag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌曲表';

-- 歌单表
CREATE TABLE IF NOT EXISTS `playlist` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL COMMENT '歌单名',
    `user_id` BIGINT NOT NULL COMMENT '创建者ID',
    `cover` VARCHAR(255) DEFAULT NULL COMMENT '封面',
    `description` TEXT DEFAULT NULL COMMENT '描述',
    `is_public` TINYINT NOT NULL DEFAULT 1 COMMENT '是否公开: 0-私密, 1-公开',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌单表';

-- 歌单歌曲关联表
CREATE TABLE IF NOT EXISTS `playlist_song` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `playlist_id` BIGINT NOT NULL COMMENT '歌单ID',
    `song_id` BIGINT NOT NULL COMMENT '歌曲ID',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_playlist_song` (`playlist_id`, `song_id`),
    KEY `idx_song_id` (`song_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='歌单歌曲关联表';

-- 收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `song_id` BIGINT NOT NULL COMMENT '歌曲ID',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_song` (`user_id`, `song_id`),
    KEY `idx_song_id` (`song_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- 播放历史表
CREATE TABLE IF NOT EXISTS `play_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `song_id` BIGINT NOT NULL COMMENT '歌曲ID',
    `played_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_song_id` (`song_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='播放历史表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    `module` VARCHAR(50) DEFAULT NULL COMMENT '模块',
    `action` VARCHAR(100) DEFAULT NULL COMMENT '操作',
    `method` VARCHAR(200) DEFAULT NULL COMMENT '方法',
    `params` TEXT DEFAULT NULL COMMENT '参数',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 初始化管理员账号 (密码: admin123)
-- 密码使用 BCrypt 加密
INSERT IGNORE INTO `user` (`id`, `username`, `password`, `nickname`, `role`, `status`) VALUES
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'Administrator', 1, 1);

-- 初始化测试用户 (密码: admin123)
INSERT IGNORE INTO `user` (`id`, `username`, `password`, `nickname`, `role`, `status`) VALUES
(2, 'user', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', 'Test User', 0, 1);

-- 初始化示例歌手
INSERT IGNORE INTO `artist` (`id`, `name`, `introduction`) VALUES
(1, '周杰伦', '华语流行乐男歌手、音乐人、演员、导演、编剧'),
(2, '林俊杰', '新加坡华语流行乐男歌手、词曲创作者、音乐制作人'),
(3, '邓紫棋', '中国香港创作型女歌手');

-- 初始化示例专辑
INSERT IGNORE INTO `album` (`id`, `name`, `artist_id`, `release_date`, `description`) VALUES
(1, '范特西', 1, '2001-09-14', '周杰伦第二张录音室专辑'),
(2, '她说', 2, '2010-12-08', '林俊杰第八张个人专辑'),
(3, '新的心跳', 3, '2015-10-27', '邓紫棋第四张录音室专辑');
