# 智慧水产养殖监控与联动平台

本仓库用于落地“智慧水产养殖监控与联动平台”完整工程，覆盖基础设施、后端、管理后台、实时大屏、设备模拟器五部分。

## 项目结构

- `infra/`：远程服务器基础设施编排、环境变量模板、运维脚本
- `backend/`：Spring Boot 3 + Maven 模块化单体后端
- `admin-web/`：Vue 3 + Element Plus 管理后台
- `screen-web/`：Vue 3 + ECharts 实时大屏
- `simulator/`：Java 17 设备模拟器
- `contracts/`：API、MQTT Topic、错误码、字典等契约
- `docs/`：阶段计划、架构说明、联调说明
- `Design Reference/`：前端设计参考输入源
- `scripts/`：本机启动、隧道、初始化与验证脚本

## 当前实现

### 管理后台

- 登录页、总览页、区域管理、养殖池管理、设备管理、设备详情
- 实时数据、手动控制、规则管理、告警中心、控制日志
- 审计日志、用户管理、角色权限、系统配置

### 实时大屏

- 指标卡片、指标曲线、告警滚动、区域池塘拓扑、最近控制

### 本轮前端修复重点

- 修复大屏与后台多处中文乱码、脏数据标题与占位文案
- 移除后台顶部冗余总头部，避免重复标题与布局挤压
- 收紧左侧导航宽度，并支持折叠/展开
- 修复规则管理、告警中心、设备管理的表格列挤压与操作列可见性问题
- 将 Element Plus 分页、空态等内置文案切换为中文
- 恢复设备详情页真实接口展示，不再只是占位块

## 本地开发

### 环境要求

- Node.js 18+
- pnpm 9+
- JDK 17+
- Maven 3.9+

### 前端启动

在仓库根目录执行：

```bash
pnpm dev:admin
pnpm dev:screen
```

默认端口：

- 管理后台：`http://127.0.0.1:15173`
- 实时大屏：`http://127.0.0.1:15174`

### 前端构建

```bash
pnpm build:admin
pnpm build:screen
```

### 后端启动

后端默认本地端口：`18080`

前端通过 Vite Proxy 将 `/api` 转发到：

- `http://127.0.0.1:18080`

## 设计与约束

- `Design Reference/` 是前端实现的强制输入源
- 管理后台和实时大屏共享统一的深色科技风设计语言
- 服务器仅承载基础设施容器；前后端与模拟器在本机运行
- SSH 隧道访问远程 MySQL、Redis、EMQX、TDengine、MinIO、Prometheus、Grafana、Loki

## 文档索引

- `docs/project-roadmap.md`
- `docs/phase-0-foundation.md`
- `docs/ui-implementation-baseline.md`

## 说明

- `AGENTS.md` 仅作为本地协作规范，不纳入版本控制
- `test-results/`、`.tmp/` 等本地验证产物已加入忽略规则
