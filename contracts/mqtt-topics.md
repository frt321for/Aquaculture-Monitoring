# MQTT Topic 契约（草案）

## 目标

定义模拟器、EMQX 与后端之间的基础消息主题，覆盖上线、心跳、遥测、命令与回执闭环。

## 主题命名规则

- 前缀统一：`aquaculture`
- 层级统一：`aquaculture/devices/{deviceKey}/{messageType}`
- `deviceKey` 统一使用小写短横线，例如 `pond-01-do-01`

## 核心主题

| 方向 | Topic | 说明 |
| --- | --- | --- |
| 设备上行 | `aquaculture/devices/{deviceKey}/online` | 设备上线事件 |
| 设备上行 | `aquaculture/devices/{deviceKey}/heartbeat` | 周期心跳 |
| 设备上行 | `aquaculture/devices/{deviceKey}/telemetry` | 传感器遥测 |
| 平台下行 | `aquaculture/devices/{deviceKey}/commands/{commandId}` | 平台下发控制命令 |
| 设备上行 | `aquaculture/devices/{deviceKey}/acks/{commandId}` | 命令执行回执 |

## 公共字段

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `messageId` | string | 全局消息 ID |
| `deviceKey` | string | 设备唯一键 |
| `deviceType` | string | `sensor` / `actuator` |
| `areaKey` | string | 所属区域键 |
| `pondKey` | string | 所属池塘键 |
| `sentAt` | string | ISO 8601 时间 |
| `traceId` | string | 链路追踪 ID |

## 遥测消息体

```json
{
  "messageId": "msg-tele-001",
  "deviceKey": "pond-01-do-01",
  "deviceType": "sensor",
  "metricType": "dissolvedOxygen",
  "value": 6.8,
  "unit": "mg/L",
  "quality": "GOOD",
  "sentAt": "2026-03-29T10:00:00+08:00",
  "traceId": "trace-001"
}
```

## 命令消息体

```json
{
  "messageId": "msg-cmd-001",
  "commandId": "cmd-001",
  "deviceKey": "pond-01-aerator-01",
  "action": "START",
  "parameters": {
    "durationSeconds": 300
  },
  "issuedAt": "2026-03-29T10:00:00+08:00",
  "operator": "admin"
}
```

## 回执消息体

```json
{
  "messageId": "msg-ack-001",
  "commandId": "cmd-001",
  "deviceKey": "pond-01-aerator-01",
  "success": true,
  "resultCode": "CTRL-0000",
  "resultMessage": "ok",
  "executedAt": "2026-03-29T10:00:03+08:00"
}
```

## 异常注入要求

- 模拟器必须支持：断线、延迟、重复消息、非法值、突刺值、离线恢复、命令执行失败。
- 发生异常时，回执和日志必须保留 `errorCode`、`errorMessage`、`traceId`。

