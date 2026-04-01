# 🎵 在线音乐播放器 (Online Music Player)

基于 Spring Boot 3 + Vue 3 + MySQL 的在线音乐播放器系统，支持音乐上传、管理、播放等功能。

## How to Run

### Docker Compose 一键启动（推荐）

```bash
# 1. 克隆项目
git clone <repository-url>
cd music-player

# 2. 复制环境变量配置文件
cp backend/.env.example backend/.env

# 3. 启动所有服务
docker-compose up --build -d

# 4. 等待服务启动完成（约2-3分钟）
docker-compose logs -f
```

> 💡 Mac Apple Silicon (M1/M2/M3) 用户：项目已支持 ARM64 架构，可直接运行。

### 本地开发启动

```bash
# 1. 启动 MySQL
docker-compose up -d mysql

# 2. 启动后端 (端口8080)
cd backend && mvn spring-boot:run

# 3. 启动用户端 (端口5173)
cd frontend-user && npm install && npm run dev

# 4. 启动管理后台 (端口5174)
cd frontend-admin && npm install && npm run dev
```

## Services

| 服务 | 端口 | 描述 |
|------|------|------|
| frontend-user | 8081 | 用户端 - 音乐播放、歌单管理 |
| frontend-admin | 8082 | 管理后台 - 音乐上传、用户管理 |
| backend | 8080 | 后端API服务 |
| swagger-ui | 8080 | API文档 (/swagger-ui.html) |
| mysql | 3306 | MySQL数据库 |

## 测试账号

