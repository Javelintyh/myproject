from flask_sqlalchemy import SQLAlchemy
from datetime import datetime
from werkzeug.security import generate_password_hash, check_password_hash

db = SQLAlchemy()

class User(db.Model):
    __tablename__ = 'users'
    id = db.Column(db.Integer, primary_key=True)
    username = db.Column(db.String(80), unique=True, nullable=False)
    password = db.Column(db.String(120), nullable=False)
    role = db.Column(db.String(20), nullable=False)  # learner, organization
    avatar = db.Column(db.String(200), default='')  # 头像URL
    email = db.Column(db.String(120))  # 邮箱
    phone = db.Column(db.String(20))  # 手机号
    bio = db.Column(db.Text)  # 个人简介
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    
    def check_password(self, password):
        return check_password_hash(self.password, password)
    
    # 关系
    learner = db.relationship('Learner', backref='user', uselist=False, cascade='all, delete-orphan')
    organization = db.relationship('Organization', backref='user', uselist=False, cascade='all, delete-orphan')

class Learner(db.Model):
    __tablename__ = 'learners'
    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    level = db.Column(db.String(20), default='beginner')
    points = db.Column(db.Integer, default=0)
    
    # 关系
    learning_records = db.relationship('LearningRecord', backref='learner', lazy=True)
    activity_participations = db.relationship('ActivityParticipant', backref='learner', lazy=True, cascade='all, delete-orphan')

class Organization(db.Model):
    __tablename__ = 'organizations'
    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    name = db.Column(db.String(100), nullable=False)
    description = db.Column(db.Text)
    contact_info = db.Column(db.String(200))
    code = db.Column(db.String(6), unique=True)  # 组织码
    email = db.Column(db.String(100))  # 邮箱
    phone = db.Column(db.String(20))  # 手机号
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    
    # 关系
    activities = db.relationship('Activity', backref='organization', lazy=True, cascade='all, delete-orphan')

class LearningRecord(db.Model):
    __tablename__ = 'learning_records'
    id = db.Column(db.Integer, primary_key=True)
    learner_id = db.Column(db.Integer, db.ForeignKey('learners.id'), nullable=False)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    content_id = db.Column(db.Integer, db.ForeignKey('learning_contents.id'), nullable=False)
    content_type = db.Column(db.String(20), nullable=False)
    progress = db.Column(db.Integer, default=0)  # 0-100
    completed = db.Column(db.Boolean, default=False)
    real_duration = db.Column(db.Integer, default=0)  # 实际用时，单位秒
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    # 添加关系
    user = db.relationship('User', backref='learning_records')

class LearningContent(db.Model):
    __tablename__ = 'learning_contents'
    id = db.Column(db.Integer, primary_key=True)
    title = db.Column(db.String(100), nullable=False)
    description = db.Column(db.Text, nullable=False)
    content = db.Column(db.Text, nullable=False)
    content_type = db.Column(db.String(20), nullable=False)
    image_url = db.Column(db.String(200))
    duration = db.Column(db.Integer)  # 学习时长（分钟）
    difficulty = db.Column(db.String(20))  # 难度级别
    points = db.Column(db.Integer, default=0)  # 完成可获得的积分
    parent_id = db.Column(db.Integer, db.ForeignKey('learning_contents.id'))  # 父级内容ID
    media_url = db.Column(db.String(200))  # 媒体文件URL
    media_type = db.Column(db.String(20))  # 媒体类型（image/video）
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    
    # 关系
    learning_records = db.relationship('LearningRecord', backref='content', lazy=True, cascade='all, delete-orphan')
    contents = db.relationship('LearningContent', backref=db.backref('parent', remote_side=[id]), lazy=True)

class Post(db.Model):
    __tablename__ = 'posts'
    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    title = db.Column(db.String(100), nullable=False)
    content = db.Column(db.Text, nullable=False)
    likes = db.Column(db.Integer, default=0)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)
    
    # 关系
    author = db.relationship('User', backref='posts')
    comments = db.relationship('Comment', backref='post', lazy=True, cascade='all, delete-orphan')

class Comment(db.Model):
    __tablename__ = 'comments'
    id = db.Column(db.Integer, primary_key=True)
    post_id = db.Column(db.Integer, db.ForeignKey('posts.id'), nullable=False)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    content = db.Column(db.Text, nullable=False)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    
    # 关系
    # 删除重复的关系定义，因为已经在 Post 和 User 模型中定义了 backref

