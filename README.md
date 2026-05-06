# 📚 前后端分离式图书管理系统

> 一个功能完善的现代化图书管理系统，采用 Vue 3 + Spring Boot 前后端分离架构。

## 🏗️ 系统架构

```mermaid
graph TB
    subgraph Frontend["前端 Vue 3"]
        UI[Element Plus UI]
        Router[Vue Router]
        Store[Pinia Store]
    end
    
    subgraph Backend["后端 Spring Boot"]
        Controller[REST API]
        Service[业务逻辑]
        Security[JWT 认证]
    end
    
    subgraph Database["MySQL 8.0"]
        DB[(数据存储)]
    end
    
    Frontend --> Backend --> Database
```

---

## 🛠 技术栈

| 层级 | 技术 |
|------|------|
| **Frontend** | Vue 3 + Element Plus + Vite + Pinia + Vue Router |
| **Backend** | Java 17 + Spring Boot 3.2 + MyBatis-Plus + JWT |
| **Database** | MySQL 8.0 |
| **Deploy** | Nginx + Spring Boot + MySQL |

---

## 🚀 快速启动

### 前置条件
- JDK 17
- Maven 3.9+
- Node.js 20+
- MySQL 8.0 或兼容版本

### 1. 初始化数据库

先创建数据库并导入初始化脚本：

```bash
mysql -uroot -p < db/init.sql
```

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

默认后端端口为 `8080`，数据库连接可通过 `SPRING_DATASOURCE_HOST`、`SPRING_DATASOURCE_PORT`、`SPRING_DATASOURCE_DB`、`SPRING_DATASOURCE_USERNAME`、`SPRING_DATASOURCE_PASSWORD` 覆盖。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

默认前端开发地址为 `http://localhost:5173`。

---

## 🔗 服务地址

| 服务 | 地址 |
|------|------|
| **前端** | http://localhost:5173 |
| **后端 API** | http://localhost:8080/api |
| **数据库** | localhost:3306 |

---

## 🧪 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 普通用户 | user1 | 123456 |

---

## 📖 功能模块

### 用户端功能
- ✅ 用户注册/登录
- ✅ 图书浏览与搜索
- ✅ 图书详情查看
- ✅ 图书借阅/归还/续借
- ✅ 个人借阅记录
- ✅ 个人信息管理
- ✅ 密码修改

### 管理端功能
- ✅ 仪表盘数据统计
- ✅ 图书管理（CRUD）
- ✅ 分类管理（CRUD）
- ✅ 借阅记录管理
- ✅ 用户管理（CRUD）
- ✅ 用户状态管理

---

## 📁 项目结构

```
前后端分离式图书管理系统617/
├── README.md                   # 项目说明
├── frontend/                   # 前端项目
│   ├── nginx.conf
│   ├── package.json
│   ├── public/covers/         # 本地封面图片
│   └── src/
│       ├── api/               # API接口封装
│       ├── assets/            # 静态资源
│       ├── layouts/           # 布局组件
│       ├── router/            # 路由配置
│       ├── stores/            # Pinia状态管理
│       ├── utils/             # 工具函数
│       └── views/             # 页面组件
├── backend/                    # 后端项目
│   ├── pom.xml
│   └── src/main/java/com/library/
│       ├── common/            # 通用类(Result等)
│       ├── config/            # 配置类
│       ├── controller/        # 控制器
│       ├── dto/               # 数据传输对象
│       ├── entity/            # 实体类
│       ├── exception/         # 异常处理
│       ├── mapper/            # MyBatis映射
│       ├── security/          # JWT安全过滤器
│       ├── service/           # 服务层
│       └── utils/             # 工具类(JwtUtils等)
└── db/
    └── init.sql               # 数据库初始化
```

---

## 🔧 专业工程实践

### 1. 日志系统
- 使用 SLF4J + Logback 标准日志框架
- 分级日志输出 (DEBUG/INFO/WARN/ERROR)
- 后端控制台输出接口调用、权限校验和 SQL 执行日志

### 2. 错误处理
- 全局异常处理器 (`GlobalExceptionHandler`)
- 统一响应格式 (`Result<T>`)
- 前端 Axios 拦截器处理错误

### 3. 数据校验
- 后端使用 Jakarta Validation 参数校验
- 前端 Element Plus 表单校验
- 业务规则校验 (借阅限制、库存检查等)

### 4. 接口设计
- RESTful API 规范
- JWT 无状态认证
- 基于角色的访问控制 (RBAC)

### 5. 生产级特性

| 特性 | 状态 |
|------|------|
| 响应式布局 | ✅ |
| 数据持久化 | ✅ |
| 密码加密 (BCrypt) | ✅ |
| CORS 跨域支持 | ✅ |
| 分页查询 | ✅ |
| 模块化架构 | ✅ |

