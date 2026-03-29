# scripts

本目录用于存放本机执行脚本，包括：

- SSH 隧道打开脚本
- 本机服务启动脚本
- 初始化数据脚本
- 联调验证脚本
- 导出验证脚本

## 本地开发进程统一管理

使用 `scripts/dev-manager.ps1` 统一管理 `backend / admin-web / screen-web / simulator`，避免散落多个黑窗口：

- `powershell -ExecutionPolicy Bypass -File scripts/dev-manager.ps1 start all`
- `powershell -ExecutionPolicy Bypass -File scripts/dev-manager.ps1 stop all`
- `powershell -ExecutionPolicy Bypass -File scripts/dev-manager.ps1 restart backend`
- `powershell -ExecutionPolicy Bypass -File scripts/dev-manager.ps1 status all`

日志和 pid 文件会写入 `scripts/.runtime/`，已加入忽略规则。