class Activity(db.Model):
    __tablename__ = 'activities'
    id = db.Column(db.Integer, primary_key=True)
    organization_id = db.Column(db.Integer, db.ForeignKey('organizations.id'), nullable=False)
    title = db.Column(db.String(100), nullable=False)
    description = db.Column(db.Text, nullable=False)
    start_time = db.Column(db.DateTime, nullable=False)
    end_time = db.Column(db.DateTime, nullable=False)
    location = db.Column(db.String(200))
    max_participants = db.Column(db.Integer)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    
    # 关系
    participants = db.relationship('ActivityParticipant', backref='activity', lazy=True, cascade='all, delete-orphan')

class ActivityParticipant(db.Model):
    __tablename__ = 'activity_participants'
    id = db.Column(db.Integer, primary_key=True)
    activity_id = db.Column(db.Integer, db.ForeignKey('activities.id'), nullable=False)
    learner_id = db.Column(db.Integer, db.ForeignKey('learners.id'), nullable=False)
    status = db.Column(db.String(20), default='registered')  # registered, attended, cancelled
    registered_at = db.Column(db.DateTime, default=datetime.utcnow)

class OfficialActivity(db.Model):
    __tablename__ = 'official_activity'
    id = db.Column(db.Integer, primary_key=True)
    title = db.Column(db.String(200), nullable=False)
    description = db.Column(db.Text, nullable=False)
    start_time = db.Column(db.DateTime, nullable=False)
    end_time = db.Column(db.DateTime, nullable=False)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)

class DataReport(db.Model):
    __tablename__ = 'data_report'
    id = db.Column(db.Integer, primary_key=True)
    title = db.Column(db.String(200), nullable=False)
    report_type = db.Column(db.String(50), nullable=False)  # 报告类型
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    stat_items = db.relationship('StatItem', backref='report', lazy=True)

class StatItem(db.Model):
    __tablename__ = 'stat_item'
    id = db.Column(db.Integer, primary_key=True)
    report_id = db.Column(db.Integer, db.ForeignKey('data_report.id'), nullable=False)
    name = db.Column(db.String(100), nullable=False)
    value = db.Column(db.Float, nullable=False)
    description = db.Column(db.Text)

class CantoneseWord(db.Model):
    __tablename__ = 'cantonese_words'
    
    id = db.Column(db.Integer, primary_key=True)
    cantonese_word = db.Column(db.String(100), nullable=False)
    mandarin_meaning = db.Column(db.String(200), nullable=False)
    difficulty = db.Column(db.String(20), nullable=False)  # 初级、中级、高级
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    
    # 关联学习记录
    word_records = db.relationship('WordLearningRecord', backref='word', lazy=True)

class WordLearningRecord(db.Model):
    __tablename__ = 'word_learning_records'
    
    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    word_id = db.Column(db.Integer, db.ForeignKey('cantonese_words.id'), nullable=False)
    is_correct = db.Column(db.Boolean, nullable=False)
    review_time = db.Column(db.DateTime)  # 下次复习时间
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    
    # 关联用户
    user = db.relationship('User', backref='word_learning_records') 

class DialectUsageRecord(db.Model):
    __tablename__ = 'dialect_usage_records'
    
    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    word_id = db.Column(db.Integer, db.ForeignKey('cantonese_words.id'), nullable=False)
    context = db.Column(db.String(255))
    location = db.Column(db.String(255))
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    
    user = db.relationship('User', backref='dialect_usage_records')
    word = db.relationship('CantoneseWord', backref='usage_records')

class LearningFeedback(db.Model):
    __tablename__ = 'learning_feedbacks'
    
    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    content_type = db.Column(db.String(50), nullable=False)  # 内容类型：word, scene, post等
    content_id = db.Column(db.Integer, nullable=False)  # 对应内容的ID
    rating = db.Column(db.Float)  # 评分（1-5）
    difficulty = db.Column(db.String(20))  # 难度：easy, medium, hard
    comment = db.Column(db.Text)  # 反馈内容
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    
    user = db.relationship('User', backref='learning_feedbacks') 

class PostLike(db.Model):
    __tablename__ = 'post_likes'
    id = db.Column(db.Integer, primary_key=True)
    post_id = db.Column(db.Integer, db.ForeignKey('posts.id'), nullable=False)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    
    # 关系
    post = db.relationship('Post', backref='post_likes')
    user = db.relationship('User', backref='post_likes')
    
    # 确保每个用户只能点赞一次
    __table_args__ = (
        db.UniqueConstraint('post_id', 'user_id', name='unique_post_like'),
    ) 