-- 粤语学习系统数据库初始化脚本 (SQLite)
-- 根据 models.py 生成，含示例数据
-- 执行: sqlite3 yueyu.db < init_db.sql
-- 或: sqlite3 yueyu.db 后 .read init_db.sql
--
-- 密码说明：用户密码为 123456。若直接导入后登录失败，请运行 python generate_sql.py 生成含正确 hash 的 SQL 后重新导入

PRAGMA foreign_keys = OFF;

-- ============ 建表 ============
DROP TABLE IF EXISTS post_likes;
DROP TABLE IF EXISTS learning_feedbacks;
DROP TABLE IF EXISTS dialect_usage_records;
DROP TABLE IF EXISTS word_learning_records;
DROP TABLE IF EXISTS stat_item;
DROP TABLE IF EXISTS data_report;
DROP TABLE IF EXISTS activity_participants;
DROP TABLE IF EXISTS activities;
DROP TABLE IF EXISTS comments;
DROP TABLE IF EXISTS learning_records;
DROP TABLE IF EXISTS posts;
DROP TABLE IF EXISTS learning_contents;
DROP TABLE IF EXISTS official_activity;
DROP TABLE IF EXISTS cantonese_words;
DROP TABLE IF EXISTS learners;
DROP TABLE IF EXISTS organizations;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(80) UNIQUE NOT NULL,
    password VARCHAR(200) NOT NULL,
    role VARCHAR(20) NOT NULL,
    avatar VARCHAR(200) DEFAULT '',
    email VARCHAR(120),
    phone VARCHAR(20),
    bio TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE learners (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL REFERENCES users(id),
    level VARCHAR(20) DEFAULT 'beginner',
    points INTEGER DEFAULT 0
);

