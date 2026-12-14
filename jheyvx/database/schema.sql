CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  email VARCHAR(150) NOT NULL UNIQUE,
  full_name VARCHAR(140) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  oauth_provider VARCHAR(24) NULL,
  oauth_subject VARCHAR(160) NULL,
  role ENUM('ADMIN','TEACHER','STUDENT') NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_users_oauth_identity(oauth_provider, oauth_subject)
);
CREATE TABLE IF NOT EXISTS students (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(24) NOT NULL UNIQUE,
  first_name VARCHAR(80) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  program VARCHAR(120) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_student_name(last_name,first_name)
);
CREATE TABLE IF NOT EXISTS courses (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(24) NOT NULL UNIQUE,
  name VARCHAR(140) NOT NULL,
  description VARCHAR(600),
  credits INT NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  is_free BOOLEAN NOT NULL DEFAULT TRUE,
  price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  CHECK (credits BETWEEN 1 AND 20)
);
CREATE TABLE IF NOT EXISTS payment_settings (
  id BIGINT PRIMARY KEY DEFAULT 1,
  provider VARCHAR(100) NOT NULL DEFAULT 'Pendiente de configurar',
  payee VARCHAR(140) NOT NULL DEFAULT '',
  instructions VARCHAR(300) NOT NULL DEFAULT '',
  checkout_url VARCHAR(500),
  qr_image_url VARCHAR(500) NOT NULL DEFAULT '',
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CHECK (id = 1)
);
CREATE TABLE IF NOT EXISTS enrollments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  course_id BIGINT NOT NULL,
  term VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_student_course_term(student_id,course_id,term),
  CONSTRAINT fk_enrollment_student FOREIGN KEY(student_id) REFERENCES students(id),
  CONSTRAINT fk_enrollment_course FOREIGN KEY(course_id) REFERENCES courses(id),
  INDEX idx_enrollment_term(term,status)
);
CREATE TABLE IF NOT EXISTS grades (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  enrollment_id BIGINT NOT NULL,
  title VARCHAR(140) NOT NULL,
  score DECIMAL(6,2) NOT NULL,
  max_score DECIMAL(6,2) NOT NULL,
  graded_at DATE NOT NULL,
  CHECK (score >= 0 AND max_score > 0 AND score <= max_score),
  CONSTRAINT fk_grade_enrollment FOREIGN KEY(enrollment_id) REFERENCES enrollments(id),
  INDEX idx_grade_enrollment(enrollment_id,graded_at)
);

CREATE TABLE IF NOT EXISTS lessons (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  title VARCHAR(140) NOT NULL,
  content VARCHAR(6000) NOT NULL,
  UNIQUE KEY uk_lesson(course_id,title),
  FOREIGN KEY (course_id) REFERENCES courses(id)
);
CREATE TABLE IF NOT EXISTS lesson_completion (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  lesson_id BIGINT NOT NULL,
  UNIQUE KEY uk_progress(student_id,lesson_id),
  FOREIGN KEY (student_id) REFERENCES students(id),
  FOREIGN KEY (lesson_id) REFERENCES lessons(id)
);