---

## ❓ 常见问题

**Q: 启动后无法访问?**  
A: 先确认后端 `8080` 端口和前端 `5173` 端口已启动，再检查前端代理和数据库连接配置。

**Q: 中文显示乱码?**  
A: 数据库和应用均配置 UTF-8MB4 编码，如有问题请清除数据后重新构建。

**Q: admin 无法登录?**  
A: 应用启动时会自动修复密码，确保等待后端完全启动后再尝试登录。

---

## 📷 功能截图

系统包含以下主要页面：
- 登录/注册页面
- 仪表盘（数据统计）
- 图书浏览与搜索
- 图书详情页
- 我的借阅记录
- 个人中心
- 图书管理（管理员）
- 分类管理（管理员）
- 借阅管理（管理员）
- 用户管理（管理员）

---

# 📚 项目详细技术文档

以下内容补充了项目概述、架构细节、数据库设计及开发相关规范。

## 1. 项目概述
本项目是一个基于现代化技术栈（Vue 3 + Spring Boot 3）构建的前后端分离图书管理系统。旨在解决传统图书管理效率低下、借阅流程繁琐等问题。系统服务于两类用户：
- **普通读者**：提供图书检索、在线借阅、个人中心管理等功能。
- **管理员**：提供图书入库、分类维护、用户管理、数据统计等后台管理功能。

## 2. 系统架构设计
系统采用典型的分层架构设计：
- **展示层 (Frontend)**：使用 Vue 3 SPA 单页面应用，负责页面交互与数据展示。通过 Axios 与后端通信。
- **网关层 (Nginx)**：负责静态资源服务及 API 请求的反向代理。
- **业务层 (Backend)**：Spring Boot 应用，提供 RESTful API，处理核心业务逻辑（借阅、归还、权限验证）。
- **数据层 (Database)**：MySQL 8.0 存储业务数据，MyBatis-Plus 负责 ORM 映射。

## 3. 技术选型说明
- **前端框架**：Vue 3 + Composition API，提供更好的逻辑复用和更强的类型推导。
- **UI 组件库**：Element Plus，成熟的企业级后台组件库。
- **状态管理**：Pinia，比 Vuex 更轻量、API 更直观的状态管理库。
- **后端框架**：Spring Boot 3.2，最新的 Java 开发框架，支持 JDK 17。
- **ORM 框架**：MyBatis-Plus，简化 SQL 操作，提供强大的 CRUD 能力。
- **安全认证**：Spring Security + JWT，实现无状态的分布式认证方案。
- **部署方式**：前端构建后由 Nginx 提供静态资源，后端以 Spring Boot 服务运行，数据持久化在 MySQL 中。

## 4. 数据库设计 (Database Design)

### 4.1 实体关系图 (ER)
- `User` (1) ---- (N) `BorrowRecord`
- `Book` (1) ---- (N) `BorrowRecord`
- `Category` (1) ---- (N) `Book`
- `Role` (1) ---- (N) `User`

### 4.2 核心数据表

**sys_role (角色表)**
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | INT | 主键 |
| name | VARCHAR(50) | 角色名称 (Unique) |
| code | VARCHAR(50) | 角色编码 (Unique) |
| description | VARCHAR(255) | 角色描述 |
| permissions | TEXT | 权限列表(JSON) |

**sys_user (用户表)**
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键 |
| username | VARCHAR(50) | 用户名 (Unique) |
| password | VARCHAR(255) | BCrypt加密密码 |
| email | VARCHAR(100) | 邮箱 |
| phone | VARCHAR(20) | 手机号 |
| avatar | VARCHAR(255) | 头像URL |
| role_id | INT | 关联角色ID |
| status | TINYINT | 0:禁用, 1:正常 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

**category (分类表)**
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | INT | 主键 |
| name | VARCHAR(50) | 分类名称 (Unique) |
| description | VARCHAR(255) | 分类描述 |
| parent_id | INT | 父分类ID (0为顶级) |
| sort_order | INT | 排序号 |

**book (图书表)**
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键 |
| isbn | VARCHAR(20) | ISBN编号 (Unique) |
| title | VARCHAR(200) | 书名 |
| author | VARCHAR(100) | 作者 |
| publisher | VARCHAR(100) | 出版社 |
| publish_date | DATE | 出版日期 |
| cover_image | VARCHAR(255) | 封面图片URL |
| description | TEXT | 图书简介 |
| price | DECIMAL(10,2) | 定价 |
| category_id | INT | 分类ID |
| total_stock | INT | 总库存 |
| available_stock | INT | 可借数量 |
| status | TINYINT | 0:下架, 1:上架 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

