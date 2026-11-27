# IDCInfoPush · IDC 机房信息管理平台

IDCInfoPush 用于集中维护数据中心（IDC）的机房资料。使用者可以批量导入机房信息，按关键词检索记录和附件，也可以订阅关注的机房，在通知中心查看更新。

## 本地启动

安装 Docker 和 Docker Compose，从仓库根目录进入部署目录，为这次运行创建一份配置。

```sh
cd docker
cp .env.example .env.local
```

在 `.env.local` 中填写本机使用的 MySQL、Redis、MinIO 凭据和 JWT 签名密钥。需要邮件通知时，再填写 `MAIL_` 开头的配置项。在同一目录启动服务。

```sh
docker compose --env-file .env.local up -d --build
docker compose --env-file .env.local ps
```

容器启动后，在浏览器打开管理界面 [http://localhost](http://localhost)。前端使用宿主机的 80 端口，API 网关使用 9000 端口。首次启动时，MySQL 会在空数据卷中执行 `sql/init.sql`。

## 代码入口

| 目录 | 职责 |
| --- | --- |
| `idc-admin-ui/` | Vue 3 管理界面，包含机房列表、详情、搜索和通知中心 |
| `idc-admin/` | 机房与附件管理、Excel 导入导出、订阅和通知 |
| `idc-agent/` | 解析检索条件、执行检索并记录任务状态 |
| `idc-gateway/` | 将前端 API 请求路由到后端服务 |
| `idc-system/`、`idc-common/` | 用户、角色和权限管理，以及后端公共组件 |
| `docker/`、`sql/` | Compose 配置、镜像构建文件和数据库初始化脚本 |

后端使用 Java 17 和 Maven 构建。分模块运行、环境配置和日志排查见[部署指南](./部署指南.md)。
