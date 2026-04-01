-- 示例数据初始化脚本
-- 使用 INSERT IGNORE 避免重复插入

SET NAMES utf8mb4;

-- 更新已有歌手头像（如果存在）
UPDATE artist SET avatar = 'https://picsum.photos/seed/artist1/300/300' WHERE id = 1 AND avatar IS NULL;
UPDATE artist SET avatar = 'https://picsum.photos/seed/artist2/300/300' WHERE id = 2 AND avatar IS NULL;
UPDATE artist SET avatar = 'https://picsum.photos/seed/artist3/300/300' WHERE id = 3 AND avatar IS NULL;

-- 添加更多歌手
INSERT IGNORE INTO artist (id, name, avatar, introduction) VALUES
(4, '陈奕迅', 'https://picsum.photos/seed/artist4/300/300', '香港流行乐男歌手、演员'),
(5, '王菲', 'https://picsum.photos/seed/artist5/300/300', '华语流行乐女歌手'),
(6, '薛之谦', 'https://picsum.photos/seed/artist6/300/300', '中国内地流行乐男歌手、音乐制作人'),
(7, 'Taylor Swift', 'https://picsum.photos/seed/artist7/300/300', 'American singer-songwriter'),
(8, 'Ed Sheeran', 'https://picsum.photos/seed/artist8/300/300', 'English singer-songwriter');

-- 更新已有专辑封面
UPDATE album SET cover = 'https://picsum.photos/seed/album1/300/300' WHERE id = 1 AND cover IS NULL;
UPDATE album SET cover = 'https://picsum.photos/seed/album2/300/300' WHERE id = 2 AND cover IS NULL;
UPDATE album SET cover = 'https://picsum.photos/seed/album3/300/300' WHERE id = 3 AND cover IS NULL;

-- 添加更多专辑
INSERT IGNORE INTO album (id, name, artist_id, cover, release_date, description) VALUES
(4, '十年', 4, 'https://picsum.photos/seed/album4/300/300', '2003-04-15', '陈奕迅经典专辑'),
(5, '浮躁', 5, 'https://picsum.photos/seed/album5/300/300', '1996-06-06', '王菲第十张专辑'),
(6, '绅士', 6, 'https://picsum.photos/seed/album6/300/300', '2015-06-05', '薛之谦第五张专辑'),
(7, '1989', 7, 'https://picsum.photos/seed/album7/300/300', '2014-10-27', 'Taylor Swift第五张专辑'),
(8, '÷ (Divide)', 8, 'https://picsum.photos/seed/album8/300/300', '2017-03-03', 'Ed Sheeran第三张专辑');

