-- 食品溯源系统 初始化脚本（建表 + 索引 + 视图 + 基础与示例数据）

-- ===========================================
-- 0. 创建并切换数据库
-- ===========================================
CREATE DATABASE IF NOT EXISTS xuyuan CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE xuyuan;

-- ===========================================
-- 1. 基础表结构
-- ===========================================

-- 管理员表
CREATE TABLE IF NOT EXISTS admin (
    admin_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '管理员ID',
    admin_name VARCHAR(50) NOT NULL UNIQUE COMMENT '管理员用户名',
    admin_password VARCHAR(255) NOT NULL COMMENT '管理员密码',
    remarks TEXT COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- 省份表
CREATE TABLE IF NOT EXISTS province (
    prov_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '省份ID',
    prov_name VARCHAR(50) NOT NULL COMMENT '省份名称',
    remarks TEXT COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='省份表';

-- 城市表
CREATE TABLE IF NOT EXISTS city (
    city_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '城市ID',
    city_name VARCHAR(50) NOT NULL COMMENT '城市名称',
    prov_id INT NOT NULL COMMENT '省份ID',
    remarks TEXT COMMENT '备注'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='城市表';

-- 节点信息表（企业/节点）
CREATE TABLE IF NOT EXISTS node_info (
    node_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '节点ID',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '节点编码',
    password VARCHAR(255) NOT NULL COMMENT '节点密码',
    name VARCHAR(100) NOT NULL COMMENT '节点名称',
    type INT NOT NULL COMMENT '节点类型：0-管理员，1-农场，2-屠宰场，3-批发商，4-零售商',
    prov_id INT COMMENT '省份ID',
    city_id INT COMMENT '城市ID',
    address VARCHAR(255) COMMENT '地址',
    business_id VARCHAR(50) COMMENT '业务ID',
    ep_id VARCHAR(50) COMMENT '环保ID',
    aq_id VARCHAR(50) COMMENT '质检ID',
    cir_id VARCHAR(50) COMMENT '流通ID',
    oper_id VARCHAR(50) COMMENT '运营ID',
    corporation VARCHAR(100) COMMENT '企业名称',
    telephone VARCHAR(20) COMMENT '联系电话'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='节点信息表';

-- 农场批次表
CREATE TABLE IF NOT EXISTS farm_batch (
    fb_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '农场批次ID',
    batch_id VARCHAR(50) NOT NULL UNIQUE COMMENT '批次编号',
    farm_id INT NOT NULL COMMENT '农场ID（对应node_info.node_id）',
    type VARCHAR(50) NOT NULL COMMENT '产品类型',
    acq_id VARCHAR(50) COMMENT '收购ID',
    test_name VARCHAR(100) COMMENT '检测名称',
    batch_date DATE NOT NULL COMMENT '批次日期',
    state INT DEFAULT 0 COMMENT '状态：0-草稿，1-待确认，2-已确认',
    publish BOOLEAN DEFAULT FALSE COMMENT '是否发布'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='农场批次表';

-- 屠宰批次表
CREATE TABLE IF NOT EXISTS slau_batch (
    sb_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '屠宰批次ID',
    batch_id VARCHAR(50) NOT NULL UNIQUE COMMENT '批次编号',
    slau_id INT NOT NULL COMMENT '屠宰场ID（对应node_info.node_id）',
    fb_id INT NOT NULL COMMENT '农场批次ID',
    type VARCHAR(50) NOT NULL COMMENT '产品类型',
    qua_id VARCHAR(50) COMMENT '质检ID',
    test_name VARCHAR(100) COMMENT '检测名称',
    batch_date DATE NOT NULL COMMENT '批次日期',
    state INT DEFAULT 0 COMMENT '状态：0-草稿，1-待确认，2-已确认'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='屠宰批次表';

-- 批发批次表
CREATE TABLE IF NOT EXISTS whol_batch (
    wb_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '批发批次ID',
    batch_id VARCHAR(50) NOT NULL UNIQUE COMMENT '批次编号',
    whol_id INT NOT NULL COMMENT '批发商ID（对应node_info.node_id）',
    sb_id INT NOT NULL COMMENT '屠宰批次ID',
    type VARCHAR(50) NOT NULL COMMENT '产品类型',
    batch_date DATE NOT NULL COMMENT '批次日期',
    state INT DEFAULT 0 COMMENT '状态：0-草稿，1-待确认，2-已确认'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='批发批次表';

-- 零售批次表
CREATE TABLE IF NOT EXISTS reta_batch (
    rb_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '零售批次ID',
    batch_id VARCHAR(50) NOT NULL UNIQUE COMMENT '批次编号',
    reta_id INT NOT NULL COMMENT '零售商ID（对应node_info.node_id）',
    wb_id INT NOT NULL COMMENT '批发批次ID',
    type VARCHAR(50) NOT NULL COMMENT '产品类型',
    batch_date DATE NOT NULL COMMENT '批次日期',
    source_id VARCHAR(50) COMMENT '来源ID',
    source_qr VARCHAR(255) COMMENT '来源二维码',
    state INT DEFAULT 0 COMMENT '状态：0-草稿，1-待确认，2-已确认'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='零售批次表';

-- ===========================================
-- 2. 索引
-- ===========================================
CREATE INDEX idx_city_prov_id ON city(prov_id);

CREATE INDEX idx_node_info_code ON node_info(code);
CREATE INDEX idx_node_info_type ON node_info(type);

CREATE INDEX idx_farm_batch_batch_id ON farm_batch(batch_id);
CREATE INDEX idx_farm_batch_farm_id ON farm_batch(farm_id);
CREATE INDEX idx_farm_batch_state ON farm_batch(state);
CREATE INDEX idx_farm_batch_batch_date ON farm_batch(batch_date);

CREATE INDEX idx_slau_batch_batch_id ON slau_batch(batch_id);
CREATE INDEX idx_slau_batch_slau_id ON slau_batch(slau_id);
CREATE INDEX idx_slau_batch_fb_id ON slau_batch(fb_id);
CREATE INDEX idx_slau_batch_state ON slau_batch(state);
CREATE INDEX idx_slau_batch_batch_date ON slau_batch(batch_date);

CREATE INDEX idx_whol_batch_batch_id ON whol_batch(batch_id);
CREATE INDEX idx_whol_batch_whol_id ON whol_batch(whol_id);
CREATE INDEX idx_whol_batch_sb_id ON whol_batch(sb_id);
CREATE INDEX idx_whol_batch_state ON whol_batch(state);
CREATE INDEX idx_whol_batch_batch_date ON whol_batch(batch_date);

CREATE INDEX idx_reta_batch_batch_id ON reta_batch(batch_id);
CREATE INDEX idx_reta_batch_reta_id ON reta_batch(reta_id);
CREATE INDEX idx_reta_batch_wb_id ON reta_batch(wb_id);
CREATE INDEX idx_reta_batch_state ON reta_batch(state);
CREATE INDEX idx_reta_batch_batch_date ON reta_batch(batch_date);

-- ===========================================
-- 3. 视图：v_all_batches
-- ===========================================
DROP VIEW IF EXISTS v_all_batches;
CREATE VIEW v_all_batches AS
SELECT 
    'farm' AS batch_type,
    fb.fb_id AS batch_pk,
    fb.batch_id,
    fb.type,
    fb.batch_date,
    fb.state,
    fb.farm_id AS enterprise_id,
    COALESCE(ni.name, '未知农场') AS enterprise_name,
    COALESCE(ni.code, 'FARM') AS enterprise_code,
    1 AS enterprise_type,
    CASE 
        WHEN fb.state = 0 THEN '草稿'
        WHEN fb.state = 1 THEN '待确认'
        WHEN fb.state = 2 THEN '已确认'
        ELSE '未知状态'
    END AS state_text,
    fb.acq_id AS cert_id,
    fb.test_name,
    NULL AS source_id,
    fb.batch_date AS create_time
FROM farm_batch fb
LEFT JOIN node_info ni ON fb.farm_id = ni.node_id AND ni.type = 1

UNION ALL

SELECT 
    'slau' AS batch_type,
    sb.sb_id AS batch_pk,
    sb.batch_id,
    sb.type,
    sb.batch_date,
    sb.state,
    sb.slau_id AS enterprise_id,
    COALESCE(ni.name, '未知屠宰场') AS enterprise_name,
    COALESCE(ni.code, 'SLAU') AS enterprise_code,
    2 AS enterprise_type,
    CASE 
        WHEN sb.state = 0 THEN '草稿'
        WHEN sb.state = 1 THEN '待确认'
        WHEN sb.state = 2 THEN '已确认'
        ELSE '未知状态'
    END AS state_text,
    sb.qua_id AS cert_id,
    sb.test_name,
    NULL AS source_id,
    sb.batch_date AS create_time
FROM slau_batch sb
LEFT JOIN node_info ni ON sb.slau_id = ni.node_id AND ni.type = 2

UNION ALL

SELECT 
    'whol' AS batch_type,
    wb.wb_id AS batch_pk,
    wb.batch_id,
    wb.type,
    wb.batch_date,
    wb.state,
    wb.whol_id AS enterprise_id,
    COALESCE(ni.name, '未知批发商') AS enterprise_name,
    COALESCE(ni.code, 'WHOL') AS enterprise_code,
    3 AS enterprise_type,
    CASE 
        WHEN wb.state = 0 THEN '草稿'
        WHEN wb.state = 1 THEN '待确认'
        WHEN wb.state = 2 THEN '已确认'
        ELSE '未知状态'
    END AS state_text,
    NULL AS cert_id,
    NULL AS test_name,
    NULL AS source_id,
    wb.batch_date AS create_time
FROM whol_batch wb
LEFT JOIN node_info ni ON wb.whol_id = ni.node_id AND ni.type = 3

UNION ALL

SELECT 
    'reta' AS batch_type,
    rb.rb_id AS batch_pk,
    rb.batch_id,
    rb.type,
    rb.batch_date,
    rb.state,
    rb.reta_id AS enterprise_id,
    COALESCE(ni.name, '未知零售商') AS enterprise_name,
    COALESCE(ni.code, 'RETA') AS enterprise_code,
    4 AS enterprise_type,
    CASE 
        WHEN rb.state = 0 THEN '草稿'
        WHEN rb.state = 1 THEN '待确认'
        WHEN rb.state = 2 THEN '已确认'
        ELSE '未知状态'
    END AS state_text,
    NULL AS cert_id,
    NULL AS test_name,
    rb.source_id,
    rb.batch_date AS create_time
FROM reta_batch rb
LEFT JOIN node_info ni ON rb.reta_id = ni.node_id AND ni.type = 4;

-- ===========================================
-- 4. 基础数据插入
-- ===========================================

-- 管理员
INSERT INTO admin (admin_name, admin_password, remarks) VALUES 
('admin', 'admin123', '系统默认管理员');

-- 省份
INSERT INTO province (prov_name, remarks) VALUES 
('广东省', '广东省'),
('北京市', '北京市'),
('上海市', '上海市'),
('江苏省', '江苏省'),
('浙江省', '浙江省');

-- 城市
INSERT INTO city (city_name, prov_id, remarks) VALUES 
('广州市', 1, '广东省省会'),
('深圳市', 1, '经济特区'),
('北京市', 2, '首都'),
('上海市', 3, '直辖市'),
('南京市', 4, '江苏省省会'),
('杭州市', 5, '浙江省省会');

-- 节点信息（企业）
INSERT INTO node_info (code, password, name, type, prov_id, city_id, address, corporation, telephone) VALUES 
('admin',   'admin123', '管理员节点', 0, 1, 1, '广州市',        '系统管理',       '020-12345678'),
('FARM001', 'farm123',  '绿色农场',   1, 1, 1, '广州市白云区',  '绿色农场有限公司', '020-12345678'),
('SLAU001', 'slau123',  '优质屠宰场', 2, 1, 1, '广州市番禺区',  '优质屠宰有限公司', '020-87654321'),
('WHOL001', 'whol123',  '新鲜批发商', 3, 1, 2, '深圳市南山区',  '新鲜批发有限公司', '0755-11111111'),
('RETA001', 'reta123',  '便民超市',   4, 1, 2, '深圳市福田区',  '便民超市连锁',   '0755-22222222');

-- ===========================================
-- 5. 示例批次数据（确保依赖顺序）
--    状态：0=待处理，1=已处理，2=已完成
-- ===========================================

-- 获取企业节点ID
SET @farm_node_id = (SELECT node_id FROM node_info WHERE type = 1 LIMIT 1);
SET @slau_node_id = (SELECT node_id FROM node_info WHERE type = 2 LIMIT 1);
SET @whol_node_id = (SELECT node_id FROM node_info WHERE type = 3 LIMIT 1);
SET @reta_node_id = (SELECT node_id FROM node_info WHERE type = 4 LIMIT 1);

-- 农场批次
INSERT INTO farm_batch (batch_id, farm_id, type, acq_id, test_name, batch_date, state, publish) VALUES 
('FB20241015001', @farm_node_id, '猪肉', 'ACQ001', '食品安全检测', '2024-10-15', 1, TRUE),
('FB20241015002', @farm_node_id, '牛肉', 'ACQ002', '质量检测',     '2024-10-15', 0, FALSE),
('FB20241015003', @farm_node_id, '鸡肉', 'ACQ003', '禽类检测',     '2024-10-15', 2, TRUE);

SET @fb_id_1 = (SELECT fb_id FROM farm_batch WHERE batch_id = 'FB20241015001');
SET @fb_id_2 = (SELECT fb_id FROM farm_batch WHERE batch_id = 'FB20241015002');
SET @fb_id_3 = (SELECT fb_id FROM farm_batch WHERE batch_id = 'FB20241015003');

-- 屠宰批次
INSERT INTO slau_batch (batch_id, slau_id, fb_id, type, qua_id, test_name, batch_date, state) VALUES 
('SB20241015001', @slau_node_id, @fb_id_1, '猪肉', 'QUA001', '屠宰后检测',   '2024-10-15', 1),
('SB20241015002', @slau_node_id, @fb_id_2, '牛肉', 'QUA002', '屠宰后检测',   '2024-10-15', 0),
('SB20241015003', @slau_node_id, @fb_id_3, '鸡肉', 'QUA003', '禽类屠宰检测', '2024-10-15', 2);

SET @sb_id_1 = (SELECT sb_id FROM slau_batch WHERE batch_id = 'SB20241015001');
SET @sb_id_2 = (SELECT sb_id FROM slau_batch WHERE batch_id = 'SB20241015002');
SET @sb_id_3 = (SELECT sb_id FROM slau_batch WHERE batch_id = 'SB20241015003');

-- 批发批次
INSERT INTO whol_batch (batch_id, whol_id, sb_id, type, batch_date, state) VALUES 
('WB20241015001', @whol_node_id, @sb_id_1, '猪肉', '2024-10-15', 1),
('WB20241015002', @whol_node_id, @sb_id_2, '牛肉', '2024-10-15', 0),
('WB20241015003', @whol_node_id, @sb_id_3, '鸡肉', '2024-10-15', 2);

SET @wb_id_1 = (SELECT wb_id FROM whol_batch WHERE batch_id = 'WB20241015001');
SET @wb_id_2 = (SELECT wb_id FROM whol_batch WHERE batch_id = 'WB20241015002');
SET @wb_id_3 = (SELECT wb_id FROM whol_batch WHERE batch_id = 'WB20241015003');

-- 零售批次
INSERT INTO reta_batch (batch_id, reta_id, wb_id, type, batch_date, source_id, source_qr, state) VALUES 
('RB20241015001', @reta_node_id, @wb_id_1, '猪肉', '2024-10-15', 'SRC001', 'QR_CODE_001', 1),
('RB20241015002', @reta_node_id, @wb_id_2, '牛肉', '2024-10-15', 'SRC002', 'QR_CODE_002', 0),
('RB20241015003', @reta_node_id, @wb_id_3, '鸡肉', '2024-10-15', 'SRC003', 'QR_CODE_003', 2);

-- 完成
SELECT '=== 食品溯源系统（建表+插数）初始化完成 ===' AS done;