# 高校学籍管理系统（前后端分离）技术文档

## 1. 项目概述

本项目为高校学籍管理系统，采用前后端分离架构。

- 后端提供学籍相关的 REST API 与数据库逻辑（视图 / 存储过程 / 触发器 / 约束 / 唯一索引）
- 前端提供管理端界面，用于基础信息、学生、课程、成绩、奖惩、统计与备份恢复操作

对应业务功能：

1) 院系/专业/班级管理
2) 学生信息管理
3) 课程管理
4) 学生成绩管理
5) 学生奖惩管理
6) 视图查询学生信息
7) 存储过程统计男女比例
8) 触发器维护班级人数
9) 数据备份与恢复

---

## 2. 技术栈

### 后端
- Java 17+
- Spring Boot 3.2
- MyBatis 3
- MySQL 8
- Springdoc OpenAPI (Swagger UI)

### 前端
- Vue 3
- Vite
- TypeScript
- Element Plus
- Axios

---

## 3. 项目结构

```
keshe/
├─ backend/                          # 后端工程
│  ├─ src/main/java/com/student
│  │  ├─ controller/                 # REST 接口
│  │  │  ├─ BasicInfoController      # 院系/专业/班级
│  │  │  ├─ StudentController        # 学生管理
│  │  │  ├─ CourseController         # 课程管理
│  │  │  ├─ GradeController          # 成绩管理
│  │  │  ├─ RewardPunishController   # 奖惩管理
│  │  │  └─ SystemController         # 备份恢复
│  │  ├─ entity/                     # 实体模型（含 GradeVO）
│  │  ├─ mapper/                     # MyBatis Mapper 接口
│  │  ├─ service/                    # 业务服务
│  │  └─ config/                     # 配置（CORS / 全局异常处理）
│  ├─ src/main/resources
│  │  ├─ mapper/                     # MyBatis XML 映射文件
│  │  └─ application.yml             # 数据库与服务器配置
│  └─ init.sql                       # 数据库初始化脚本
└─ frontend/                         # 前端工程
   ├─ src/api/                       # API 封装（http / basic / students / courses / grades / rewards / system）
   ├─ src/views/                     # 页面组件（10 个页面）
   ├─ src/layouts/                   # 布局组件
   └─ src/router/                    # 路由配置
```

---

## 4. 系统设计

### 4.1 数据库设计

#### 数据表与依赖关系

```
department ──┐
             ├── major ── clazz ── student ──┬── grade
             │                               ├── reward_punish
             └── course ─────────────────────┘
```

**数据录入顺序**：院系 → 专业 → 班级 → 学生 + 课程 → 成绩 / 奖惩

#### 约束设计

| 约束类型 | 表 | 说明 |
|---------|-----|------|
| 外键 | major.dept_id → department.id | 专业必须属于一个院系 |
| 外键 | clazz.major_id → major.id | 班级必须属于一个专业 |
| 外键 | student.class_id → clazz.id | 学生必须属于一个班级 |
| 外键 | grade.student_id → student.id | 成绩必须关联一个学生 |
| 外键 | grade.course_id → course.id | 成绩必须关联一门课程 |
| 外键 | reward_punish.student_id → student.id | 奖惩必须关联一个学生 |
| 唯一 | department.name | 院系名不能重复 |
| 唯一 | major(name, dept_id) | 同院系下专业名不能重复 |
| 唯一 | clazz(name, major_id) | 同专业下班级名不能重复 |
| 唯一 | course.name | 课程名不能重复 |
| 唯一 | grade(student_id, course_id) | 同一学生同一课程只能有一条成绩 |
| 主键 | student.id (学号) | 学号唯一标识学生 |

#### 视图与存储过程

- **视图** `v_student_info`：联表查询学生与院系/专业/班级信息
- **存储过程** `sp_count_student_gender`：统计各院系/专业的男女人数
- **触发器** `tr_student_insert/update/delete`：自动维护班级人数（student_count）

### 4.2 后端设计

- Spring Boot 启动 Web 服务，暴露 REST API
- MyBatis 负责 SQL 映射与数据持久化
- **全局异常处理** `GlobalExceptionHandler`：捕获数据库约束异常，返回中文错误提示
  - 外键冲突 → 具体提示哪个关联数据不存在
  - 唯一键重复 → 提示哪个字段已存在
  - 返回 HTTP 400（业务错误）而非 500

### 4.3 前端设计

- Vue 3 + Element Plus 构建管理端 UI
- Axios 封装 HTTP 客户端，错误拦截器自动提取后端中文错误消息
- Router + Layout 组织 10 个页面
- 所有提交按钮带 loading 状态防重复提交
- 所有删除操作带确认弹窗
- 操作失败时显示具体原因（非泛化的"操作失败"）

