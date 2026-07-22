# Campus Secondhand - 校园二手交易平台

基于 Spring Boot 的废旧物品再利用平台，旨在为用户提供一个便捷、安全的废旧物品交易渠道。

## 技术栈

### 后端
- **框架**: Spring Boot 3.1.2
- **语言**: Java 17
- **ORM**: MyBatis-Plus 3.5.3.1
- **数据库**: MySQL
- **认证**: JWT

### 前端
- **框架**: Vue 3
- **构建工具**: Vite
- **UI组件**: Element Plus
- **状态管理**: Pinia
- **路由**: Vue Router

## 项目结构

```
campus-secondhand/
├── afterend/          # 后端项目
│   └── campussecondhand/
│       ├── src/main/java/com/example/campussecondhand/
│       └── src/main/resources/
├── frontend/          # 前端项目
│   └── campus-secondhand/
│       └── src/
└── README.md
```

## 快速开始

### 后端启动

```bash
cd afterend/campussecondhand
mvn spring-boot:run
```

后端服务运行在 `http://localhost:8080`

### 前端启动

```bash
cd frontend/campus-secondhand
npm install
npm run dev
```

前端服务运行在 `http://localhost:5173`

### 数据库配置

在 `application.properties` 中配置数据库连接：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/waste_recycle_platform
spring.datasource.username=root
spring.datasource.password=your_password
```

## 功能模块

- 用户管理模块（注册、登录、个人资料）
- 物品管理模块（发布、编辑、搜索、分类）
- 交易管理模块（订单、消息通知）
- 交互功能模块（收藏、联系卖家）

## 许可证

MIT License
