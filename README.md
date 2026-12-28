# 大学成绩管理系统（University Grade Management System）

> 《Java Web 应用》课程设计 —— 基于 **Spring Boot 4 + Vue 3** 的前后端分离教学成绩管理平台

系统面向高校教务场景，覆盖 **教务管理员、教师、学生** 三类角色，打通"院系班级基础数据维护 → 课程与教学班排课 → 学生选课/退课 → 教师成绩录入与提交 → 管理员审核发布 → 成绩查询、成绩单导出与多维统计分析"的完整业务闭环。

---

## 一、技术栈

| 层次 | 技术选型 |
| --- | --- |
| 后端框架 | Spring Boot 4.2.1（Java 17）、Spring MVC、Spring Validation |
| 持久层 | MyBatis（`mybatis-spring-boot-starter` 4.1.0）+ XML 映射 + MySQL 8.0 |
| 认证鉴权 | JWT（jjwt 0.13.0）+ 自定义拦截器 + `@RequireRole` 角色注解 + BCrypt 密码加密 |
| 前端框架 | Vue 3.5（`<script setup>` 组合式 API）+ Vue Router 4 + Pinia 3 |
| UI / 图表 | Element Plus 2、ECharts 6（封装 `BaseChart` 组件）、自定义响应式样式 |
| 构建工具 | Maven 3.9 / Vite 8 / Node.js 22 |
| 部署运维 | Docker 多阶段构建、Docker Compose、Nginx 静态托管与 `/api` 反向代理 |

## 二、功能概览

### 1. 教务管理员（ADMIN）
- **数据看板**：学生/教师/课程/教学班/选课规模、平均分、及格率、优秀率、成绩分布、学院对比、学期趋势、课程排行
- **学生管理 / 教师管理**：分页检索、新增、编辑、删除、重置登录密码
- **院系班级**：学院、专业、行政班三级组织架构维护
- **课程管理**：课程编号、名称、学分、学时、课程性质、考核方式、开课学院
- **学期管理**：学期起止日期维护，一键设置"当前学期"
- **教学班管理**：课程 + 教师 + 学期 + 容量 + 上课时间地点排定，状态（选课中 / 进行中 / 已结课）
- **成绩审核**：按状态/学期/学院/关键字筛选成绩，单条或批量"通过 / 驳回（填写原因）"，导出 CSV
- **统计分析**：按学期查看学院平均分与及格率、成绩等级分布、课程排行、学期趋势

### 2. 教师（TEACHER）
- **我的教学班**：教学班卡片（学期、时间地点、选课人数、录入进度、草稿/待审核/已通过/已驳回统计）
- **成绩录入**：按学生录入平时成绩（30%）与期末成绩（70%），实时预览总评与绩点；支持保存草稿、全部录入后"保存并提交审核"；已提交/已通过成绩锁定只读；显示管理员驳回原因
- **成绩分析**：基于已发布成绩的总评分布、平均分、最高/最低分、及格率、优秀率
- **导出**：导出教学班成绩单 CSV

### 3. 学生（STUDENT）
- **选课中心**：浏览当前学期"选课中"的教学班，系统自动标记"已选 / 已修读或本学期已选该课程 / 时间冲突（含冲突课程）/ 名额已满"，支持选课与退课
- **我的课表**：按学期查看周课表（周一至周日）与课程清单
- **成绩查询**：已修课程、已获学分、GPA、班级排名、平均分、不及格门数；按学期查看已发布成绩明细
- **我的成绩单**：学期汇总卡片 + 分学期成绩明细，支持导出 CSV

### 4. 通用
- 登录 / 退出（演示账号一键填充）、个人名片、联系方式维护、修改密码

## 三、核心业务规则

1. **成绩计算**：总评成绩 = 平时成绩 × 30% + 期末成绩 × 70%（`HALF_UP` 四舍五入保留 1 位小数）。
2. **绩点（5 分制）**：总评 ≥ 60 时，绩点 = 总评 ÷ 10 − 5（上限 5.0）；总评 < 60 时绩点为 0。
3. **成绩状态机**：`0 草稿 → 1 待审核 → 2 已通过`（发布，学生可见并计入统计）；`1 待审核 → 3 已驳回 → 教师修改后重新提交 → 1 待审核`。
   - 仅"草稿 / 已驳回"可修改；"待审核 / 已通过"锁定只读；
   - 教学班存在待审核成绩时不可重复提交；未全部录入完整成绩不可提交。
4. **选课约束**：
   - 仅可选择"当前学期 + 教学班状态为选课中 + 课程启用"的教学班；
   - 同一学期不可重复选择同一课程的不同教学班；已修读并通过的课程不可重复选；
   - 容量限制；上课时间冲突检测（同一天 + 周次重叠 + 节次重叠）；
   - 退课仅限"选课中"的教学班，且该课程成绩尚未录入、未进入审核流程。