---

## 5. 接口文档

### 5.1 基础信息管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/basic/dept` | 新增院系 |
| GET | `/api/basic/depts` | 查询所有院系 |
| DELETE | `/api/basic/dept/{id}` | 删除院系（有专业时拒绝） |
| POST | `/api/basic/major` | 新增专业 |
| GET | `/api/basic/majors` | 查询所有专业 |
| DELETE | `/api/basic/major/{id}` | 删除专业（有班级时拒绝） |
| POST | `/api/basic/clazz` | 新增班级 |
| GET | `/api/basic/clazzes` | 查询所有班级（含触发器更新的学生人数） |
| DELETE | `/api/basic/clazz/{id}` | 删除班级 |

### 5.2 学生管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/students` | 新增学生 |
| DELETE | `/api/students/{id}` | 删除学生（级联删除成绩/奖惩） |
| PUT | `/api/students/{id}` | 更新学生信息 |
| GET | `/api/students/{id}` | 按学号查询 |
| GET | `/api/students/details` | 视图查询（含院系/专业/班级） |
| GET | `/api/students/stats` | 性别统计（调用存储过程） |

### 5.3 课程管理

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/courses` | 查询所有课程 |
| POST | `/api/courses` | 新增课程 |
| PUT | `/api/courses/{id}` | 更新课程 |
| DELETE | `/api/courses/{id}` | 删除课程（有成绩引用时拒绝） |

### 5.4 成绩管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/grades` | 录入成绩 |
| GET | `/api/grades/{studentId}` | 查询学生成绩（含姓名+班级，学生不存在返回 404） |
| PUT | `/api/grades` | 更新成绩 |

### 5.5 奖惩管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/rewards` | 新增奖惩记录 |
| GET | `/api/rewards/{studentId}` | 查询学生奖惩记录 |

### 5.6 系统管理

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/system/backup?path=...` | 数据库备份 |
| POST | `/api/system/restore?path=...` | 数据库恢复 |

---

## 6. 运行与使用

### 6.1 数据库准备
1. 确保 MySQL 服务已启动
2. 创建数据库：`CREATE DATABASE student_db;`
3. 执行初始化脚本：`mysql -u root -p student_db < backend/init.sql`
4. 表结构就绪后即可启动后端

### 6.2 一键启动（推荐）

根目录提供三个 PowerShell 脚本：

| 脚本 | 作用 |
|------|------|
| `start-all.ps1` | 同时启动前后端（打开两个新窗口） |
| `start-backend.ps1` | 单独启动后端 |
| `start-frontend.ps1` | 单独启动前端（首次自动 `npm install`） |

> 注意：脚本中硬编码了 `JAVA_HOME` 和 `Maven` 路径，使用前需按自己环境修改。

### 6.3 手动启动后端
1. 修改数据库配置：`backend/src/main/resources/application.yml`
2. 进入后端目录，执行：`mvn spring-boot:run`
3. 默认端口：`8088`
4. Swagger 文档：`http://localhost:8088/swagger-ui.html`

### 6.4 手动启动前端
1. 进入前端目录
2. 安装依赖：`npm install`
3. 启动开发服务器：`npm run dev`
4. 浏览器访问：`http://localhost:5173`

### 6.5 使用流程
1. 打开前端页面，按左侧菜单顺序逐级添加数据
2. **院系管理** → **专业管理** → **班级管理** → **学生管理** + **课程管理** → **成绩管理** / **奖惩管理**
3. 每个页面的删除操作都会弹出确认框
4. 操作失败时会显示具体原因（如"该学生不存在，请先在学生管理中添加学生信息"）

---

## 7. 常见问题

**Q1: 后端启动报端口占用？**
- 端口 8088 被占用时，杀掉占用进程或修改 `application.yml` 中的 `server.port`

**Q2: 录入成绩报"学生不存在"？**
- 成绩依赖学生和课程，需先在学生管理和课程管理中录入数据，再录入成绩

**Q3: 删除院系报"院系下还有专业"？**
- 存在外键约束，需按依赖顺序从下级开始逐级删除

**Q4: 添加数据报"已存在，请勿重复添加"？**
- 系统已配置唯一约束，院系名、同院系下的专业名、同专业下的班级名、课程名、同学生同课程的成绩均不可重复

**Q5: 课程下拉框为空？**
- 进入"课程管理"页面，先添加课程，再回到成绩管理页面即可选择

**Q6: 备份/恢复失败？**
- 确认系统环境变量中有 `mysqldump` 和 `mysql` 命令，且备份路径的目录存在

**Q7: 前端修改未生效？**
- Vite 支持热更新，刷新浏览器即可。如路由改变，可能需要手动刷新