**borrow_record (借阅记录表)**
| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| book_id | BIGINT | 图书ID |
| borrow_date | DATETIME | 借阅日期 |
| due_date | DATETIME | 应还日期 |
| return_date | DATETIME | 实际归还日期 |
| status | TINYINT | 1:借阅中, 2:已归还, 3:已逾期 |
| remark | TEXT | 备注 |
| created_at | DATETIME | 创建时间 |

## 5. API接口规范

系统遵循 RESTful 风格，统一响应结构：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

### 核心接口示例
- **认证**
  - `POST /api/auth/login` - 用户登录
  - `POST /api/auth/register` - 用户注册
- **图书**
  - `GET /api/books` - 分页获取图书列表
  - `POST /api/books` - 新增图书 (Admin)
  - `PUT /api/books/{id}` - 更新图书 (Admin)
- **借阅**
  - `POST /api/borrow/{bookId}` - 借阅图书
  - `POST /api/borrow/return/{recordId}` - 归还图书

## 6. 前端页面设计
- **布局设计**：Layout 组件封装 Sidebar 和 Header，通过 `<router-view>` 渲染主内容。
- **路由鉴权**：全局路由守卫 `router.beforeEach` 检查 Token，未登录拦截至登录页。管理员路由配置 `meta: { roles: ['ADMIN'] }` 进行权限控制。
- **交互设计**：
  - 加载状态：所有异步操作均配置 `v-loading` 或按钮 loading 状态。
  - 消息提示：成功/失败操作调用 `ElMessage` 反馈。
  - 确认机制：敏感操作（删除、借阅）使用 `ElMessageBox` 二次确认。

## 7. 开发环境配置
若需在本地开发调试：
1. **数据库**：
   - 安装 MySQL 8.0
   - 创建数据库 `library`
   - 导入 `db/init.sql`
2. **后端启动**：
   - 修改 `application.yml` 中的数据库配置
   - 运行 `LibraryApplication.java`
3. **前端启动**：
   - 进入 `frontend` 目录
   - 运行 `npm install`
   - 运行 `npm run dev`

## 8. 核心功能模块实现方案

### 8.1 图书借阅逻辑
1. **校验**：检查用户状态、图书库存、用户当前借阅数量。
2. **锁定**：使用 `@Transactional` 开启事务。
3. **扣减**：执行 `UPDATE book SET available_stock = available_stock - 1 WHERE id = ? AND available_stock > 0`。通过 SQL 层面的原子更新防止超卖。
4. **记录**：插入 `borrow_record` 记录，计算 `due_date`。
5. **完成**：提交事务，返回成功。

### 8.2 安全认证
- 集成 Spring Security 过滤器链。
- 自定义 `JwtAuthenticationFilter` 解析 Header 中的 Token。
- 验证通过后将 `UserDetails` 放入 `SecurityContextHolder`。
- 控制器方法通过 `@PreAuthorize("hasRole('ADMIN')")` 进行细粒度权限控制。

## 9. 测试策略
- **单元测试**：针对 Service 层业务逻辑进行 JUnit 测试。
- **接口测试**：使用 Postman Collection 覆盖所有 Controller 接口。
- **集成测试**：启动 MySQL、后端和前端后，覆盖端到端流程测试（注册 -> 登录 -> 借书 -> 还书）。
- **边界测试**：测试库存为0时的借阅、用户禁用后的登录等异常场景。

## 10. 部署流程
1. **生产环境准备**：一台安装 JDK 17、Node.js、Nginx 和 MySQL 的 Linux 服务器。
2. **代码获取**：克隆仓库。
3. **配置调整**：通过环境变量配置数据库连接、JWT 密钥和端口。
4. **构建前端**：
   ```bash
   cd frontend && npm install && npm run build
   ```
5. **启动后端**：将前端构建产物交给 Nginx，后端通过 `java -jar` 或进程管理工具运行。
6. **验证**：访问前端域名，并检查 `/api/auth/login` 等接口可用。

## 11. 项目进度计划
- **阶段一：需求分析与设计** (已完成)
  - 确定功能模块
  - 数据库表结构设计
  - API 接口定义
- **阶段二：后端核心开发** (已完成)
  - Spring Boot 框架搭建
  - MyBatis-Plus 代码生成
  - 业务逻辑实现
- **阶段三：前端开发** (已完成)
  - Vue 3 项目初始化
  - 页面 UI 实现
  - 前后端接口对接
- **阶段四：测试与优化** (已完成)
  - 功能测试
  - Bug 修复与体验优化
  - 图片资源修复与防盗链处理
- **阶段五：文档与交付** (进行中)
  - 编写详细 README
  - 部署验证与启动说明补齐

---

## 📄 License

MIT License
