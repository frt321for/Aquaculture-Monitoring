# 基础设施镜像标签冻结

以下标签已于 `2026-03-29` 通过 Docker Hub 标签接口核验可用：

| 服务 | 镜像 | 标签 | 说明 |
| --- | --- | --- | --- |
| MySQL | `mysql` | `8.4.8` | MySQL 8 LTS |
| Redis | `redis` | `7.4.8` | Redis 7 稳定线 |
| EMQX | `emqx/emqx` | `5.10.3` | EMQX 5 稳定线 |
| TDengine | `tdengine/tsdb` | `3.3.8.8` | TDengine 3 官方新镜像名 |
| MinIO | `minio/minio` | `RELEASE.2025-09-07T16-13-09Z` | 对象存储 |
| Prometheus | `prom/prometheus` | `v3.10.0` | 指标采集 |
| Grafana | `grafana/grafana` | `11.6.14` | 可视化面板 |
| Loki | `grafana/loki` | `3.6.8` | 日志聚合 |
| Promtail | `grafana/promtail` | `3.6.8` | 日志采集 |

> 约束：所有端口只允许绑定 `127.0.0.1`，禁止暴露到公网 IP。
