-- 1. 创建院系表
CREATE TABLE department (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- 2. 创建专业表
CREATE TABLE major (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    dept_id INT,
    FOREIGN KEY (dept_id) REFERENCES department(id)
);

-- 3. 创建班级表
CREATE TABLE clazz (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    major_id INT,
    student_count INT DEFAULT 0,
    FOREIGN KEY (major_id) REFERENCES major(id)
);

-- 4. 创建学生表
CREATE TABLE student (
    id VARCHAR(20) PRIMARY KEY, -- 学号
    name VARCHAR(50) NOT NULL,
    gender CHAR(2) NOT NULL,
    birthday DATE,
    class_id INT,
    FOREIGN KEY (class_id) REFERENCES clazz(id),
    -- (8) Check 约束：性别只能为“男”或“女”
    CONSTRAINT chk_gender CHECK (gender IN ('男', '女'))
);

-- 5. 创建课程表
CREATE TABLE course (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    credit INT
);

-- 6. 创建成绩表
CREATE TABLE grade (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id VARCHAR(20),
    course_id INT,
    score DECIMAL(5,2),
    FOREIGN KEY (student_id) REFERENCES student(id),
    FOREIGN KEY (course_id) REFERENCES course(id)
);

-- 7. 创建奖惩表
CREATE TABLE reward_punish (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id VARCHAR(20),
    type ENUM('奖励', '惩罚'),
    content TEXT,
    record_date DATE,
    FOREIGN KEY (student_id) REFERENCES student(id)
);

-- (5) 创建视图：查询学生学号、姓名、性别、院系、专业、班级信息
CREATE VIEW v_student_info AS
SELECT 
    s.id AS student_id,
    s.name AS student_name,
    s.gender,
    d.name AS dept_name,
    m.name AS major_name,
    c.name AS class_name
FROM student s
JOIN clazz c ON s.class_id = c.id
JOIN major m ON c.major_id = m.id
JOIN department d ON m.dept_id = d.id;

-- (6) 创建存储过程：统计各院系、专业学生的男女人数
DELIMITER //
CREATE PROCEDURE sp_count_student_gender()
BEGIN
    SELECT 
        d.name AS dept_name,
        m.name AS major_name,
        s.gender,
        COUNT(*) AS count
    FROM student s
    JOIN clazz c ON s.class_id = c.id
    JOIN major m ON c.major_id = m.id
    JOIN department d ON m.dept_id = d.id
    GROUP BY d.name, m.name, s.gender;
END //
DELIMITER ;

-- (7) 创建触发器：当新增、修改或删除学生时自动修改相应班级的学生人数
DELIMITER //

-- 新增学生触发器
CREATE TRIGGER tr_student_insert AFTER INSERT ON student
FOR EACH ROW
BEGIN
    UPDATE clazz SET student_count = student_count + 1 WHERE id = NEW.class_id;
END //

-- 删除学生触发器
CREATE TRIGGER tr_student_delete AFTER DELETE ON student
FOR EACH ROW
BEGIN
    UPDATE clazz SET student_count = student_count - 1 WHERE id = OLD.class_id;
END //

-- 修改学生所属班级触发器
CREATE TRIGGER tr_student_update AFTER UPDATE ON student
FOR EACH ROW
BEGIN
    IF OLD.class_id <> NEW.class_id THEN
        UPDATE clazz SET student_count = student_count - 1 WHERE id = OLD.class_id;
        UPDATE clazz SET student_count = student_count + 1 WHERE id = NEW.class_id;
    END IF;
END //

DELIMITER ;
