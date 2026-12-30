# 项目 AI 开发约定

## 项目边界

- `echo-2.0/`：Java 8、Spring Boot 2.5、若依多模块服务；`ruoyi-admin` 是管理 API，`ruoyi-api` 是用户侧 API，`ruoyi-system` 承载业务服务与 MyBatis Mapper，`ruoyi-quartz` 承载定时任务。
- `vue_admin/`：Vue 2、Vue CLI、Element UI 管理端；`vue_h5/`：Vue 3、Vite、Vant 用户端。两端依赖和构建命令不可混用。
- `echo-2.0/echo2.sql` 是建库快照，另有独立 SQL 变更脚本；数据库为 MySQL，服务还依赖 Redis、Quartz。详细入口见 [.agents/docs/project-map.md](.agents/docs/project-map.md)。

## 通用工作规则

1. 开始前检查 `git status --short`，确认任务范围和现有改动；只修改任务相关文件，不覆盖其他人的未提交工作。先追踪调用链和数据流，再动跨模块接口。
2. 保持现有模块边界与局部代码风格。涉及金额、余额、订单、结算、提现、充值、登录、权限或外部回调时，明确精度、事务、幂等、鉴权和异常路径。
3. 不在输出、日志、提交内容或新文档中复制真实口令、令牌、连接串和客户数据。配置与部署资料可能包含敏感值；只记录配置项名称和获取方式。发现泄露风险时说明位置与处置建议，不自行传播值。
4. 按改动范围做可行的最小验证，区分实际执行、静态检查和未执行项；现有仓库缺少统一自动化测试，不把构建成功当作业务正确性的证明。
5. 生产环境操作、真实数据库执行、远端部署和外部通知须有明确目标与授权。任务已明确授权时按范围执行；否则先完成可审阅的方案、脚本和验证再请求确认。
6. 交付说明包含变更范围、验证结果、遗留风险；未经要求不提交 Git。

## Skill 调用规则

按任务意图加载对应 `.agents/skills/<名称>/SKILL.md`；一个任务可组合多个 Skill，只读取当前步骤需要的资料。普通小改动无需为凑流程加载所有 Skill。

| 任务类型 | Skill |
| --- | --- |
| 接手陌生模块、梳理依赖或定位问题 | `project-analysis` |
| 跨模块需求、复杂改造、需要分阶段交付 | `implementation-plan` |
| 表结构、数据修复、索引或 SQL 变更 | `database-migration` |
| 请求审查代码、补丁或 PR | `code-review` |
| 请求安全审计，或涉及鉴权、资金、上传、密钥、回调等高风险路径 | `security-review` |
| `vue_admin` 或 `vue_h5` 页面、状态、接口调用 | `frontend-development` |
| Java API、服务、Mapper、任务或 WebSocket | `backend-development` |
| 给出 Figma 链接、文件或设计稿并要求落地 | `figma-implementation`，并配合前端 Skill |
| 要求浏览器端到端验证或自动化回归 | `playwright-validation` |
| 构建发布、环境配置或部署排障 | `deployment` |

专项步骤与验收标准以各 Skill 为准；项目事实以当前代码和配置为准，文档过时时先核实再更新。