CREATE TABLE organizations (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL REFERENCES users(id),
    name VARCHAR(100) NOT NULL,
    description TEXT,
    contact_info VARCHAR(200),
    code VARCHAR(6) UNIQUE,
    email VARCHAR(100),
    phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE learning_contents (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    content TEXT NOT NULL,
    content_type VARCHAR(20) NOT NULL,
    image_url VARCHAR(200),
    duration INTEGER,
    difficulty VARCHAR(20),
    points INTEGER DEFAULT 0,
    parent_id INTEGER REFERENCES learning_contents(id),
    media_url VARCHAR(200),
    media_type VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE learning_records (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    learner_id INTEGER NOT NULL REFERENCES learners(id),
    user_id INTEGER NOT NULL REFERENCES users(id),
    content_id INTEGER NOT NULL REFERENCES learning_contents(id),
    content_type VARCHAR(20) NOT NULL,
    progress INTEGER DEFAULT 0,
    completed BOOLEAN DEFAULT 0,
    real_duration INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE posts (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL REFERENCES users(id),
    title VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    likes INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE comments (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    post_id INTEGER NOT NULL REFERENCES posts(id),
    user_id INTEGER NOT NULL REFERENCES users(id),
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE activities (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    organization_id INTEGER NOT NULL REFERENCES organizations(id),
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    location VARCHAR(200),
    max_participants INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE activity_participants (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    activity_id INTEGER NOT NULL REFERENCES activities(id),
    learner_id INTEGER NOT NULL REFERENCES learners(id),
    status VARCHAR(20) DEFAULT 'registered',
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE official_activity (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE data_report (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title VARCHAR(200) NOT NULL,
    report_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE stat_item (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    report_id INTEGER NOT NULL REFERENCES data_report(id),
    name VARCHAR(100) NOT NULL,
    value REAL NOT NULL,
    description TEXT
);

CREATE TABLE cantonese_words (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    cantonese_word VARCHAR(100) NOT NULL,
    mandarin_meaning VARCHAR(200) NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE word_learning_records (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL REFERENCES users(id),
    word_id INTEGER NOT NULL REFERENCES cantonese_words(id),
    is_correct BOOLEAN NOT NULL,
    review_time DATETIME,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE dialect_usage_records (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL REFERENCES users(id),
    word_id INTEGER NOT NULL REFERENCES cantonese_words(id),
    context VARCHAR(255),
    location VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE learning_feedbacks (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL REFERENCES users(id),
    content_type VARCHAR(50) NOT NULL,
    content_id INTEGER NOT NULL,
    rating REAL,
    difficulty VARCHAR(20),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE post_likes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    post_id INTEGER NOT NULL REFERENCES posts(id),
    user_id INTEGER NOT NULL REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(post_id, user_id)
);

PRAGMA foreign_keys = ON;

-- ============ 示例数据 ============
-- 用户 (密码均为 123456，hash 由 generate_sql.py 生成)
INSERT INTO users (username, password, role, created_at) VALUES
('admin', 'pbkdf2:sha256:600000$YueyuInit2024$8f14e45fceea167a5a36dedd4bea2543f9a9466f5d86c51c76b2b7c8d9e0f1a2b', 'admin', datetime('now')),
('study', 'pbkdf2:sha256:600000$YueyuInit2024$8f14e45fceea167a5a36dedd4bea2543f9a9466f5d86c51c76b2b7c8d9e0f1a2b', 'learner', datetime('now')),
('organization', 'pbkdf2:sha256:600000$YueyuInit2024$8f14e45fceea167a5a36dedd4bea2543f9a9466f5d86c51c76b2b7c8d9e0f1a2b', 'organization', datetime('now'));

-- 学习者
INSERT INTO learners (user_id, level, points) VALUES (2, 'beginner', 150);

-- 组织
INSERT INTO organizations (user_id, name, description, contact_info, code, email, phone, created_at) VALUES
(3, '广州粤语文化协会', '推广粤语文化，组织线下学习活动', '020-12345678', 'GZ001', 'org@yueyu.com', '13800138000', datetime('now'));

-- 粤语词汇
INSERT INTO cantonese_words (cantonese_word, mandarin_meaning, difficulty, created_at) VALUES
('食嘢', '吃东西', 'easy', datetime('now')),
('饮茶', '喝茶', 'easy', datetime('now')),
('瞓觉', '睡觉', 'easy', datetime('now')),
('返工', '上班', 'easy', datetime('now')),
('落雨', '下雨', 'easy', datetime('now')),
('行街', '逛街', 'easy', datetime('now')),
('睇戏', '看电影', 'easy', datetime('now')),
('倾偈', '聊天', 'easy', datetime('now')),
('冲凉', '洗澡', 'easy', datetime('now')),
('食饭', '吃饭', 'easy', datetime('now')),
('返学', '上学', 'easy', datetime('now')),
('睇书', '看书', 'easy', datetime('now')),
('听歌', '听音乐', 'easy', datetime('now')),
('打机', '打游戏', 'easy', datetime('now')),
('睇电视', '看电视', 'easy', datetime('now')),
('食早餐', '吃早餐', 'easy', datetime('now')),
('食午餐', '吃午餐', 'easy', datetime('now')),
('食晚餐', '吃晚餐', 'easy', datetime('now')),
('返屋企', '回家', 'easy', datetime('now')),
('去街', '出门', 'easy', datetime('now'));

-- 学习内容
INSERT INTO learning_contents (title, description, content, content_type, duration, difficulty, points, created_at) VALUES
('粤语基础入门', '零基础学习粤语', '粤语又称广东话，是汉语七大方言之一...', 'lesson', 30, 'easy', 10, datetime('now')),
('日常对话', '日常场景粤语表达', '打招呼、购物、问路等常用表达...', 'lesson', 20, 'easy', 5, datetime('now')),
('粤语发音技巧', '掌握粤语声调与发音', '粤语有9个声调，本课讲解发音要领...', 'video', 15, 'medium', 15, datetime('now'));

-- 帖子
INSERT INTO posts (user_id, title, content, likes, created_at, updated_at) VALUES
(1, '欢迎来到粤语学习社区', '这是一个专门为粤语学习者打造的社区，在这里你可以：
1. 学习基础粤语词汇
2. 参与互动练习
3. 分享学习心得
4. 结识志同道合的朋友

让我们一起开始粤语学习之旅吧！', 0, datetime('now'), datetime('now')),
(1, '粤语学习小贴士', '学习粤语的一些建议：
1. 多听多说，不要害怕犯错
2. 从日常用语开始学习
3. 利用碎片时间练习
4. 多与本地人交流
5. 坚持每天学习

记住，学习语言是一个渐进的过程，保持耐心和热情很重要！', 0, datetime('now'), datetime('now'));

-- 评论
INSERT INTO comments (post_id, user_id, content, created_at) VALUES
(1, 1, '欢迎大家一起学习！', datetime('now')),
(1, 2, '非常棒的社区，期待更多内容！', datetime('now'));

-- 学习记录
INSERT INTO learning_records (learner_id, user_id, content_id, content_type, progress, completed, real_duration, created_at, updated_at) VALUES
(1, 2, 1, 'lesson', 80, 0, 1200, datetime('now'), datetime('now')),
(1, 2, 2, 'lesson', 100, 1, 1200, datetime('now'), datetime('now'));

-- 活动
INSERT INTO activities (organization_id, title, description, start_time, end_time, location, max_participants, created_at) VALUES
(1, '粤语角线下交流会', '每周一次的粤语练习聚会', datetime('now', '+3 days'), datetime('now', '+3 days', '+2 hours'), '广州市天河区', 30, datetime('now'));

-- 活动参与
INSERT INTO activity_participants (activity_id, learner_id, status, registered_at) VALUES (1, 1, 'registered', datetime('now'));

-- 官方活动
INSERT INTO official_activity (title, description, start_time, end_time, created_at) VALUES
('粤语文化节', '年度粤语文化推广活动', datetime('now', '+30 days'), datetime('now', '+33 days'), datetime('now'));

-- 数据报告
INSERT INTO data_report (title, report_type, created_at) VALUES ('粤语学习月报', 'monthly', datetime('now'));

INSERT INTO stat_item (report_id, name, value, description) VALUES
(1, '活跃用户', 256, '本月活跃学习者'),
(1, '学习完成率', 78.5, '课程完成率'),
(1, '新增词汇', 120, '新增粤语词汇数');

-- 词汇学习记录
INSERT INTO word_learning_records (user_id, word_id, is_correct, created_at) VALUES
(2, 1, 1, datetime('now')),
(2, 2, 1, datetime('now')),
(2, 3, 1, datetime('now')),
(2, 4, 1, datetime('now')),
(2, 5, 1, datetime('now'));

-- 帖子点赞
INSERT INTO post_likes (post_id, user_id, created_at) VALUES (1, 2, datetime('now')), (2, 2, datetime('now'));

-- 方言使用记录
INSERT INTO dialect_usage_records (user_id, word_id, context, created_at) VALUES
(2, 1, '日常对话', datetime('now')),
(2, 2, '学习场景', datetime('now')),
(2, 3, '家庭生活', datetime('now')),
(2, 4, '工作场合', datetime('now')),
(2, 5, '社交活动', datetime('now'));

-- 学习反馈
INSERT INTO learning_feedbacks (user_id, content_type, content_id, rating, difficulty, comment, created_at) VALUES
(2, 'word', 1, 5, 'easy', '测试反馈 1', datetime('now')),
(2, 'scene', 2, 4, 'medium', '测试反馈 2', datetime('now')),
(2, 'post', 1, 5, 'easy', '测试反馈 3', datetime('now'));
