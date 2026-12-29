# ZaneBI 离线安装包工程

本工程提供 ZaneBI 的离线安装脚本与容器编排模板，包含应用、MySQL、Apache Doris 与 Kettle 组件的部署配置。应用镜像统一使用 `zanebi:<tag>` 命名。

## 目录说明

- `dataease/`：安装脚本、服务控制脚本与 docker-compose 模板
- `dataease/install.sh`：安装入口
- `dataease/install.conf`：安装参数，其中 `DE_IMAGE_TAG` 需与离线包 `images/zanebi-<tag>.tar` 的镜像 tag 一致
- `dataease/dectl`：服务控制脚本（`status`、`start`、`stop`、`restart`、`reload`、`version`、`clear-images` 等）

## 部署要点

- 主 compose 模板使用 `zanebi:${DE_IMAGE_TAG}`，并包含 `restart: always`、`cpus: 3`、`mem_limit: 6144m`、`DORIS_HOME` 等参数；`depends_on: mysql` 只放在 `docker-compose-mysql.yml`，使用外部 MySQL（`DE_EXTERNAL_MYSQL=true`）时不加载该文件。
- MySQL 5.6 兼容：`templates/dataease.properties` 默认包含 `spring.datasource.hikari.connection-init-sql`（会话 `group_concat_max_len=1024000` 与 `sql_mode`），`install.conf` 的 `DE_MYSQL_PARAMS` 默认带 `connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true`。
- `dectl version` 读取 compose 中第一个 `image:` 并输出 tag（支持字面量 `zanebi:<tag>` 与 `zanebi:${DE_IMAGE_TAG}`）；`dectl upgrade` 为离线拒绝提示；`dectl clear-images` 不自动删除镜像，只打印当前镜像和人工清理提示，避免误删回滚镜像。
- 离线安装包需在 `images/` 下提供 `zanebi-<tag>.tar` 及其他组件镜像；镜像 tag 变更时同步更新 `install.conf` 的 `DE_IMAGE_TAG`。

## 安装与升级

- 全新安装：按环境修改 `install.conf`（安装目录、端口、外部 MySQL/Doris 等），确认 `DE_IMAGE_TAG` 与 `images/` 镜像一致后执行 `bash install.sh`。
- 安装器管理的标准环境升级：使用新版本离线包重新执行 `bash install.sh`。脚本会先把运行目录下的 `.env`、`docker-compose*.yml`、`dectl` 与 `conf/dataease.properties` 备份到 `<DE_BASE>/dataease/backup/upgrade-<timestamp>/`，从新包 `install.conf` 读取 `DE_IMAGE_TAG`，并保留已有的 redis 配置、`spring.datasource.hikari.connection-init-sql` 与数据库连接参数。
- 已手工调整过 compose、使用外部 MySQL 或由 systemd 管理启动的环境不要直接重跑 `install.sh`：脚本会重写运行目录的 compose、模板、`dataease.properties`、`dectl` 和 init.d/rc.local 启动项。此类环境升级请先 `docker load` 导入新镜像，备份后仅把 compose 的 `image:` 改为新的 `zanebi:<tag>`，再执行 `dectl reload`；回滚时恢复 compose 并用旧镜像重载。
