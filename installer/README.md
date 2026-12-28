# ZaneBI 离线安装包工程

本工程提供 ZaneBI 的离线安装脚本与容器编排模板，包含应用、MySQL、Apache Doris 与 Kettle 组件的部署配置。

## 目录说明

- `dataease/`：安装脚本、服务控制脚本与 docker-compose 模板
- `dataease/install.sh`：安装入口

脚本沿用原 DataEase 安装包的目录结构与参数命名，升级已有环境时请先核对 `install.conf` 中的路径与端口配置。
