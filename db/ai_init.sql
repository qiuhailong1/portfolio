-- AI智能服务数据库表

-- AI对话记忆表
DROP TABLE IF EXISTS t_ai_conversation;
CREATE TABLE t_ai_conversation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(64) NOT NULL COMMENT '会话ID',
    user_id VARCHAR(64) COMMENT '用户ID',
    role VARCHAR(20) NOT NULL COMMENT '角色: user/assistant/system/function',
    content TEXT NOT NULL COMMENT '消息内容',
    function_name VARCHAR(50) COMMENT 'Function Calling函数名',
    function_result TEXT COMMENT 'Function Calling结果',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_session_id (session_id),
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) COMMENT 'AI对话记忆表';

-- 社区知识库表
DROP TABLE IF EXISTS t_knowledge_base;
CREATE TABLE t_knowledge_base (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(50) NOT NULL COMMENT '分类: community_guide/faq/repair_tips/announcement',
    title VARCHAR(200) NOT NULL COMMENT '知识标题',
    content TEXT NOT NULL COMMENT '知识内容',
    keywords VARCHAR(500) COMMENT '关键词，逗号分隔',
    embedding TEXT COMMENT '文本向量(JSON数组)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_keywords (keywords),
    FULLTEXT INDEX ft_content (title, content, keywords)
) COMMENT '社区知识库表';

-- 初始化社区知识库数据
INSERT INTO t_knowledge_base (category, title, content, keywords) VALUES
('community_guide', '社区入住指南', '欢迎您入住本社区！以下是入住须知：1. 请到物业管理处登记入住信息，绑定住房。2. 下载社区APP可进行报修、访客预约等操作。3. 生活垃圾请分类投放至指定地点。4. 小区门禁时间为23:00-6:00，请合理安排出行。5. 如有任何问题，请拨打物业24小时服务热线：13800000000。', '入住,指南,物业,门禁,垃圾,分类'),
('community_guide', '停车管理规定', '小区停车管理规定：1. 每户可申请1-2个停车位。2. 地面停车位月租200元，地下停车位月租300元。3. 访客车辆需提前预约，临时停车按小时收费。4. 禁止占用消防通道和他人车位。5. 新能源车充电桩位于地下车库B2层。', '停车,车位,充电桩,访客,车辆'),
('faq', '如何提交报修申请', '提交报修申请的步骤：1. 登录社区APP进入"报修申请"页面。2. 选择需要维修的房屋。3. 填写报修标题和详细描述（可上传照片）。4. 提交后物业会在1个工作日内联系您确认。紧急维修（漏水、断电等）请直接拨打物业热线。', '报修,申请,维修,漏水,断电'),
('faq', '如何预约访客', '预约访客的方法：1. 登录社区APP进入"访客预约"页面。2. 填写访客姓名、手机号和预计到访时间。3. 提交后系统生成通行码。4. 将通行码发送给访客，访客在门岗出示即可。5. 物业审核通过后访客方可进入。', '访客,预约,通行码,门岗'),
('faq', '物业费缴纳说明', '物业费缴纳方式：1. 物业费标准为2.5元/平米/月。2. 可通过社区APP在线缴纳。3. 也可到物业服务中心现场缴纳。4. 每月10日前缴纳当月费用。5. 逾期将产生滞纳金（每日万分之五）。', '物业费,缴纳,标准,滞纳金'),
('repair_tips', '常见家庭维修小贴士', '家庭常见问题处理：1. 水管轻微漏水可先关闭阀门并联系物业。2. 电路跳闸先检查是否过载，切勿自行改装线路。3. 空调不制冷可能是滤网需清洗。4. 门窗异响可涂抹润滑油。5. 墙面小裂缝属于正常沉降，大裂缝需报修。', '维修,水管,电路,空调,门窗,墙面'),
('repair_tips', '紧急情况处理指南', '紧急情况处理：1. 火灾：立即拨打119并通知物业，使用楼道灭火器。2. 燃气泄漏：关闭阀门，开窗通风，勿开关电器，撤离后拨打燃气公司电话。3. 水管爆裂：立即关闭总阀门，联系物业紧急维修。4. 电梯困人：按警铃并拨打物业电话，切勿强行开门。', '紧急,火灾,燃气,漏水,电梯,安全'),
('announcement', '关于小区绿化改造的通知', '各位业主/住户：为提升小区居住环境，将于下月起对小区中心花园进行绿化升级改造。施工期间部分区域将临时封闭，施工时间为工作日8:00-18:00。预计工期2个月。给您带来的不便敬请谅解！', '绿化,改造,施工,花园'),
('announcement', '春节安全防范温馨提示', '各位业主/住户：春节将至，物业服务中心温馨提示：1. 外出请关好门窗、水电。2. 禁止在楼道堆放杂物。3. 禁止在小区内燃放烟花爆竹。4. 发现可疑人员请及时联系物业。5. 物业24小时值班电话保持畅通。祝大家新春快乐！', '春节,安全,烟花,防范,提示');