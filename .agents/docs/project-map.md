# 项目地图

此文件记录导航事实；实现前仍以当前代码为准。更新模块、构建方式或测试设施时同步修订。

## 代码与业务

| 路径 | 作用 |
| --- | --- |
| `echo-2.0/ruoyi-admin` | 管理端启动模块及 `/bussiness`、`/system` 等管理 Controller |
| `echo-2.0/ruoyi-api` | 用户端启动模块及 `/api/app` 等 API Controller |
| `echo-2.0/ruoyi-system` | 业务 domain、service、mapper 和 XML SQL；含交易、钱包、用户、DeFi、理财、NFT、行情等 |
| `echo-2.0/ruoyi-framework`、`ruoyi-common` | 安全配置、基础设施、公共类型与工具 |
| `echo-2.0/ruoyi-quartz` | 订单、合约、理财等定时处理和调度 |
| `echo-2.0/ruoyi-generator` | 若依代码生成 |
| `vue_admin/src` | 管理页面在 `views/`，接口封装在 `api/`，另有 `router/`、`store/` |
| `vue_h5/src` | 用户页面在 `views/`，接口封装在 `api/`，另有 `router/`、`store/`、`plugin/i18n/`、WebSocket 插件 |

## 数据、接口、验证与交付

- MySQL 建库快照：`echo-2.0/echo2.sql`，含 `sys_*`、`t_*`、`qrtz_*` 等表；独立变更 SQL 位于 `echo-2.0/*.sql`。未发现 Flyway/Liquibase 迁移目录；新增变更需保留独立、可审阅脚本及执行说明。
- MyBatis 映射：`echo-2.0/ruoyi-system/src/main/resources/mapper/`。核对 Java Mapper、XML、domain、service、Controller 与两端 `src/api/` 的字段和路径。
- 服务配置：`ruoyi-admin`、`ruoyi-api` 各有 `application.yml` 和多个 profile 配置。配置可能含敏感信息，不复制具体值。Redis 和 Quartz 参与运行。
- 前端命令：`vue_admin` 使用 Yarn 1，`yarn lint`、`yarn build`；`vue_h5` 使用 Vite，`yarn build`，`lang` 会生成或改写语言文件，不作为普通检查命令。
- 后端命令：在 `echo-2.0` 执行 `mvn -pl ruoyi-admin,ruoyi-api -am test` 或按目标模块缩小范围。项目未发现 `src/test` 测试文件；`ruoyi-common` 有 JUnit 相关依赖，命令能验证编译但不能证明关键业务行为。
- 未发现 Playwright 配置、端到端测试、Figma 源文件或统一 CI。浏览器验证需先确认运行环境、账号和测试数据；设计实现需以用户给的稿件为准。
- 现有部署资料位于 `部署教程/`、`vue_admin/bin/build/deploy.js`、`vue_h5/bin/build/deploy.js`、服务 profile 和 Maven 设置；先审查目标和副作用，再执行远端操作。
- 现网单机 Ansible 更新流程位于 `devops/ansible/README.md`；代码更新时备份并替换现有 `/opt/prsapp` 产物，沿用 `prsapp-*` 服务。
- 现有规范主要是 `vue_admin/.eslintrc.js`、`.editorconfig` 和 package 脚本。不要把管理端 ESLint 规则直接套到 H5。