-- 插入歌曲数据
INSERT IGNORE INTO song (id, title, artist_id, album_id, file_path, cover, duration, play_count, tag, status) VALUES
-- 周杰伦的歌
(1, '晴天', 1, 1, 'music/1.mp3', 'https://picsum.photos/seed/song1/300/300', 269, 125000, 'hot', 1),
(2, '稻香', 1, 1, 'music/2.mp3', 'https://picsum.photos/seed/song2/300/300', 234, 98000, 'hot', 1),
(3, '七里香', 1, 1, 'music/1.mp3', 'https://picsum.photos/seed/song3/300/300', 298, 87000, NULL, 1),
(4, '青花瓷', 1, 1, 'music/2.mp3', 'https://picsum.photos/seed/song4/300/300', 245, 156000, 'recommend', 1),
(5, '告白气球', 1, 1, 'music/1.mp3', 'https://picsum.photos/seed/song5/300/300', 215, 203000, 'hot', 1),
-- 林俊杰的歌
(6, '江南', 2, 2, 'music/2.mp3', 'https://picsum.photos/seed/song6/300/300', 278, 145000, 'recommend', 1),
(7, '她说', 2, 2, 'music/1.mp3', 'https://picsum.photos/seed/song7/300/300', 256, 112000, NULL, 1),
(8, '修炼爱情', 2, 2, 'music/2.mp3', 'https://picsum.photos/seed/song8/300/300', 289, 134000, 'hot', 1),
(9, '可惜没如果', 2, 2, 'music/1.mp3', 'https://picsum.photos/seed/song9/300/300', 312, 98000, NULL, 1),
-- 邓紫棋的歌
(10, '光年之外', 3, 3, 'music/2.mp3', 'https://picsum.photos/seed/song10/300/300', 235, 178000, 'hot', 1),
(11, '泡沫', 3, 3, 'music/1.mp3', 'https://picsum.photos/seed/song11/300/300', 267, 145000, 'recommend', 1),
(12, '喜欢你', 3, 3, 'music/2.mp3', 'https://picsum.photos/seed/song12/300/300', 248, 123000, NULL, 1),
-- 陈奕迅的歌
(13, '十年', 4, 4, 'music/1.mp3', 'https://picsum.photos/seed/song13/300/300', 205, 234000, 'hot', 1),
(14, '富士山下', 4, 4, 'music/2.mp3', 'https://picsum.photos/seed/song14/300/300', 278, 167000, 'recommend', 1),
(15, '孤勇者', 4, 4, 'music/1.mp3', 'https://picsum.photos/seed/song15/300/300', 256, 456000, 'hot', 1),
(16, '浮夸', 4, 4, 'music/2.mp3', 'https://picsum.photos/seed/song16/300/300', 298, 189000, NULL, 1),
-- 王菲的歌
(17, '红豆', 5, 5, 'music/1.mp3', 'https://picsum.photos/seed/song17/300/300', 312, 198000, 'recommend', 1),
(18, '传奇', 5, 5, 'music/2.mp3', 'https://picsum.photos/seed/song18/300/300', 267, 234000, 'hot', 1),
(19, '匆匆那年', 5, 5, 'music/1.mp3', 'https://picsum.photos/seed/song19/300/300', 289, 145000, NULL, 1),
-- 薛之谦的歌
(20, '演员', 6, 6, 'music/2.mp3', 'https://picsum.photos/seed/song20/300/300', 278, 345000, 'hot', 1),
(21, '绅士', 6, 6, 'music/1.mp3', 'https://picsum.photos/seed/song21/300/300', 256, 234000, 'recommend', 1),
(22, '认真的雪', 6, 6, 'music/2.mp3', 'https://picsum.photos/seed/song22/300/300', 245, 178000, NULL, 1),
(23, '丑八怪', 6, 6, 'music/1.mp3', 'https://picsum.photos/seed/song23/300/300', 267, 156000, 'new', 1),
-- Taylor Swift的歌
(24, 'Shake It Off', 7, 7, 'music/2.mp3', 'https://picsum.photos/seed/song24/300/300', 219, 567000, 'hot', 1),
(25, 'Blank Space', 7, 7, 'music/1.mp3', 'https://picsum.photos/seed/song25/300/300', 231, 489000, 'recommend', 1),
(26, 'Love Story', 7, 7, 'music/2.mp3', 'https://picsum.photos/seed/song26/300/300', 235, 378000, NULL, 1),
(27, 'Anti-Hero', 7, 7, 'music/1.mp3', 'https://picsum.photos/seed/song27/300/300', 200, 234000, 'new', 1),
-- Ed Sheeran的歌
(28, 'Shape of You', 8, 8, 'music/2.mp3', 'https://picsum.photos/seed/song28/300/300', 234, 678000, 'hot', 1),
(29, 'Perfect', 8, 8, 'music/1.mp3', 'https://picsum.photos/seed/song29/300/300', 263, 456000, 'recommend', 1),
(30, 'Thinking Out Loud', 8, 8, 'music/2.mp3', 'https://picsum.photos/seed/song30/300/300', 281, 345000, NULL, 1);

-- 创建示例歌单
INSERT IGNORE INTO playlist (id, name, user_id, description, is_public) VALUES
(1, '华语经典', 1, '收录华语乐坛经典歌曲', 1),
(2, '欧美热门', 1, '欧美流行音乐精选', 1),
(3, '安静时光', 2, '适合独处时聆听的歌曲', 1),
(4, '运动节奏', 2, '运动健身必备歌单', 1);

-- 给歌单添加歌曲
INSERT IGNORE INTO playlist_song (playlist_id, song_id, sort_order) VALUES
-- 华语经典歌单
(1, 1, 1), (1, 4, 2), (1, 6, 3), (1, 10, 4), (1, 13, 5), (1, 17, 6), (1, 20, 7),
-- 欧美热门歌单
(2, 24, 1), (2, 25, 2), (2, 26, 3), (2, 28, 4), (2, 29, 5), (2, 30, 6),
-- 安静时光歌单
(3, 7, 1), (3, 9, 2), (3, 14, 3), (3, 17, 4), (3, 18, 5), (3, 29, 6),
-- 运动节奏歌单
(4, 5, 1), (4, 8, 2), (4, 10, 3), (4, 15, 4), (4, 24, 5), (4, 28, 6);

-- 添加一些收藏记录
INSERT IGNORE INTO favorite (user_id, song_id) VALUES
(2, 1), (2, 4), (2, 10), (2, 13), (2, 20), (2, 24), (2, 28);
