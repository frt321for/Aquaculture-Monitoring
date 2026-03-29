# 阶段 0：范围冻结与统一规则

## 0.1 项目目标冻结

- 项目名称固定为“智慧水产养殖监控与联动平台”。
- 交付范围固定为：基础设施、后端、管理后台、实时大屏、设备模拟器。
- 业务主线固定为：区域 → 养殖池 → 设备 → 遥测 → 规则 → 告警 → 控制 → 回执 → 审计。
- 非目标固定为：移动端、视频流、真实硬件接入、多租户、AI 预测。

## 0.2 非目标清单冻结

- 不拆微服务，维持模块化单体。
- 不使用本机 Docker Desktop 运行业务基础设施。
- 不开放服务器公网基础设施端口。
- 不允许前端直接写死真实服务地址。
- 不允许先做“简版再增强”的 MVP 方案。

## 0.3 端口与隧道冻结

### 本机应用端口

| 模块 | 端口 |
| --- | --- |
| backend | 18080 |
| admin-web | 15173 |
| screen-web | 15174 |

### SSH 转发端口

| 服务 | 本地端口 | 远端地址 |
| --- | --- | --- |
| MySQL | 13306 | `127.0.0.1:3306` |
| Redis | 16380 | `127.0.0.1:6379` |
| EMQX MQTT | 1884 | `127.0.0.1:1883` |
| EMQX Dashboard | 18084 | `127.0.0.1:18083` |
| TDengine | 6031 | `127.0.0.1:6030` |
| MinIO API | 9001 | `127.0.0.1:9000` |
| MinIO Console | 9002 | `127.0.0.1:9001` |
| Prometheus | 9091 | `127.0.0.1:9090` |
| Grafana | 3001 | `127.0.0.1:3000` |
| Loki | 3101 | `127.0.0.1:3100` |

## 0.4 目录结构冻结

| 目录 | 用途 |
| --- | --- |
| `infra/` | 远程基础设施编排、环境模板、监控与日志配置 |
| `backend/` | Spring Boot 模块化单体工程 |
| `admin-web/` | 管理后台前端工程 |
| `screen-web/` | 实时大屏前端工程 |
| `simulator/` | Java 设备模拟器 |
| `contracts/` | Topic、Schema、OpenAPI、错误码、字典 |
| `docs/` | 架构、说明、联调与阶段文档 |
| `Design Reference/` | 设计输入源 |
| `scripts/` | 本机启动、隧道、初始化、验证脚本 |

## 0.5 Design Reference 使用规则

### 强制输入

- 所有前端视觉实现都必须先阅读 `Design Reference/` 下全部 Markdown 文档。
- 允许多个参考风格共同影响最终方案，但必须先收敛为单一项目 UI 基线。
- 未完成 UI 基线前，只允许做路由、布局、信息架构与占位，不允许做最终视觉定稿。

### 使用流程

1. 读取全部参考文档，提炼颜色、字体、间距、卡片、表格、图表、动效共性。
2. 标记冲突项，明确哪些元素适合后台、哪些适合大屏。
3. 输出一份项目级 UI 实施基线，作为 `admin-web/` 与 `screen-web/` 的统一源。
4. 后续任何样式变更都先修改 UI 基线，再改页面代码。

### 当前结论

- `Design Reference/` 已存在并已纳入当前执行范围。
- UI 基线已沉淀到 `docs/ui-implementation-baseline.md`。

## 0.6 统一命名规范

### 目录与模块

- 目录使用 `kebab-case`。
- Java 包使用 `com.iot.aqua` 作为根包。
- 前端路由使用业务语义路径，如 `/areas`、`/ponds`、`/devices`。

### 后端命名

- Controller：`XxxController`
- Service：`XxxService`
- DTO：`XxxCreateCommand`、`XxxUpdateCommand`、`XxxQuery`
- VO：`XxxView`、`XxxDetailView`
- 实体：`XxxEntity`

### 前端命名

- 页面组件：`XxxPage.vue`
- 通用布局：`AdminLayout.vue`、`ScreenLayout.vue`
- 状态仓库：`useXxxStore`
- API 模块：`xxx.api.ts`

### 契约命名

- MQTT Topic 使用业务层级路径，不混用下划线与驼峰。
- 权限编码使用 `module:resource:action`。
- 错误码使用 `AA-BB-CCC` 结构，其中前缀代表模块。

## 0.7 统一验收口径

- 每项任务都必须可被“看结果的人”验证，不依赖作者口头说明。
- 后端任务至少提供日志、接口、数据库、缓存、对象存储或时序库中的一种可见证据。
- 前端任务至少提供页面、路由、交互、网络请求或截图中的一种可见证据。
- 基础设施任务必须同时提供“容器健康”和“本机可达”两类证据。
- 联调任务必须同时覆盖 happy path 与异常路径。

## 0.8 统一失败处理口径

- 发现阶段冲突时，先回改文档，再继续开发。
- 发现镜像标签不存在时，先核验并更换，再写入配置。
- 发现端口不可达时，先查 SSH 隧道和监听地址，再排查应用。
- 发现设计基线冲突时，先更新基线文档，再调整页面实现。
- 发现验证失败时，不允许静默跳过，必须记录失败原因、影响范围和下一步动作。

## 补充产物

- UI 基线：`docs/ui-implementation-baseline.md`
- MQTT 契约：`contracts/mqtt-topics.md`
- 错误码规范：`contracts/error-codes.md`
- API 约束：`contracts/api-conventions.md`
