CREATE TABLE IF NOT EXISTS sys_role (
    id   BIGINT      NOT NULL AUTO_INCREMENT,
    code VARCHAR(30) NOT NULL COMMENT 'USER / ADMIN',
    name VARCHAR(50) NOT NULL COMMENT '角色名称',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_role_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE IF NOT EXISTS sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

INSERT IGNORE INTO sys_role (code, name) VALUES ('USER', '普通用户'), ('ADMIN', '管理员');

-- 给已存在的 test01 管理员角色（方便测管理员接口）
INSERT IGNORE INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r
WHERE u.username = 'test01' AND r.code = 'ADMIN';
