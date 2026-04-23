# 工科院失物招领系统

一个基于 Web 技术的校园失物招领管理平台，采用前后端分离架构开发。

## 技术栈

### 后端
- Spring Boot 2.7.18
- MyBatis Plus 3.5.3
- MySQL
- JWT 认证
- Redis 缓存

### 前端
- Vue 3
- Vite
- Element Plus
- Pinia 状态管理
- Vue Router
- Axios
- ECharts

## 功能模块

### 用户模块
- 用户注册、登录
- 个人信息管理
- 权限控制（普通用户/管理员）

### 失物管理
- 发布失物信息
- 查看失物列表
- 失物详情
- 搜索筛选

### 招领管理
- 发布招领信息
- 查看招领列表
- 招领详情
- 搜索筛选

### 举报管理
- 举报违规信息
- 管理员审核举报

### 公告管理
- 系统公告发布
- 查看公告列表

### 消息管理
- 用户间消息通知

### 分类管理
- 物品分类维护

### 数据统计
- 失物招领数据统计
- 可视化图表展示

## 项目结构

```
lost-found-backend/          # 后端项目
├── src/main/java/
│   └── com/lostfound/
│       ├── annotation/      # 自定义注解
│       ├── common/          # 通用类
│       ├── config/          # 配置类
│       ├── controller/      # 控制器
│       ├── entity/          # 实体类
│       ├── exception/       # 异常处理
│       ├── interceptor/     # 拦截器
│       ├── mapper/          # 数据访问层
│       ├── service/         # 业务逻辑
│       └── util/            # 工具类
├── sql/                     # 数据库脚本
└── pom.xml

lost-found-frontend/         # 前端项目
├── src/
│   ├── api/                 # API 接口
│   ├── layouts/             # 布局组件
│   ├── router/              # 路由配置
│   ├── stores/              # 状态管理
│   ├── styles/              # 样式文件
│   ├── utils/               # 工具函数
│   └── views/               # 页面组件
├── index.html
└── package.json
```

## 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.x
- MySQL 5.7+
- Node.js 14+
- npm 或 yarn

### 后端配置

1. 创建数据库并导入 SQL 文件：
```bash
mysql -u root -p < lost-found-backend/sql/lost_found.sql
```

2. 修改配置文件 `lost-found-backend/src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/lost_found
    username: your_username
    password: your_password
```

3. 启动后端服务：
```bash
cd lost-found-backend
mvn spring-boot:run
```

后端服务默认运行在 http://localhost:8080

### 前端配置

1. 安装依赖：
```bash
cd lost-found-frontend
npm install
```

2. 启动开发服务器：
```bash
npm run dev
```

前端默认运行在 http://localhost:5173

### 生产构建

```bash
# 前端构建
cd lost-found-frontend
npm run build
```

## 数据库表

- 用户表 (user)
- 分类表 (category)
- 失物信息表 (lost_item)
- 招领信息表 (found_item)
- 公告表 (notice)
- 消息表 (message)
- 收藏表 (user_collection)
- 举报表 (report)
- 操作日志表 (operation_log)

## 接口文档

接口遵循 RESTful 风格，返回统一的 JSON 格式：

```json
{
  "code": 200,
  "data": {},
  "msg": "操作成功"
}
```

## 许可证

MIT License