5. **GPA 与排名**：GPA = Σ(绩点 × 学分) ÷ Σ学分（按已发布成绩，保留 2 位小数）；班级排名按 GPA 在行政班内排名（并列同名次）。
6. **权限控制**：JWT 无状态认证，拦截器统一校验 Token 与角色，学生/教师只能访问本人数据（如教师只能操作自己的教学班）。

## 四、项目结构

```
grade-management-system/
├── backend/                         # Spring Boot 4 后端
│   ├── Dockerfile                   # 多阶段构建镜像
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/jxust/grade/
│       │   ├── common/              # Result / PageResult / BusinessException / 全局异常处理
│       │   ├── config/              # CORS 与拦截器注册
│       │   ├── security/            # JWT、LoginUser、UserContext、@RequireRole、AuthInterceptor
│       │   ├── controller/          # Auth / Common / AdminUser / AdminOrg / AdminCourse / AdminScore / AdminDashboard / Teacher / Student
│       │   ├── service/             # AuthService、OrgService、UserAdminService、CourseService、ScoreAdminService、TeacherService、StudentService、StatService
│       │   ├── mapper/              # MyBatis Mapper 接口
│       │   ├── entity/ vo/ dto/     # 实体、视图对象、请求参数
│       │   └── util/                # ScoreUtil（总评/绩点/冲突）、CsvUtil
│       └── resources/
│           ├── application.yml
│           └── mapper/*.xml         # MyBatis XML
├── frontend/                        # Vue 3 前端
│   ├── Dockerfile  nginx.conf
│   ├── package.json  vite.config.js  index.html
│   └── src/
│       ├── api/request.js           # axios 封装 + JWT 注入 + CSV 下载
│       ├── stores/user.js           # Pinia 登录状态
│       ├── router/index.js          # 路由与角色守卫
│       ├── layout/Layout.vue        # 侧边栏 + 顶栏响应式布局
│       ├── components/BaseChart.vue # ECharts 封装
│       ├── styles/index.css         # 全局设计变量与通用样式
│       └── views/
│           ├── Login.vue  Profile.vue
│           ├── admin/    Dashboard、Students、Teachers、Org、Courses、Semesters、TeachingClasses、ScoreAudit、Statistics
│           ├── teacher/  MyClasses、ScoreEntry
│           └── student/  CourseSelect、MyCourses、MyScores、Transcript
├── sql/
│   ├── schema.sql                   # 建库 + 11 张业务表
│   └── data.sql                     # 全量测试数据（可重复执行）
├── docs/
│   ├── 大学成绩管理系统-设计报告.docx
│   ├── AI对话记录.md
│   └── screenshots/                 # 系统运行截图
├── docker-compose.yml               # MySQL + 后端 + 前端 一键部署
├── .gitignore
└── README.md
```

## 五、数据库设计

数据库 `grade_management`（MySQL 8.0，utf8mb4），共 11 张表：

| 表名 | 说明 |
| --- | --- |
| `college` | 学院 |
| `major` | 专业（隶属学院） |
| `clazz` | 行政班（隶属专业，关联辅导员） |
| `sys_user` | 系统账号（admin / 教师 / 学生，BCrypt 密码） |
| `teacher` | 教师档案（关联 `sys_user`、`college`） |
| `student` | 学生档案（关联 `sys_user`、`clazz`） |
| `semester` | 学期（含是否当前学期） |
| `course` | 课程库（学分、学时、性质、开课学院） |
| `teaching_class` | 教学班（课程 + 教师 + 学期 + 容量 + 上课时间地点 + 状态） |
| `enrollment` | 选课记录（学生 + 教学班 + 状态） |
| `score` | 成绩（关联选课，平时/期末/总评/绩点/状态/审核信息） |

## 六、测试数据说明

`sql/data.sql` 由脚本按固定随机种子生成，覆盖多学院、多专业、多班级、多课程、多学期：

| 数据 | 规模 |
| --- | --- |
| 学院 | 4 个（信息工程、经济管理、机械工程、外国语） |
| 专业 | 7 个 |
| 行政班 | 12 个 |
| 教师 | 10 名 |
| 学生 | 78 名 |
| 课程 | 20 门（公共基础 / 专业必修 / 专业选修） |
| 学期 | 3 个（2025-2026 学年第一、二学期，2026-2027 学年第一学期【当前】） |
| 教学班 | 28 个（含选课中 / 进行中 / 已结课） |
| 选课记录 / 成绩 | 307 条（草稿 41、待审核 26、已通过 234、已驳回 6） |

### 演示账号（初始密码均为 `123456`）

