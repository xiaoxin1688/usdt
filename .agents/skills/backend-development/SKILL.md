---
name: backend-development
description: 开发若依 Java API、业务服务、Mapper、定时任务与 WebSocket；用于后端功能和故障修复。
---

# 后端开发

**触发**：改动 `echo-2.0/` 中 Java 逻辑、接口、SQL 映射、调度或实时数据。

**流程**：
1. 定位管理端 `ruoyi-admin` 或用户端 `ruoyi-api` 的 Controller，追踪 `ruoyi-system` 的 service、domain、Mapper/XML；定时和推送路径另查 `ruoyi-quartz`、`socket`。
2. 保持接口与两端 `src/api/` 契约一致。资金和订单操作核对事务、精度、并发、幂等及失败补偿；权限依据实际入口验证，不凭同名 Controller 推断一致。
3. 修改数据库结构时调用 `database-migration`；按目标模块运行 Maven 编译/测试命令，必要时增加有业务意义的验证。

**验收**：受影响调用链闭合，Mapper/字段与 API 一致；构建或测试结果和未覆盖的业务场景已说明。
