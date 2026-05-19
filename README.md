# GameVault - 游戏分析分享平台

一个类似 gamer520.com 的游戏分析分享网站，使用 Vue 3 + Spring Boot 开发。

## 技术栈

**后端：**
- Spring Boot 2.7.18
- Spring Security + JWT
- Spring Data JPA
- MySQL 8.0
- MyBatis

**前端：**
- Vue 3
- Vue Router 4
- Vuex
- Element Plus
- Vite
- SCSS

## 项目结构

```
GameVault/
├── src/main/java/com/gamevault/
│   ├── Gamer520Application.java      # 启动类
│   ├── entity/                        # 实体类
│   │   ├── User.java
│   │   ├── GameArticle.java
│   │   └── Comment.java
│   ├── repository/                    # 数据访问层
│   ├── service/                       # 业务逻辑层
│   ├── controller/                    # 控制器
│   ├── security/                      # 安全相关（JWT等）
│   ├── config/                        # 配置类
│   └── dto/                           # 数据传输对象
│   └── src/main/
│       ├── resources/
│       │   └── application.properties # 配置文件
│       └── webapp/vue/                # Vue前端
│           ├── src/
│           │   ├── views/             # 页面组件
│           │   ├── router/            # 路由配置
│           │   ├── store/             # 状态管理
│           │   ├── assets/            # 静态资源
│           │   └── App.vue, main.js
│           ├── package.json
│           └── vite.config.js
```

## 快速开始

### 1. 配置数据库

```bash
# 启动 MySQL
sudo service mysql start

# 创建数据库
sudo mysql -e "CREATE DATABASE gamevault CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
```

### 2. 启动后端

```bash
cd ~/桌面/GameVault
mvn spring-boot:run
```

后端地址：http://localhost:8080

### 3. 启动前端

```bash
cd ~/桌面/GameVault/src/main/webapp/vue
npm install
npm run dev
```

前端地址：http://localhost:3000

## 功能

- [x] 用户注册/登录（JWT认证）
- [x] 游戏文章列表/详情
- [x] 分类浏览（PC/Switch/PS）
- [x] VIP下载链接控制
- [x] 用户个人主页
- [ ] 评论区（开发中）
- [ ] VIP会员系统（计划中）

## 数据库表

启动应用后 JPA 会自动创建以下表：
- `users` - 用户表
- `game_articles` - 游戏文章表
- `comments` - 评论表

## 配置说明

修改 `src/main/resources/application.properties`：
- 数据库连接信息
- JWT密钥
- 文件上传大小限制

## GitHub 上传

当你准备好上传到 GitHub 时，执行：
```bash
cd ~/桌面/GameVault
git init
git add .
git commit -m "GameVault v1.0.0"
git remote add origin https://github.com/你的用户名/你的仓库名.git
git push -u origin master
```