| 角色 | 账号 | 说明 |
| --- | --- | --- |
| 管理员 | `admin` | 系统管理员，全部管理权限 |
| 教师 | `T1001` ~ `T1010` | 如 T1001 张伟（教授），T1003 王强（有草稿与待审核成绩） |
| 学生 | 学号，如 `2024020301`（胡曦，软工2401）、`2023010101` | 登录账号即学号 |

## 七、本地开发运行

### 0. 环境要求
- JDK 17 及以上（开发环境使用 JDK 25 验证）
- Maven 3.9+
- Node.js 18+（开发环境 Node 22）
- MySQL 8.0+

### 1. 初始化数据库
```bash
mysql -uroot -p --default-character-set=utf8mb4 < sql/schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < sql/data.sql
```
> `schema.sql` 会先 `DROP DATABASE IF EXISTS grade_management` 再重建，`data.sql` 可重复执行。

### 2. 启动后端
```bash
cd backend
# 通过环境变量覆盖数据库连接（默认 localhost:3306 / root / 123456）
# Windows PowerShell:  $env:DB_PASSWORD="你的密码"
export DB_PASSWORD=你的密码
mvn spring-boot:run
# 或打包运行： mvn -DskipTests package && java -jar target/grade-management.jar
```
后端地址：`http://localhost:8080`，接口统一前缀 `/api`。

`application.yml` 支持的环境变量：`DB_HOST`、`DB_PORT`、`DB_NAME`、`DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET`。

### 3. 启动前端
```bash
cd frontend
npm install
npm run dev     # http://localhost:5173 ，/api 代理至 http://localhost:8080
```

## 八、Docker 部署

```bash
# 在项目根目录（docker-compose.yml 所在目录）
docker compose up -d --build

# 查看容器状态
docker compose ps
docker compose logs -f backend
```

- 前端：`http://localhost`（Nginx 托管静态资源，`/api` 反向代理至 `backend:8080`）
- 后端：`http://localhost:8080/api`
- MySQL：宿主机端口 `3307`（容器内 3306），首次启动自动执行 `sql/schema.sql` 与 `sql/data.sql`
- 自定义数据库密码：`MYSQL_ROOT_PASSWORD=yourpwd docker compose up -d --build`

> 若修改了 `sql/*.sql` 需重新初始化数据：`docker compose down -v` 后再次 `up`。

## 九、主要接口一览

| 模块 | 方法 & 路径 | 说明 |
| --- | --- | --- |
| 认证 | `POST /api/auth/login` | 登录，返回 JWT 与用户信息 |
| 认证 | `GET /api/auth/info` · `PUT /api/auth/password` · `PUT /api/auth/profile` | 当前用户 / 改密 / 改资料 |
| 公共 | `GET /api/common/{colleges,majors,classes,courses,semesters,current-semester,teachers}` | 下拉基础数据 |
| 管理员 | `GET/POST/PUT/DELETE /api/admin/students`、`/teachers`、`/colleges`、`/majors`、`/classes`、`/courses`、`/semesters`、`/teaching-classes` | 基础数据 CRUD |
| 管理员 | `PUT /api/admin/users/{userId}/reset-password` · `PUT /api/admin/semesters/{id}/current` | 重置密码 / 设当前学期 |
| 管理员 | `GET /api/admin/scores` · `POST /api/admin/scores/audit` · `GET /api/admin/scores/export` | 成绩查询 / 审核 / 导出 |
| 管理员 | `GET /api/admin/dashboard` · `GET /api/admin/stats/{college,distribution,trend,top-courses}` | 看板与统计 |
| 教师 | `GET /api/teacher/dashboard` · `GET /api/teacher/classes` · `GET /api/teacher/classes/{id}/roster` | 工作台 / 教学班 / 名单 |
| 教师 | `PUT /api/teacher/scores/save` · `POST /api/teacher/scores/{id}/submit` · `GET /api/teacher/classes/{id}/{analysis,export}` | 保存草稿 / 提交审核 / 分析 / 导出 |
| 学生 | `GET /api/student/dashboard` · `GET /api/student/available-courses` · `POST /api/student/enrollments` · `DELETE /api/student/enrollments/{id}` | 工作台 / 可选课程 / 选课 / 退课 |
| 学生 | `GET /api/student/{courses,scores,transcript}` · `GET /api/student/transcript/export` | 课表 / 成绩 / 成绩单 / 导出 |

统一响应格式：`{ "code": 200, "msg": "success", "data": ... }`；分页数据：`{ "total": n, "list": [...] }`。

## 十、运行截图

截图位于 `docs/screenshots/`，包括：登录页、管理员数据看板、学生/教师/院系/课程/学期/教学班管理、成绩审核、统计分析、教师我的教学班与成绩录入、学生选课中心/课表/成绩查询/成绩单等。

## 十一、版本与作者

- 版本：v1.0.0（2026-12-21）
- 课程：江西理工大学 工业软件学院《Java Web 应用》课程设计（2026-2027 学年第一学期）