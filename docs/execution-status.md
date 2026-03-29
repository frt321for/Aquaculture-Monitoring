# 执行状态

## 阶段进度

| 阶段 | 名称 | 状态 | 说明 |
| --- | --- | --- | --- |
| 0 | 范围冻结与统一规则 | 已完成 | 版本化规则文档、UI 基线和工程骨架已落地 |
| 1 | 基础设施与 SSH 隧道 | 已完成 | 远端容器、SSH 隧道与 Web UI 已验收 |
| 2 | 契约与数据模型冻结 | 进行中 | 已完成区域、池塘、设备、认证、运行时、规则首批表结构 |
| 3 | 后端核心实现 | 进行中 | 已完成远端基础设施接入、Flyway、MyBatis-Plus、JWT 双令牌、MQTT 接入、运行时、控制、规则、审计、系统管理接口 |
| 4 | 管理后台实现 | 进行中 | 已完成登录、总览、区域、池塘、设备、设备详情、实时数据、手动控制、控制日志、告警中心、规则管理、用户、角色、审计、系统配置真实接口联调，并补齐规则创建/编辑/启停 |
| 5 | 实时大屏实现 | 进行中 | 已完成后端真实大屏接口接入、浏览器联调与命令回执展示 |
| 6 | 设备模拟器实现 | 进行中 | 已完成 MQTT 上报、心跳、命令回执闭环验证 |
| 7 | 联调、观测与回归 | 未开始 | 待前置阶段完成 |

## 当前 TODO

- [x] 初始化 Git 仓库。
- [x] 写入 `.gitignore`，排除 `AGENTS.md`。
- [x] 创建标准目录结构。
- [x] 提炼 `Design Reference/` 统一 UI 实施基线。
- [x] 写入阶段 0 版本化规则文档。
- [x] 初始化后端、前端、大屏、模拟器骨架。
- [x] 完成阶段 1 基础设施编排。
- [x] 核验基础设施镜像标签并编写 Compose 模板。
- [x] 完成 SSH 隧道本机可达性验证。
- [x] 完成 Grafana / EMQX / MinIO 浏览器验收。
- [x] 完成后端对远端 MySQL / Redis 联调。
- [x] 完成 `md_area`、`md_pond`、`md_device` 首批迁移。
- [x] 完成 `sys_user`、`sys_role`、`sys_user_role` 首批迁移。
- [x] 完成 `rt_telemetry_snapshot`、`rt_telemetry_record`、`rt_command_log` 首批迁移。
- [x] 完成 `rule_threshold` 首批迁移。
- [x] 完成 `/api/areas`、`/api/ponds`、`/api/devices` 首批接口。
- [x] 完成 `/api/overview/summary` 与 `/api/devices/{id}` 首批接口。
- [x] 完成 `/api/auth/login` 与 `/api/auth/refresh` 首批接口。
- [x] 完成 `/api/screen/dashboard` 大屏真实接口。
- [x] 完成 backend 对 MQTT 遥测 / 心跳 / 命令回执的接入。
- [x] 完成 `/api/control/commands` 与 `/api/control/logs` 首批接口。
- [x] 完成 `/api/telemetry/records`、`/api/alerts/active`、`/api/rules/thresholds` 首批接口。
- [x] 完成 `/api/system/manage/users`、`/api/system/manage/roles`、`/api/system/manage/audit-logs`、`/api/system/manage/configs` 与 `/api/devices/{id}/telemetry-trend` 接口。
- [x] 完成后台登录 / 总览 / 区域 / 养殖池 / 设备 / 设备详情 / 手动控制 / 控制日志浏览器联调。
- [x] 完成模拟器对 EMQX 的 MQTT 上报、心跳、命令回执闭环验证。
- [x] 完成大屏真实数据浏览器联调。
- [x] 完成后台实时数据 / 告警中心 / 规则管理浏览器联调。
- [x] 完成后台用户管理 / 角色权限 / 审计日志 / 系统配置 / 设备趋势浏览器联调。
- [x] 完成规则管理页的创建 / 编辑 / 启停联调，并修复设备详情按设备功能编码查询趋势。
- [ ] 继续细化数据库、OpenAPI、MQTT 契约并扩展业务实现。
