# SSoj · 蚀山在线判题系统

SSoj 面向算法练习与程序设计竞赛。用户可以用 C、C++ 或 Java 提交解答，查看编译错误、逐用例耗时和评测结果。竞赛组织者可以编排赛题，通过实时榜单查看通过题数与罚时。前后端和判题流程均由作者独立开发。

**技术栈**　Java 21 · Spring Boot · MyBatis-Plus · MySQL 8 · Vue 3 · Element Plus

![题库支持按题号或标题搜索，并按难度、做题状态筛选](docs/screenshots/题库列表.png)

## 一份提交如何得到结果

| 阶段 | 设计与取舍 |
| --- | --- |
| 入队 | 接口先保存提交，固定线程池从有界队列消费任务。队列饱和时给出明确反馈，服务重启后扫描待评测和评测中的记录并重新调度。[判题调度](src/main/java/com/ss/ssoj/service/impl/JudgeServiceImpl.java) · [启动恢复](src/main/java/com/ss/ssoj/runner/JudgeBootstrap.java) |
| 编译与运行 | 每份提交使用独立工作目录。编译通过后按顺序运行启用的用例，区分编译失败、超时、运行错误和答案错误，遇到首个失败用例即返回。 |
| 输出比对 | 忽略行末空白及文末换行，保留行内空格和中间空行。五项单元测试覆盖一致、不一致、空输出等边界。[比对代码](src/main/java/com/ss/ssoj/common/JudgeOutputComparator.java) · [测试用例](src/test/java/com/ss/ssoj/common/JudgeOutputComparatorTest.java) |
| 结果与排名 | 前端按提交编号轮询状态。竞赛榜单只采纳比赛时间窗内的提交，根据通过题数与罚时排名。[前端接口](web/src/api/index.js) · [竞赛服务](src/main/java/com/ss/ssoj/service/impl/ContestServiceImpl.java) |

| 逐用例评测结果 | 竞赛榜单 |
| --- | --- |
| ![题目详情与判题结果](docs/screenshots/题目详情与判题结果.png) | ![竞赛榜单](docs/screenshots/竞赛榜单.png) |

## 本地运行

需要 JDK 21、MySQL 8、Node.js 22.x（22.18.0 起）或 24.12.0 及以上。C 和 C++ 评测需要 gcc、g++；Java 评测需要 javac 和 java。仓库附 Maven Wrapper。

1. **初始化数据。** 在 `sql/` 目录打开终端，运行 `mysql --default-character-set=utf8mb4 -u root -p`，在 MySQL 客户端依次执行下面三行。请使用独立的本地实例，后两个脚本会替换同名库中的相关数据。

   ```sql
   SOURCE 01_schema.sql
   SOURCE 02_init_data.sql
   SOURCE 03_problem_data.sql
   ```

2. **配置后端。** 将环境变量 `SSOJ_DB_PASSWORD` 设为本机 MySQL 密码。默认连接本机 `ssoj` 库，用户名为 `root`；可用 `SPRING_DATASOURCE_URL` 和 `SPRING_DATASOURCE_USERNAME` 覆盖。在配置文件的 `judge.languages.*.bin-dir` 中填写本机编译器的目录。需要在重启后保留登录状态时，将 `SSOJ_JWT_SECRET` 设为独立生成、至少 32 字节的随机密钥；留空会在每次启动时生成临时密钥。[应用配置](src/main/resources/application.properties) · [工具链配置](docs/判题环境配置.md)

3. **启动后端。** 在仓库根目录执行 `.\mvnw.cmd spring-boot:run`（Windows PowerShell）或 `sh mvnw spring-boot:run`（macOS / Linux）。默认监听 8080 端口。

4. **启动前端。** 在另一终端进入 `web/`，运行 `npm ci` 和 `npm run dev`。打开本地题库，开发服务器会把 `/api` 请求转发到后端。[打开本地题库](http://localhost:5173) · [前端工程](web/README.md)

## 体验与验证

- **题库与竞赛。** 示例数据含 11 道题、124 个测试点及一场带历史提交记录的竞赛。打开已结束的竞赛即可查看各题通过情况。此处数字为仓库内的示例数据规模。[数据脚本](sql/03_problem_data.sql)
- **账号与后台。** 本地管理员账号为 `ztw666`，参赛账号见初始化脚本，示例初始密码为 `123456`。管理员可维护题目、用例、赛程、用户和公告。[初始化脚本](sql/02_init_data.sql) · [管理页面](docs/screenshots/管理首页.png)
- **测试与构建。** 有本地测试数据库时，在根目录执行 `.\mvnw.cmd test` 检查应用启动及单元测试。在 `web/` 执行 `npm run build` 生成生产静态资源。

## 运行范围

账号密码使用 PBKDF2-HMAC-SHA256，每条记录使用独立随机盐并迭代 600,000 次。升级时先停止旧服务，再用新版本连接原数据库。已有账号会在首次成功登录、改密或重置时迁移，无需重新导入示例数据。[密码编码与校验](src/main/java/com/ss/ssoj/auth/PasswordHash.java) · [格式兼容测试](src/test/java/com/ss/ssoj/auth/PasswordHashTest.java)

判题器直接调用宿主机编译器，对运行时间和输出量设有上限，尚未隔离文件系统、网络或进程内存。请在受控环境运行可信提交。当前按文本比对输出，需要数值容差或特殊判题器的题目须另外实现。
