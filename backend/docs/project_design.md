# 在线音乐播放器 - 项目设计文档

## 1. 系统架构

```mermaid
flowchart TD
    subgraph Frontend
        A[frontend-admin<br/>管理后台:8082]
        B[frontend-user<br/>用户端:8081]
    end
    
    subgraph Backend
        C[backend<br/>Spring Boot API:8080]
    end
    
    subgraph Database
        D[(MySQL 8.0<br/>:3306)]
    end
    
    subgraph Storage
        E[/Music Files<br/>uploads/]
    end
    
    A -->|HTTP/REST| C
    B -->|HTTP/REST| C
    C -->|JDBC| D
    C -->|File I/O| E
```

## 2. ER 图

```mermaid
erDiagram
    USER ||--o{ PLAYLIST : creates
    USER ||--o{ FAVORITE : has
    USER ||--o{ PLAY_HISTORY : has
    PLAYLIST ||--o{ PLAYLIST_SONG : contains
    SONG ||--o{ PLAYLIST_SONG : belongs
    SONG ||--o{ FAVORITE : in
    SONG ||--o{ PLAY_HISTORY : played
    SONG }o--|| ALBUM : belongs
    SONG }o--|| ARTIST : by
    ALBUM }o--|| ARTIST : by

    USER {
        bigint id PK
        varchar username UK
        varchar password
        varchar nickname
        varchar avatar
        varchar email
        tinyint role
        tinyint status
        datetime created_at
        datetime updated_at
    }
    
    ARTIST {
        bigint id PK
        varchar name
        varchar avatar
        text introduction
        datetime created_at
    }
    
    ALBUM {
        bigint id PK
        varchar name
        bigint artist_id FK
        varchar cover
        date release_date
        text description
        datetime created_at
    }
    
    SONG {
        bigint id PK
        varchar title
        bigint artist_id FK
        bigint album_id FK
        varchar file_path
        varchar cover
        int duration
        varchar lyrics
        bigint play_count
        tinyint status
        datetime created_at
    }
    
    PLAYLIST {
        bigint id PK
        varchar name
        bigint user_id FK
        varchar cover
        text description
        tinyint is_public
        datetime created_at
    }
    
    PLAYLIST_SONG {
        bigint id PK
        bigint playlist_id FK
        bigint song_id FK
        int sort_order
        datetime created_at
    }
    
    FAVORITE {
        bigint id PK
        bigint user_id FK
        bigint song_id FK
        datetime created_at
    }
    
    PLAY_HISTORY {
        bigint id PK
        bigint user_id FK
        bigint song_id FK
        datetime played_at
    }
    
    OPERATION_LOG {
        bigint id PK
        bigint user_id FK
        varchar module
        varchar action
        varchar method
        varchar params
        varchar ip
        datetime created_at
    }
```

## 3. 接口清单

### 3.1 AuthController - 认证模块
| Method | Path | Description |
|--------|------|-------------|
| POST | /api/auth/login | 用户登录 |
| POST | /api/auth/register | 用户注册 |
| POST | /api/auth/logout | 退出登录 |
| GET | /api/auth/info | 获取当前用户信息 |

### 3.2 UserController - 用户管理
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/admin/users | 分页查询用户列表 |
| GET | /api/admin/users/{id} | 获取用户详情 |
| PUT | /api/admin/users/{id} | 更新用户信息 |
| PUT | /api/admin/users/{id}/status | 更新用户状态 |
| DELETE | /api/admin/users/{id} | 删除用户 |

### 3.3 ArtistController - 歌手管理
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/artists | 分页查询歌手列表 |
| GET | /api/artists/{id} | 获取歌手详情 |
| POST | /api/admin/artists | 新增歌手 |
| PUT | /api/admin/artists/{id} | 更新歌手 |
| DELETE | /api/admin/artists/{id} | 删除歌手 |

### 3.4 AlbumController - 专辑管理
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/albums | 分页查询专辑列表 |
| GET | /api/albums/{id} | 获取专辑详情 |
| POST | /api/admin/albums | 新增专辑 |
| PUT | /api/admin/albums/{id} | 更新专辑 |
| DELETE | /api/admin/albums/{id} | 删除专辑 |

### 3.5 SongController - 歌曲管理
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/songs | 分页查询歌曲列表 |
| GET | /api/songs/{id} | 获取歌曲详情 |
| GET | /api/songs/{id}/stream | 流式播放歌曲 |
| POST | /api/admin/songs | 上传歌曲 |
| PUT | /api/admin/songs/{id} | 更新歌曲信息 |
| DELETE | /api/admin/songs/{id} | 删除歌曲 |

### 3.6 PlaylistController - 歌单管理
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/playlists | 查询公开歌单 |
| GET | /api/playlists/my | 查询我的歌单 |
| GET | /api/playlists/{id} | 获取歌单详情 |
| POST | /api/playlists | 创建歌单 |
| PUT | /api/playlists/{id} | 更新歌单 |
| DELETE | /api/playlists/{id} | 删除歌单 |
| POST | /api/playlists/{id}/songs | 添加歌曲到歌单 |
| DELETE | /api/playlists/{id}/songs/{songId} | 从歌单移除歌曲 |

### 3.7 FavoriteController - 收藏管理
| Method | Path | Description |
|--------|------|-------------|
| GET | /api/favorites | 获取收藏列表 |
| POST | /api/favorites/{songId} | 收藏歌曲 |
| DELETE | /api/favorites/{songId} | 取消收藏 |

### 3.8 FileController - 文件上传
| Method | Path | Description |
|--------|------|-------------|
| POST | /api/upload/image | 上传图片 |
| POST | /api/upload/music | 上传音乐文件 |

## 4. UI/UX 规范

### 4.1 色彩系统
```scss
// 主色调
$primary-color: #1DB954;      // Spotify绿
$primary-light: #1ED760;
$primary-dark: #169C46;

// 背景色
$bg-dark: #121212;            // 深色背景
$bg-card: #181818;            // 卡片背景
$bg-hover: #282828;           // 悬停背景
$bg-light: #F5F5F5;           // 浅色背景(管理端)

// 文字色
$text-primary: #FFFFFF;
$text-secondary: #B3B3B3;
$text-dark: #333333;

// 功能色
$success: #52C41A;
$warning: #FAAD14;
$error: #FF4D4F;
```

### 4.2 字体规范
- 标题: 18px/20px/24px, font-weight: 600
- 正文: 14px, font-weight: 400
- 辅助文字: 12px, font-weight: 400
- 字体族: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'PingFang SC', 'Microsoft YaHei'

### 4.3 间距规范
- 基础单位: 4px
- 常用间距: 8px, 12px, 16px, 24px, 32px
- 卡片内边距: 16px
- 页面边距: 24px

### 4.4 圆角规范
- 按钮: 20px (胶囊形)
- 卡片: 8px
- 输入框: 4px
- 头像: 50%

### 4.5 阴影规范
```scss
$shadow-sm: 0 2px 8px rgba(0, 0, 0, 0.15);
$shadow-md: 0 4px 16px rgba(0, 0, 0, 0.2);
$shadow-lg: 0 8px 24px rgba(0, 0, 0, 0.25);
```