| 账号 | 密码 | 角色 | 登录入口 |
|------|------|------|----------|
| admin | admin123 | 管理员 | 管理后台 (http://localhost:8082) |
| user | admin123 | 普通用户 | 用户端 (http://localhost:8081) |

> ⚠️ 注意：管理员只能登录管理后台，普通用户只能登录用户端

## 题目内容

帮我生成一个音乐播放器的项目，要求技术用springboot+vue+MySQL

### 功能要求

**用户端功能：**
- 歌曲浏览、搜索、播放
- 收藏管理、歌单创建
- 专辑浏览、热门/最新歌曲
- 播放历史记录

**管理后台功能：**
- 歌曲管理（上传、编辑、上下架）
- 歌手/专辑管理
- 用户管理（管理员增删改）
- 数据统计（播放趋势、热门排行）

### 技术栈要求

- 后端: Java 17 + Spring Boot 3 + MyBatis-Plus + MySQL 8.0
- 前端: Vue 3 + Element Plus + Pinia
- 部署: Docker + Nginx

---

## 📋 详细文档目录

- [环境变量配置](#环境变量配置)
- [数据初始化](#数据初始化)
- [API文档](#api文档)
- [功能模块](#功能模块)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [测试](#测试)

## ⚙️ 环境变量配置

项目支持通过环境变量配置敏感信息，避免硬编码。

### 后端环境变量

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| `DB_HOST` | 数据库主机 | localhost |
| `DB_PORT` | 数据库端口 | 3306 |
| `DB_NAME` | 数据库名称 | music_player |
| `DB_USERNAME` | 数据库用户名 | root |
| `DB_PASSWORD` | 数据库密码 | root123456 |
| `JWT_SECRET` | JWT签名密钥 | (内置默认值) |
| `JWT_EXPIRATION` | JWT过期时间(ms) | 86400000 |
| `UPLOAD_PATH` | 文件上传路径 | /app/uploads |

### 前端环境变量

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| `VITE_API_BASE_URL` | API基础地址 | /api |

## 📊 数据初始化

Spring Boot 启动时会自动执行数据初始化：
- `schema.sql` - 创建数据库表结构（9张表）
- `data.sql` - 导入示例数据

### 初始数据内容

| 数据类型 | 数量 | 说明 |
|----------|------|------|
| 管理员账号 | 1 | admin / admin123 |
| 测试用户 | 1 | user / admin123 |
| 示例歌手 | 8 | 周杰伦、林俊杰等 |
| 示例专辑 | 8 | 范特西、她说等 |
| 示例歌曲 | 30 | 各专辑歌曲 |
| 示例歌单 | 4 | 公开歌单 |

## 📖 API文档

项目集成了 SpringDoc OpenAPI (Swagger)。

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs

### 主要接口模块

| 模块 | 路径 | 说明 |
|------|------|------|
| 认证模块 | `/api/auth/*` | 登录、注册、用户信息 |
| 歌曲模块 | `/api/songs/*` | 歌曲列表、详情、播放 |
| 歌手模块 | `/api/artists/*` | 歌手列表、详情 |
| 专辑模块 | `/api/albums/*` | 专辑列表、详情 |
| 歌单模块 | `/api/playlists/*` | 歌单CRUD、歌曲管理 |
| 收藏模块 | `/api/favorites/*` | 收藏/取消收藏 |
| 统计模块 | `/api/stats/*` | 播放统计、排行榜 |
| 文件上传 | `/api/upload/*` | 图片、音乐上传 |

## 🎯 功能模块

### 用户端 (frontend-user)
- 🎵 音乐播放：播放、暂停、上一首、下一首、进度控制、音量调节
- 📋 歌单管理：创建、编辑、删除个人歌单，添加/移除歌曲
- ❤️ 收藏功能：收藏喜欢的歌曲，查看收藏列表
- 🔍 搜索功能：按歌曲名、歌手、专辑搜索
- 💿 专辑浏览：查看专辑列表和详情
- 🔥 热门推荐：热门歌曲、最新上架

### 管理后台 (frontend-admin)
- 📊 数据概览：播放趋势、用户增长、热门排行
- 🎤 歌手管理：新增、编辑、删除歌手信息
- 💿 专辑管理：新增、编辑、删除专辑，关联歌曲
- 🎵 歌曲管理：上传、编辑、上下架歌曲
- 👥 用户管理：查看用户、管理管理员、禁用/启用账号

## 🛠 技术栈

### 后端
- Java 17 + Spring Boot 3.2 + MyBatis-Plus 3.5
- MySQL 8.0 + JWT (jjwt 0.12)
- SpringDoc OpenAPI 2.3

### 前端
- Vue 3 + Vite + Element Plus
- Pinia + Axios + ECharts

### 部署
- Docker + Docker Compose + Nginx

## 📁 项目结构

```
music-player/
├── backend/                    # 后端服务
│   ├── src/main/java/com/music/
│   │   ├── config/             # 配置类
│   │   ├── controller/         # 控制器 (9个)
│   │   ├── service/            # 服务层 (10个)
│   │   ├── mapper/             # 数据访问层 (9个)
│   │   ├── entity/             # 实体类 (9个)
│   │   ├── dto/                # 数据传输对象
│   │   ├── vo/                 # 视图对象
│   │   └── ...
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   ├── schema.sql
│   │   └── data.sql
│   ├── src/test/               # 单元测试
│   └── .env.example            # 环境变量示例
├── frontend-user/              # 用户端
│   └── src/
│       ├── views/              # 页面组件 (9个)
│       ├── components/         # 公共组件 (3个)
│       └── ...
├── frontend-admin/             # 管理后台
│   └── src/
│       └── views/              # 页面组件 (5个)
├── docker-compose.yml
└── README.md
```

## 🧪 测试

### 运行后端测试

```bash
cd backend
mvn test
```

### 测试覆盖

| 测试类 | 覆盖模块 | 测试内容 |
|--------|----------|----------|
| AuthServiceTest | 认证服务 | 登录、注册、权限验证 |
| UserServiceTest | 用户服务 | 增删改、admin保护 |
| SongServiceTest | 歌曲服务 | 获取详情、播放记录、状态更新 |
| PlaylistServiceTest | 歌单服务 | CRUD、权限验证、歌曲管理 |
| PasswordUtilTest | 密码工具 | 加密、验证 |
| AuthControllerTest | 认证接口 | 登录API、参数校验 |

测试使用 H2 内存数据库，配置文件：`src/test/resources/application-test.yml`

## 📝 License

MIT License
