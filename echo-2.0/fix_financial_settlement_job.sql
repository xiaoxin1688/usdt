-- 已部署数据库：调整理财任务为每小时检查一次。重启调度服务以加载新表达式。
UPDATE `sys_job`
SET `cron_expression` = '0 0 * * * ?'
WHERE `job_id` = 103 AND `invoke_target` = 'mineFinancialTask.mineFinancialTask';
