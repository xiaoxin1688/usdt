-- Run once on an existing database before deploying the updated Java services.
ALTER TABLE t_app_user
    ADD COLUMN purchase_disabled TINYINT NOT NULL DEFAULT 0 COMMENT '0 allowed, 1 purchase disabled';

-- AUTO_INCREMENT never moves below the current maximum user_id.
ALTER TABLE t_app_user AUTO_INCREMENT = 810000;
