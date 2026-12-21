
-- 1. users 用户表
CREATE TABLE IF NOT EXISTS users (
  user_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
  phone VARCHAR(20) COMMENT '手机号',
  name VARCHAR(50) NOT NULL COMMENT '姓名',
  age INT COMMENT '年龄',
  gender TINYINT COMMENT '性别(0:未知,1:男,2:女)',
  email VARCHAR(100) COMMENT '邮箱',
  role TINYINT NOT NULL COMMENT '角色(1:学生,2:教师,3:超级管理员)',
  password VARCHAR(255) NOT NULL COMMENT '密码',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. courses 课程表
CREATE TABLE IF NOT EXISTS courses (
  course_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '课程ID',
  course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
  course_order INT COMMENT '课程顺序(8周编排)',
  description TEXT COMMENT '课程描述'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 3. course_sections 课程章节表
CREATE TABLE IF NOT EXISTS course_sections (
  section_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '课程章节ID',
  course_id INT NOT NULL COMMENT '课程ID',
  section_name VARCHAR(100) NOT NULL COMMENT '章节名称',
  `order` INT COMMENT '顺序',
  description TEXT COMMENT '小节讲解内容',
  FOREIGN KEY (course_id) REFERENCES courses(course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程章节表';

-- 4. python_chaps 语法章节表
CREATE TABLE IF NOT EXISTS python_chaps (
  chap_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '章节ID',
  chap_name VARCHAR(100) NOT NULL COMMENT '章节名称',
  `order` INT COMMENT '顺序',
  description TEXT COMMENT '讲解卡内容',
  external_link VARCHAR(500) COMMENT '外部链接'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='语法章节表';

-- 5. syntax_units 语法单元表 (FR-B-01)
CREATE TABLE IF NOT EXISTS syntax_units (
  unit_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '语法单元ID',
  unit_name VARCHAR(50) NOT NULL COMMENT '语法单元名称',
  chap_id INT COMMENT '关联章节ID',
  lecture_card TEXT COMMENT '讲解卡内容',
  micro_tasks TEXT COMMENT '微任务(JSON)',
  test_cases TEXT COMMENT '自动验收用例(JSON)',
  order_index INT COMMENT '展示顺序',
  FOREIGN KEY (chap_id) REFERENCES python_chaps(chap_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='语法单元表';

-- 6. learning_sessions 学习会话表
CREATE TABLE IF NOT EXISTS learning_sessions (
  session_id VARCHAR(36) PRIMARY KEY COMMENT '会话号(UUID)',
  user_id INT NOT NULL COMMENT '学生用户ID',
  course_id INT COMMENT '所属课程ID',
  chap_id INT COMMENT '当前章节ID',
  current_level TINYINT DEFAULT 1 COMMENT '当前披露等级(1-4)',
  fail_count INT DEFAULT 0 COMMENT '连续失败次数',
  help_count INT DEFAULT 0 COMMENT '求助次数',
  status TINYINT DEFAULT 0 COMMENT '状态(0:进行中,1:已完成)',
  start_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
  last_active_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最近活跃时间',
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  FOREIGN KEY (course_id) REFERENCES courses(course_id),
  FOREIGN KEY (chap_id) REFERENCES python_chaps(chap_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习会话表';

-- 7. question_banks 题库表
CREATE TABLE IF NOT EXISTS question_banks (
  question_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '题目ID',
  question_type VARCHAR(20) NOT NULL COMMENT '题目类型(选择题/填空题/编程题)',
  question_content TEXT NOT NULL COMMENT '题目内容',
  question_options TEXT COMMENT '题目选项(选择题)',
  question_answer TEXT COMMENT '题目答案(纯文本)',
  question_answer_json TEXT COMMENT '结构化答案(JSON)',
  question_analysis TEXT COMMENT '题目解析',
  difficulty TINYINT COMMENT '难度(1:易,2:中,3:难)',
  grammar_unit VARCHAR(50) COMMENT '所属语法单元',
  tip1 TEXT COMMENT '提示1',
  tip2 TEXT COMMENT '提示2',
  tip3 TEXT COMMENT '提示3',
  tip4 TEXT COMMENT '提示4',
  suggestion_score INT COMMENT '建议分数',
  chap_id INT COMMENT '章节ID',
  FOREIGN KEY (chap_id) REFERENCES python_chaps(chap_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='题库表';

-- 8. practices 练习表
CREATE TABLE IF NOT EXISTS practices (
  practice_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '练习ID',
  chap_id INT COMMENT '章节ID',
  course_id INT COMMENT '课程ID',
  practice_name VARCHAR(100) NOT NULL COMMENT '练习名称',
  practice_description TEXT COMMENT '练习描述',
  question_ids TEXT COMMENT '题目ID列表(JSON)',
  score INT COMMENT '练习分数',
  status TINYINT DEFAULT 0 COMMENT '状态(0:未发布,1:已发布)',
  question_setter INT COMMENT '出题人ID',
  deadline DATETIME COMMENT '截止时间',
  FOREIGN KEY (chap_id) REFERENCES python_chaps(chap_id),
  FOREIGN KEY (course_id) REFERENCES courses(course_id),
  FOREIGN KEY (question_setter) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='练习表';

-- 9. answering_situations 答题情况表
CREATE TABLE IF NOT EXISTS answering_situations (
  answering_situation_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '答题情况ID',
  user_id INT NOT NULL COMMENT '用户ID',
  exercise_id INT NOT NULL COMMENT '练习题ID',
  answer TEXT COMMENT '用户答案',
  is_correct TINYINT COMMENT '是否正确(0:否,1:是)',
  answer_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '答题时间',
  tip_level TINYINT DEFAULT 0 COMMENT '披露提示等级(0-4)',
  attempt_no INT DEFAULT 1 COMMENT '第几次尝试',
  error_type VARCHAR(50) COMMENT '错因语法单元映射',
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  FOREIGN KEY (exercise_id) REFERENCES practices(practice_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='答题情况表';

-- 10. sandbox_runs 代码运行记录表
CREATE TABLE IF NOT EXISTS sandbox_runs (
  run_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '运行记录ID',
  session_id VARCHAR(36) NOT NULL COMMENT '学习会话号',
  user_id INT NOT NULL COMMENT '学生用户ID',
  question_id INT COMMENT '关联题目ID',
  unit_id INT COMMENT '映射语法单元ID',
  code_content TEXT COMMENT '提交的代码',
  stdout TEXT COMMENT '标准输出',
  stderr TEXT COMMENT '标准错误',
  traceback TEXT COMMENT '异常回溯',
  status TINYINT DEFAULT 0 COMMENT '状态(0:待运行,1:成功,2:失败,3:超时)',
  run_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '运行时间',
  FOREIGN KEY (session_id) REFERENCES learning_sessions(session_id),
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  FOREIGN KEY (question_id) REFERENCES question_banks(question_id),
  FOREIGN KEY (unit_id) REFERENCES syntax_units(unit_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码运行记录表';

-- 11. event_logs 事件记录表 (核心共享库)
CREATE TABLE IF NOT EXISTS event_logs (
  event_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '事件ID',
  user_id INT NOT NULL COMMENT '用户ID',
  event_type VARCHAR(30) NOT NULL COMMENT '事件类型(见EventType枚举)',
  event_description TEXT COMMENT '事件描述',
  event_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '事件发生时间',
  `timestamp` INT COMMENT '事件时间戳',
  agent_role TINYINT COMMENT '主链路环节标识(见AgentRole枚举,0-9)',
  session_id VARCHAR(36) COMMENT '学习会话号',
  practice_id INT COMMENT '关联练习ID',
  question_id INT COMMENT '关联题目ID',
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  FOREIGN KEY (session_id) REFERENCES learning_sessions(session_id),
  FOREIGN KEY (practice_id) REFERENCES practices(practice_id),
  FOREIGN KEY (question_id) REFERENCES question_banks(question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='事件记录表';

-- 12. intervention_plans 干预方案表
CREATE TABLE IF NOT EXISTS intervention_plans (
  plan_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '方案ID',
  teacher_id INT NOT NULL COMMENT '干预教师ID',
  student_id INT NOT NULL COMMENT '目标学生ID',
  risk_level TINYINT COMMENT '风险等级(1:低,2:中,3:高)',
  content TEXT COMMENT '干预方案内容',
  status TINYINT DEFAULT 0 COMMENT '状态(0:草稿,1:已下发,2:已完成)',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  FOREIGN KEY (teacher_id) REFERENCES users(user_id),
  FOREIGN KEY (student_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='干预方案表';

-- 13. risk_checklists 风险清单表
CREATE TABLE IF NOT EXISTS risk_checklists (
  checklist_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '风险项ID',
  plan_id INT NOT NULL COMMENT '关联干预方案ID',
  student_id INT NOT NULL COMMENT '目标学生ID',
  unit_id INT COMMENT '触发动作的语法单元ID',
  risk_type TINYINT COMMENT '风险类型(1:连续失败,2:长时间无操作,3:求助过多,4:披露等级过高,5:其他)',
  risk_detail TEXT COMMENT '风险详情',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
  FOREIGN KEY (plan_id) REFERENCES intervention_plans(plan_id),
  FOREIGN KEY (student_id) REFERENCES users(user_id),
  FOREIGN KEY (unit_id) REFERENCES syntax_units(unit_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风险清单表';
