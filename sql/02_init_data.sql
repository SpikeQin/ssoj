/*
 * ============================================================================
 * 蚀山在线判题系统 —— 初始化数据脚本
 *
 * 说明：
 *   1. 脚本可重复执行：会先清空账号与提交记录，再写入项目组成员账号。
 *   2. 项目组成员全部为学生账号，用户名为学号，初始密码见项目运行说明。
 *   3. 管理员账号为 ztw666，可以进入管理后台维护题目、竞赛与公告。
 *   4. 题目与测试数据由 03_problem_data.sql 写入。
 * ============================================================================
 */

USE `ssoj`;

/* ---------------------------------------------------------------------------
 * 1. 清空原有账号与提交记录
 * ------------------------------------------------------------------------ */
DELETE FROM `submission`;
DELETE FROM `sys_user`;
ALTER TABLE `sys_user` AUTO_INCREMENT = 1;

/* ---------------------------------------------------------------------------
 * 2. 账号：管理员 ztw666 + 项目组成员（学生）
 *    每个演示账号使用独立的随机盐生成 PBKDF2-SHA256 哈希
 * ------------------------------------------------------------------------ */
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `email`, `role`, `status`)
VALUES ('ztw666', '$ssoj$pbkdf2-sha256$v1$600000$XYs6Og8PTnedrqzx27YDWg$5QzOrRH7jhCEkfDp5Sf021i3RSitpHpQiyWQDWS6pjI', 'ZTW', 'ztw666@ssoj.local', 1, 1),
       ('202412211220', '$ssoj$pbkdf2-sha256$v1$600000$SyJRzjX12VEYuTxscS0HMw$trSYu3XFSmbMcyZmFRTQAuvjE97m59xt1Htg7co5Z7I', '秦子明', '202412211220@ssoj.local', 0, 1),
       ('202412211223', '$ssoj$pbkdf2-sha256$v1$600000$n2BQqIEQDYjY/D70B/xEVQ$UHFoJMpHjhd2b6qe/xhSc/2NPeUhxBhiHENlrjaQFlQ', '杜嘉涛', '202412211223@ssoj.local', 0, 1),
       ('202412211219', '$ssoj$pbkdf2-sha256$v1$600000$zWoqzyzb58WY2tPpKlBOQg$7b/6RhhnBa6fy1mfASV0qVVJLl6+OVsbuZbsm3Vb4Jw', '赵天源', '202412211219@ssoj.local', 0, 1),
       ('202412211222', '$ssoj$pbkdf2-sha256$v1$600000$0EfcG9s7kI74tJvwlOprxQ$r4k4hca+EeA1mz94kU5B4wS4etTpjtHpBXTC6ujlF+Y', '黄嘉坤', '202412211222@ssoj.local', 0, 1),
       ('202412211221', '$ssoj$pbkdf2-sha256$v1$600000$josWAcfAjnwUIW6sqirfXA$HvuvTPSj5D8nieNrZYC2RTcX6OWCQzL/D9KlS8exemg', '赵育浩', '202412211221@ssoj.local', 0, 1),
       ('202412211225', '$ssoj$pbkdf2-sha256$v1$600000$KBnea424EPVFj0YkEHgL0Q$ROVdY9GxvTntNqSuzCqztihMDdtzRszBuLAa+7OTY8U', '杨卓旭', '202412211225@ssoj.local', 0, 1),
       ('202412211250', '$ssoj$pbkdf2-sha256$v1$600000$SdPpts+gEqeadIIzkLNQ9w$FPT6VKAMp0gbpnJJPGielnqVNb3GWMqCuh/n40TAy9c', '神', '202412211250@ssoj.local', 0, 1);

/* ---------------------------------------------------------------------------
 * 3. 系统配置
 * ------------------------------------------------------------------------ */
INSERT IGNORE INTO `sys_config` (`config_key`, `config_value`, `remark`)
VALUES ('register_enabled', '1', '是否开放注册：0-关闭，1-开放'),
       ('code_length_limit_kb', '32', '单次提交的代码长度上限，单位 KB'),
       ('submit_interval_seconds', '10', '同一用户对同一题目的提交间隔，单位秒');

/* ---------------------------------------------------------------------------
 * 4. 初始公告
 * ------------------------------------------------------------------------ */
DELETE FROM `announcement`;
INSERT INTO `announcement` (`id`, `title`, `content`, `create_by`)
VALUES (1, '欢迎使用蚀山在线判题系统',
        '本系统支持算法练习与程序设计竞赛的在线评测。\n\n使用步骤：在题库中选择题目，进入题目详情后编写代码并提交，稍候即可在提交记录中查看判题结果。\n\n学生账号为本人学号，请在首次登录后修改初始密码。',
        (SELECT `id` FROM `sys_user` WHERE `username` = 'ztw666'));
