from flask import Flask, request, jsonify, send_from_directory, url_for, send_file
from flask_sqlalchemy import SQLAlchemy
from flask_cors import CORS
from flask_jwt_extended import JWTManager, create_access_token, jwt_required, get_jwt_identity
from models import db, User, Learner, LearningRecord, LearningContent, Post, Comment, OfficialActivity, DataReport, StatItem, Activity, ActivityParticipant, Organization, CantoneseWord, WordLearningRecord, DialectUsageRecord, LearningFeedback, PostLike
from werkzeug.security import generate_password_hash, check_password_hash
from datetime import datetime, timedelta
from functools import wraps
import os
import jwt
import uuid
import logging
from sqlalchemy.sql import func
from werkzeug.utils import secure_filename
from flask_migrate import Migrate
from sqlalchemy.exc import SQLAlchemyError
import re
import random

# 配置日志
logging.basicConfig(level=logging.DEBUG)
logger = logging.getLogger(__name__)

app = Flask(__name__, static_folder='uploads', static_url_path='/uploads')

# 修改 CORS 配置
CORS(app, 
     resources={r"/api/*": {
         "origins": ["http://localhost:5173"],
         "methods": ["GET", "POST", "PUT", "DELETE", "OPTIONS"],
         "allow_headers": ["Content-Type", "Authorization"],
         "supports_credentials": True
     }},
     supports_credentials=True)

# 配置
app.config['SQLALCHEMY_DATABASE_URI'] = 'sqlite:///yueyu.db'
app.config['SQLALCHEMY_TRACK_MODIFICATIONS'] = False
app.config['JWT_SECRET_KEY'] = 'your-secret-key'
app.config['JWT_ACCESS_TOKEN_EXPIRES'] = timedelta(days=1)
app.config['SECRET_KEY'] = 'your-secret-key'

# 使用绝对路径配置上传目录
UPLOAD_FOLDER = os.path.abspath(os.path.join(os.path.dirname(__file__), 'uploads'))
app.config['UPLOAD_FOLDER'] = UPLOAD_FOLDER
app.config['MAX_CONTENT_LENGTH'] = 16 * 1024 * 1024  # 限制上传文件大小为16MB

# 确保上传目录存在
if not os.path.exists(UPLOAD_FOLDER):
    os.makedirs(UPLOAD_FOLDER)

# 初始化
db.init_app(app)
jwt = JWTManager(app)
migrate = Migrate(app, db)

# 处理OPTIONS请求的全局钩子
@app.before_request
def handle_preflight():
    if request.method == "OPTIONS":
        response = app.make_default_options_response()
        response.headers["Access-Control-Allow-Origin"] = "http://localhost:5173"
        response.headers["Access-Control-Allow-Methods"] = "GET, POST, PUT, DELETE, OPTIONS"
        response.headers["Access-Control-Allow-Headers"] = "Content-Type, Authorization"
        response.headers["Access-Control-Allow-Credentials"] = "true"
        response.headers["Access-Control-Max-Age"] = "3600"
        return response

# 初始化数据库
def init_db():
    with app.app_context():
        print('开始初始化数据库...')
        
        # 创建所有表
        db.create_all()
        
        # 检查是否已有数据
        user_count = User.query.count()
        word_count = CantoneseWord.query.count()
        post_count = Post.query.count()
        usage_count = DialectUsageRecord.query.count()
        feedback_count = LearningFeedback.query.count()
        
        if user_count == 0:
            print("添加示例用户...")
            # 添加管理员
            admin = User(
                username='admin',
                password=generate_password_hash('123456'),
                role='admin'
            )
            db.session.add(admin)
            
            # 添加测试学习者
            learner = User(
                username='study',
                password=generate_password_hash('123456'),
                role='learner'
            )
            db.session.add(learner)
            
            # 添加测试组织者
            organization = User(
                username='organization',
                password=generate_password_hash('123456'),
                role='organization'
            )
            db.session.add(organization)
            
            try:
                db.session.commit()
                print('已添加示例用户')
            except Exception as e:
                db.session.rollback()
                print(f'添加示例用户失败: {str(e)}')
                raise
        
        if word_count == 0:
            print("添加示例词汇...")
            sample_words = [
                {
                    'cantonese_word': '食嘢',
                    'mandarin_meaning': '吃东西',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '饮茶',
                    'mandarin_meaning': '喝茶',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '瞓觉',
                    'mandarin_meaning': '睡觉',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '返工',
                    'mandarin_meaning': '上班',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '落雨',
                    'mandarin_meaning': '下雨',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '行街',
                    'mandarin_meaning': '逛街',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '睇戏',
                    'mandarin_meaning': '看电影',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '倾偈',
                    'mandarin_meaning': '聊天',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '冲凉',
                    'mandarin_meaning': '洗澡',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '食饭',
                    'mandarin_meaning': '吃饭',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '返学',
                    'mandarin_meaning': '上学',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '睇书',
                    'mandarin_meaning': '看书',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '听歌',
                    'mandarin_meaning': '听音乐',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '打机',
                    'mandarin_meaning': '打游戏',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '睇电视',
                    'mandarin_meaning': '看电视',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '食早餐',
                    'mandarin_meaning': '吃早餐',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '食午餐',
                    'mandarin_meaning': '吃午餐',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '食晚餐',
                    'mandarin_meaning': '吃晚餐',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '返屋企',
                    'mandarin_meaning': '回家',
                    'difficulty': 'easy'
                },
                {
                    'cantonese_word': '去街',
                    'mandarin_meaning': '出门',
                    'difficulty': 'easy'
                }
            ]
            
            for word_data in sample_words:
                word = CantoneseWord(**word_data)
                db.session.add(word)
            
            try:
                db.session.commit()
                print(f'已添加 {len(sample_words)} 个示例词汇')
            except Exception as e:
                db.session.rollback()
                print(f'添加示例词汇失败: {str(e)}')
                raise
        else:
            print(f'数据库中已有 {word_count} 个词汇')
            
        if post_count == 0:
            print("添加示例帖子...")
            # 获取管理员用户
            admin = User.query.filter_by(username='admin').first()
            if admin:
                sample_posts = [
                    {
                        'title': '欢迎来到粤语学习社区',
                        'content': '这是一个专门为粤语学习者打造的社区，在这里你可以：\n1. 学习基础粤语词汇\n2. 参与互动练习\n3. 分享学习心得\n4. 结识志同道合的朋友\n\n让我们一起开始粤语学习之旅吧！',
                        'user_id': admin.id
                    },
                    {
                        'title': '粤语学习小贴士',
                        'content': '学习粤语的一些建议：\n1. 多听多说，不要害怕犯错\n2. 从日常用语开始学习\n3. 利用碎片时间练习\n4. 多与本地人交流\n5. 坚持每天学习\n\n记住，学习语言是一个渐进的过程，保持耐心和热情很重要！',
                        'user_id': admin.id
                    }
                ]
                
                for post_data in sample_posts:
                    post = Post(**post_data)
                    db.session.add(post)
                
                try:
                    db.session.commit()
                    print(f'已添加 {len(sample_posts)} 个示例帖子')
                except Exception as e:
                    db.session.rollback()
                    print(f'添加示例帖子失败: {str(e)}')
                    raise
                    
        if usage_count == 0:
            print("添加方言使用记录...")
            # 获取测试用户和词汇
            learner = User.query.filter_by(username='study').first()
            words = CantoneseWord.query.all()
            
            if learner and words:
                contexts = ['日常对话', '学习场景', '工作场合', '社交活动', '家庭生活']
                for i in range(50):  # 创建50条使用记录
                    record = DialectUsageRecord(
                        user_id=learner.id,
                        word_id=random.choice(words).id,
                        context=random.choice(contexts),
                        created_at=datetime.utcnow() - timedelta(days=random.randint(0, 30))
                    )
                    db.session.add(record)
                
                try:
                    db.session.commit()
                    print('已添加50条方言使用记录')
                except Exception as e:
                    db.session.rollback()
                    print(f'添加方言使用记录失败: {str(e)}')
                    raise
                    
        if feedback_count == 0:
            print("添加学习反馈...")
            # 获取测试用户
            learner = User.query.filter_by(username='study').first()
            
            if learner:
                content_types = ['word', 'scene', 'post']
                difficulties = ['easy', 'medium', 'hard']
                for i in range(30):  # 创建30条反馈
                    feedback = LearningFeedback(
                        user_id=learner.id,
                        content_type=random.choice(content_types),
                        content_id=random.randint(1, 10),
                        rating=random.randint(1, 5),
                        difficulty=random.choice(difficulties),
                        comment=f'测试反馈 {i+1}',
                        created_at=datetime.utcnow() - timedelta(days=random.randint(0, 30))
                    )
                    db.session.add(feedback)
                
                try:
                    db.session.commit()
                    print('已添加30条学习反馈')
                except Exception as e:
                    db.session.rollback()
                    print(f'添加学习反馈失败: {str(e)}')
                    raise

# 获取方言使用记录
@app.route('/api/organization/dialect-usage', methods=['GET', 'OPTIONS'])
@jwt_required()
def get_dialect_usage():
    if request.method == 'OPTIONS':
        return '', 200
        
    current_user_id = get_jwt_identity()
    user = User.query.get(current_user_id)
    
    if not user or user.role != 'organization':
        return jsonify({'error': '只有组织者可以访问此接口'}), 403
    
    try:
        # 获取最近30天的使用记录
        end_date = datetime.utcnow()
        start_date = end_date - timedelta(days=30)
        
        # 按日期统计使用记录
        daily_usage = db.session.query(
            func.date(DialectUsageRecord.created_at).label('date'),
            func.count(DialectUsageRecord.id).label('count')
        ).filter(
            DialectUsageRecord.created_at >= start_date
        ).group_by(
            func.date(DialectUsageRecord.created_at)
        ).all()
        
        # 获取使用场景分布
        context_distribution = db.session.query(
            DialectUsageRecord.context,
            func.count(DialectUsageRecord.id).label('count')
        ).group_by(
            DialectUsageRecord.context
        ).all()
        
        # 获取最常用词
        top_words = db.session.query(
            CantoneseWord.cantonese_word,
            CantoneseWord.mandarin_meaning,
            func.count(DialectUsageRecord.id).label('count')
        ).join(
            DialectUsageRecord
        ).group_by(
            CantoneseWord.id
        ).order_by(
            func.count(DialectUsageRecord.id).desc()
        ).limit(10).all()
        
        return jsonify({
            'code': 200,
            'data': {
                'daily_usage': [
                    {'date': str(record.date), 'count': record.count}
                    for record in daily_usage
                ],
                'context_distribution': [
                    {'context': record.context or '未指定', 'count': record.count}
                    for record in context_distribution
                ],
                'top_words': [
                    {
                        'word': record.cantonese_word,
                        'meaning': record.mandarin_meaning,
                        'count': record.count
                    }
                    for record in top_words
                ]
            }
        })
    except Exception as e:
        return jsonify({'error': f'获取方言使用记录失败: {str(e)}'}), 500

# 获取学习反馈
@app.route('/api/organization/learning-feedback', methods=['GET', 'OPTIONS'])
@jwt_required()
def get_learning_feedback():
    if request.method == 'OPTIONS':
        return '', 200
        
    current_user_id = get_jwt_identity()
    user = User.query.get(current_user_id)
    
    if not user or user.role != 'organization':
        return jsonify({'error': '只有组织者可以访问此接口'}), 403
    
    try:
        # 获取内容类型分布
        type_stats = db.session.query(
            LearningFeedback.content_type,
            func.count(LearningFeedback.id).label('count')
        ).group_by(
            LearningFeedback.content_type
        ).all()
        
        # 获取难度分布
        difficulty_stats = db.session.query(
            LearningFeedback.difficulty,
            func.count(LearningFeedback.id).label('count')
        ).group_by(
            LearningFeedback.difficulty
        ).all()
        
        # 获取平均评分
        avg_rating = db.session.query(
            func.avg(LearningFeedback.rating)
        ).scalar() or 0
        
        # 获取最近反馈
        recent_feedbacks = db.session.query(
            LearningFeedback,
            User.username
        ).join(
            User
        ).order_by(
            LearningFeedback.created_at.desc()
        ).limit(10).all()
        
        # 获取用户反馈统计
        user_feedback_stats = db.session.query(
            User.username,
            func.count(LearningFeedback.id).label('feedback_count'),
            func.avg(LearningFeedback.rating).label('avg_rating')
        ).join(
            LearningFeedback
        ).group_by(
            User.id
        ).all()
        
        return jsonify({
            'code': 200,
            'data': {
                'type_stats': [
                    {'type': record.content_type, 'count': record.count}
                    for record in type_stats
                ],
                'difficulty_stats': [
                    {'difficulty': record.difficulty or '未指定', 'count': record.count}
                    for record in difficulty_stats
                ],
                'avg_rating': round(avg_rating, 1),
                'recent_feedbacks': [
                    {
                        'username': record.username,
                        'content_type': record.LearningFeedback.content_type,
                        'rating': record.LearningFeedback.rating,
                        'difficulty': record.LearningFeedback.difficulty,
                        'comment': record.LearningFeedback.comment,
                        'created_at': record.LearningFeedback.created_at.strftime('%Y-%m-%d %H:%M:%S')
                    }
                    for record in recent_feedbacks
                ],
                'user_feedback_stats': [
                    {
                        'username': record.username,
                        'feedback_count': record.feedback_count,
                        'avg_rating': round(record.avg_rating or 0, 1)
                    }
                    for record in user_feedback_stats
                ]
            }
        })
    except Exception as e:
        return jsonify({'error': f'获取学习反馈失败: {str(e)}'}), 500

# 获取学习场景
@app.route('/api/scenes', methods=['GET'])
@jwt_required(optional=True)
def get_scenes():
    scenes = LearningContent.query.filter_by(content_type='scene').all()
    return jsonify([
        {
            'id': s.id,
            'title': s.title,
            'description': s.description,
            'content': s.content
        } for s in scenes
    ])

# 获取学习统计
@app.route('/api/learner/stats', methods=['GET'])
@jwt_required()
def learner_stats():
    user_id = get_jwt_identity()
    # 获取用户的学习者ID
    learner = Learner.query.filter_by(user_id=user_id).first()
    if not learner:
        return jsonify({'error': '用户不是学习者'}), 400
        
    # 统计词汇学习记录
    total_words = WordLearningRecord.query.filter_by(user_id=user_id).count()
    
    # 统计场景学习记录
    total_scenes = LearningRecord.query.filter_by(
        learner_id=learner.id,
        content_type='scene'
    ).count()
    
    # 统计总学习时长（分钟）
    total_duration = LearningRecord.query.filter(
        LearningRecord.learner_id == learner.id
    ).with_entities(
        func.sum(LearningRecord.real_duration)
    ).scalar() or 0
    
    return jsonify({
        'total_words': total_words,
        'total_scenes': total_scenes,
        'total_duration': total_duration // 60  # 转为分钟
    })

# 获取今日统计
@app.route('/api/learner/today-stats', methods=['GET'])
@jwt_required()
def get_today_stats():
    user_id = get_jwt_identity()
    print(f'获取今日统计 - 用户ID: {user_id}')
    
    today = datetime.utcnow().date()
    
    try:
        # 获取今日学习时长（秒）
        study_time = db.session.query(
            func.sum(LearningRecord.real_duration)
        ).filter(
            LearningRecord.user_id == user_id,
            func.date(LearningRecord.created_at) == today
        ).scalar() or 0
        
        # 获取今日答对的词汇数
        vocabulary_count = db.session.query(
            func.count(WordLearningRecord.id)
        ).filter(
            WordLearningRecord.user_id == user_id,
            func.date(WordLearningRecord.created_at) == today,
            WordLearningRecord.is_correct == True
        ).scalar() or 0
        
        # 获取今日总答题数
        total_answers = db.session.query(
            func.count(WordLearningRecord.id)
        ).filter(
            WordLearningRecord.user_id == user_id,
            func.date(WordLearningRecord.created_at) == today
        ).scalar() or 0
        
        # 获取今日已答对的词汇id列表
        correct_word_ids = db.session.query(
            WordLearningRecord.word_id
        ).filter(
            WordLearningRecord.user_id == user_id,
            func.date(WordLearningRecord.created_at) == today,
            WordLearningRecord.is_correct == True
        ).distinct().all()
        correct_word_ids = [w[0] for w in correct_word_ids]
        
        # 计算正确率
        accuracy = round((vocabulary_count / total_answers * 100) if total_answers > 0 else 0, 1)
        
        return jsonify({
            'studyTime': study_time // 60,  # 转换为分钟
            'vocabularyCount': vocabulary_count,
            'accuracy': accuracy,
            'correctWordIds': correct_word_ids
        })
    except Exception as e:
        print(f'获取今日统计失败: {str(e)}')
        return jsonify({'error': '获取今日统计失败'}), 500

# 获取用户信息
@app.route('/api/user/info', methods=['GET'])
@jwt_required()
def user_info():
    user_id = get_jwt_identity()
    user = User.query.get(user_id)
    if not user:
        return jsonify({'error': '用户不存在'}), 404
        
    # 获取组织信息（如果是组织者）
    organization_name = None
    if user.role == 'organization':
        organization = Organization.query.filter_by(user_id=user_id).first()
        if organization:
            organization_name = organization.name
            
    return jsonify({
        'id': user.id,
        'username': user.username,
        'role': user.role,
        'avatar': user.avatar,
        'email': user.email,
        'phone': user.phone,
        'bio': user.bio,
        'organizationName': organization_name
    })

# 获取帖子列表
@app.route('/api/posts', methods=['GET'])
@jwt_required(optional=True)
def get_posts():
    try:
        current_user_id = get_jwt_identity()
        
        # 修改查询方式，使用 select_from 明确指定连接关系
        posts = db.session.query(Post, User).\
            select_from(Post).\
            join(User, Post.user_id == User.id).\
            order_by(Post.created_at.desc()).\
            all()
        
        result = []
        for post, user in posts:
            # 检查当前用户是否点赞
            is_liked = False
            if current_user_id:
                is_liked = PostLike.query.filter_by(
                    post_id=post.id,
                    user_id=current_user_id
                ).first() is not None
            
            result.append({
                'id': post.id,
                'title': post.title,
                'content': post.content,
                'author': user.username,
                'user_id': post.user_id,
                'created_at': post.created_at.strftime('%Y-%m-%d %H:%M:%S'),
                'likes': post.likes,
                'is_liked': is_liked
            })
        
        return jsonify(result)
    except SQLAlchemyError as e:
        logger.error(f'数据库错误: {str(e)}')
        return jsonify({'error': '获取帖子失败'}), 500
    except Exception as e:
        logger.error(f'获取帖子时发生错误: {str(e)}')
        return jsonify({'error': '服务器内部错误'}), 500

# 登录接口
@app.route('/api/login', methods=['POST'])
def login():
    data = request.get_json()
    username = data.get('username')
    password = data.get('password')
    user = User.query.filter_by(username=username).first()
    
    if not user:
        return jsonify({'error': '账号未注册，请先注册'}), 401
    if not check_password_hash(user.password, password):
        return jsonify({'error': '密码错误'}), 401
        
    access_token = create_access_token(identity=str(user.id))
    return jsonify({
        'access_token': access_token,
        'user': {
            'id': user.id,
            'username': user.username,
            'role': user.role
        }
    })

# 注册接口
@app.route('/api/register', methods=['POST'])
def register():
    data = request.get_json()
    username = data.get('username')
    password = data.get('password')
    role = data.get('role')
    if User.query.filter_by(username=username).first():
        return jsonify({'error': '用户名已存在'}), 400
    user = User(username=username, password=generate_password_hash(password), role=role)
    db.session.add(user)
    db.session.commit()
    return jsonify({'msg': '注册成功'})

# 更新个人信息
@app.route('/api/user/update', methods=['POST'])
@jwt_required()
def update_profile():
    user_id = get_jwt_identity()
    data = request.get_json()
    user = User.query.get(user_id)
    
    if not user:
        return jsonify({'error': '用户不存在'}), 404
        
    # 检查用户名是否已存在
    if 'username' in data and data['username'] != user.username:
        existing_user = User.query.filter_by(username=data['username']).first()
        if existing_user:
            return jsonify({'error': '用户名已存在'}), 400
        user.username = data['username']
    
    # 更新其他信息
    if 'organizationName' in data:
        if user.role == 'organization':
            organization = Organization.query.filter_by(user_id=user_id).first()
            if organization:
                organization.name = data['organizationName']
            else:
                organization = Organization(user_id=user_id, name=data['organizationName'])
                db.session.add(organization)
    
    if 'email' in data:
        user.email = data['email']
    if 'phone' in data:
        user.phone = data['phone']
    if 'bio' in data:
        user.bio = data['bio']
    if 'avatar' in data:
        user.avatar = data['avatar']
        
    try:
        db.session.commit()
        return jsonify({'msg': '个人信息更新成功'})
    except Exception as e:
        db.session.rollback()
        return jsonify({'error': '更新失败'}), 500

# 上传头像
@app.route('/api/upload', methods=['POST'])
@jwt_required()
def upload_avatar():
    file = request.files['file']
    filename = secure_filename(file.filename)
    file.save(os.path.join(app.config['UPLOAD_FOLDER'], filename))
    return jsonify({'url': f'/uploads/{filename}'})

# 注销账号
@app.route('/api/user/delete-account', methods=['POST'])
@jwt_required()
def delete_account():
    user_id = get_jwt_identity()
    user = User.query.get(user_id)
    db.session.delete(user)
    db.session.commit()
    return jsonify({'msg': '账号已删除'})

# 获取学习词汇
@app.route('/api/learner/words', methods=['GET'])
@jwt_required()
def get_learning_words():
    user_id = get_jwt_identity()
    print(f'获取学习词汇 - 用户ID: {user_id}')
    
    try:
        # 获取用户已学习的词汇ID
        learned_word_ids = db.session.query(WordLearningRecord.word_id).filter(
            WordLearningRecord.user_id == user_id,
            WordLearningRecord.is_correct == True,
            func.date(WordLearningRecord.created_at) == func.current_date()  # 只获取今天的记录
        ).all()
        learned_word_ids = [w[0] for w in learned_word_ids]
        
        # 获取用户答错的词汇ID
        wrong_word_ids = db.session.query(WordLearningRecord.word_id).filter(
            WordLearningRecord.user_id == user_id,
            WordLearningRecord.is_correct == False
        ).all()
        wrong_word_ids = [w[0] for w in wrong_word_ids]
        
        # 获取所有词汇
        all_words = CantoneseWord.query.all()
        
        # 获取或创建基础学习内容
        base_content = LearningContent.query.filter_by(title='基础粤语词汇学习').first()
        if not base_content:
            base_content = LearningContent(
                title='基础粤语词汇学习',
                description='学习基础粤语词汇，包括日常用语和基本对话',
                content='这是一个基础粤语词汇学习场景，包含多个常用词汇。',
                content_type='scene',
                duration=30,
                difficulty='beginner',
                points=10
            )
            db.session.add(base_content)
            db.session.commit()
        
        # 将词汇分为两类：未学习、答错
        unlearned_words = []
        wrong_words = []
        
        for word in all_words:
            word_data = {
                'id': word.id,
                'cantonese_word': word.cantonese_word,
                'mandarin_meaning': word.mandarin_meaning,
                'learning_content_id': base_content.id
            }
            
            if word.id in wrong_word_ids:
                wrong_words.append(word_data)
            elif word.id not in learned_word_ids:  # 只添加未学习的词汇
                unlearned_words.append(word_data)
        
        # 随机打乱两类词汇
        random.shuffle(unlearned_words)
        random.shuffle(wrong_words)
        
        # 合并词汇列表，优先返回答错的词汇
        result = wrong_words + unlearned_words
        
        return jsonify(result)
    except Exception as e:
        print(f'获取学习词汇失败: {str(e)}')
        return jsonify({'error': '获取学习词汇失败'}), 500

# 获取复习计划
@app.route('/api/learner/review-plan', methods=['GET'])
@jwt_required()
def get_review_plan():
    return jsonify([])

# 检查答案
@app.route('/api/learner/check-answer', methods=['POST'])
@jwt_required()
def check_answer():
    user_id = get_jwt_identity()
    print(f'检查答案 - 用户ID: {user_id}')
    
    data = request.get_json()
    word_id = data.get('word_id')
    is_correct = data.get('is_correct')
    
    if not word_id or is_correct is None:
        return jsonify({'error': '缺少必要参数'}), 400
    
    try:
        # 记录答题记录
        record = WordLearningRecord(
            user_id=user_id,
            word_id=word_id,
            is_correct=is_correct
        )
        db.session.add(record)
        db.session.commit()
        return jsonify({'message': '记录成功'})
    except Exception as e:
        db.session.rollback()
        print(f'记录答题失败: {str(e)}')
        return jsonify({'error': '记录失败'}), 500

# 提交学习记录
@app.route('/api/learning-record', methods=['POST'])
@jwt_required()
def create_learning_record():
    user_id = get_jwt_identity()
    print(f'创建学习记录 - 用户ID: {user_id}')
    
    data = request.get_json()
    content_id = data.get('content_id')
    real_duration = data.get('real_duration')
    
    if not content_id or real_duration is None:
        return jsonify({'error': '缺少必要参数'}), 400
    
    try:
        # 获取用户信息
        user = db.session.get(User, user_id)  # 使用新的 Session.get 方法
        if not user:
            return jsonify({'error': '用户不存在'}), 404
            
        # 获取学习内容
        content = db.session.get(LearningContent, content_id)  # 使用新的 Session.get 方法
        if not content:
            return jsonify({'error': '学习内容不存在'}), 404
            
        # 获取学习者信息
        learner = Learner.query.filter_by(user_id=user_id).first()
        if not learner:
            # 如果学习者信息不存在，创建一个新的学习者记录
            learner = Learner(user_id=user_id, level='beginner')
            db.session.add(learner)
            db.session.flush()  # 获取新创建的 learner_id
            
        # 创建学习记录
        record = LearningRecord(
            user_id=user_id,
            learner_id=learner.id,  # 使用学习者ID
            content_id=content_id,
            content_type=content.content_type,
            real_duration=real_duration,
            completed=True,
            progress=100
        )
        db.session.add(record)
        db.session.commit()
        return jsonify({'message': '记录成功'})
    except Exception as e:
        db.session.rollback()
        print(f'创建学习记录失败: {str(e)}')
        return jsonify({'error': str(e)}), 500

# 获取每周统计
@app.route('/api/learner/weekly-stats', methods=['GET'])
@jwt_required()
def get_weekly_stats():
    user_id = get_jwt_identity()
    print(f'获取周统计 - 用户ID: {user_id}')
    
    today = datetime.utcnow().date()
    week_ago = today - timedelta(days=6)
    print(f'统计日期范围: {week_ago} 到 {today}')
    
    daily_stats = []
    total_study_time = 0
    total_vocab = 0

    for i in range(7):
        day = week_ago + timedelta(days=i)
        # 统计当天学习时长（用real_duration字段）
        day_records = LearningRecord.query.filter(
            LearningRecord.user_id == user_id,
            func.date(LearningRecord.created_at) == day
        ).with_entities(func.sum(LearningRecord.real_duration)).scalar() or 0
        
        # 获取当天答错的词汇
        wrong_words = WordLearningRecord.query.filter(
            WordLearningRecord.user_id == user_id,
            func.date(WordLearningRecord.created_at) == day,
            WordLearningRecord.is_correct == False
        ).join(CantoneseWord).add_columns(
            CantoneseWord.id,
            CantoneseWord.cantonese_word,
            CantoneseWord.mandarin_meaning
        ).all()
        
        # 获取当天已答的词汇
        answered_words = WordLearningRecord.query.filter(
            WordLearningRecord.user_id == user_id,
            func.date(WordLearningRecord.created_at) == day
        ).join(CantoneseWord).add_columns(
            CantoneseWord.id,
            CantoneseWord.cantonese_word,
            CantoneseWord.mandarin_meaning
        ).all()
        
        # 统计当天掌握词汇数
        vocab_count = WordLearningRecord.query.filter(
            WordLearningRecord.user_id == user_id,
            func.date(WordLearningRecord.created_at) == day,
            WordLearningRecord.is_correct == True
        ).count()
        
        daily_stats.append({
            'date': day.strftime('%Y-%m-%d'),
            'studyTime': int(day_records // 60),  # 转为分钟
            'vocabularyCount': vocab_count,
            'wrongWords': [
                {
                    'id': word.id,
                    'cantonese_word': word.cantonese_word,
                    'mandarin_meaning': word.mandarin_meaning
                } for word in wrong_words
            ],
            'answeredWords': [
                {
                    'id': word.id,
                    'cantonese_word': word.cantonese_word,
                    'mandarin_meaning': word.mandarin_meaning
                } for word in answered_words
            ]
        })
        
        total_study_time += int(day_records)
        total_vocab += vocab_count
        print(f'日期 {day}: 学习时长 {day_records}秒, 掌握词汇 {vocab_count}个')

    # 统计本周所有答题的正确率
    total_answers = WordLearningRecord.query.filter(
        WordLearningRecord.user_id == user_id,
        func.date(WordLearningRecord.created_at) >= week_ago,
        func.date(WordLearningRecord.created_at) <= today
    ).count()
    correct_answers = WordLearningRecord.query.filter(
        WordLearningRecord.user_id == user_id,
        func.date(WordLearningRecord.created_at) >= week_ago,
        func.date(WordLearningRecord.created_at) <= today,
        WordLearningRecord.is_correct == True
    ).count()
    accuracy = round((correct_answers / total_answers) * 100, 1) if total_answers else 0
    print(f'本周总答题数: {total_answers}, 正确数: {correct_answers}, 正确率: {accuracy}%')

    result = {
        'studyTime': total_study_time // 60,  # 转为分钟
        'vocabularyCount': total_vocab,
        'accuracy': accuracy,
        'dailyStats': daily_stats
    }
    print(f'返回数据: {result}')
    return jsonify(result)

# 获取学习历史
@app.route('/api/learner/history', methods=['GET'])
@jwt_required()
def get_learning_history():
    return jsonify([])

# 发布帖子
@app.route('/api/posts', methods=['POST'])
@jwt_required()
def create_post():
    data = request.get_json()
    user_id = get_jwt_identity()
    post = Post(title=data['title'], content=data['content'], user_id=user_id, created_at=datetime.now())
    db.session.add(post)
    db.session.commit()
    return jsonify({'msg': '发布成功'})

# 获取评论
@app.route('/api/posts/<int:post_id>/comments', methods=['GET'])
@jwt_required(optional=True)
def get_comments(post_id):
    try:
        logger.debug(f'获取帖子 {post_id} 的评论')
        # 修改查询方式，使用 select_from 明确指定连接关系
        comments = db.session.query(Comment, User).\
            select_from(Comment).\
            join(User, Comment.user_id == User.id).\
            filter(Comment.post_id == post_id).\
            all()
        
        logger.debug(f'找到 {len(comments)} 条评论')
        
        result = [{
            'id': comment.id,
            'content': comment.content,
            'author': user.username,
            'created_at': comment.created_at.strftime('%Y-%m-%d %H:%M:%S')
        } for comment, user in comments]
        
        logger.debug(f'返回评论数据: {result}')
        return jsonify(result)
    except SQLAlchemyError as e:
        logger.error(f'数据库错误: {str(e)}')
        return jsonify({'error': '获取评论失败'}), 500
    except Exception as e:
        logger.error(f'获取评论时发生错误: {str(e)}')
        return jsonify({'error': '服务器内部错误'}), 500

# 发布评论
@app.route('/api/posts/<int:post_id>/comments', methods=['POST'])
@jwt_required()
def add_comment(post_id):
    try:
        data = request.get_json()
        if not data or 'content' not in data:
            logger.warning('评论内容为空')
            return jsonify({'error': '评论内容不能为空'}), 400
            
        user_id = get_jwt_identity()
        logger.debug(f'用户 {user_id} 正在评论帖子 {post_id}')
        
        # 检查帖子是否存在
        post = db.session.get(Post, post_id)  # 使用新的 Session.get 方法
        if not post:
            logger.warning(f'帖子 {post_id} 不存在')
            return jsonify({'error': '帖子不存在'}), 404
        
        # 获取用户信息
        user = db.session.get(User, user_id)  # 使用新的 Session.get 方法
        if not user:
            logger.warning(f'用户 {user_id} 不存在')
            return jsonify({'error': '用户不存在'}), 404
        
        # 创建评论
        comment = Comment()
        comment.post_id = post_id
        comment.content = data['content']
        comment.user_id = user_id
        comment.created_at = datetime.now()
        
        db.session.add(comment)
        db.session.commit()
        logger.debug(f'评论创建成功: {comment.id}')
        
        # 返回评论信息
        result = {
            'id': comment.id,
            'content': comment.content,
            'author': user.username,
            'created_at': comment.created_at.strftime('%Y-%m-%d %H:%M:%S')
        }
        logger.debug(f'返回评论数据: {result}')
        return jsonify(result)
        
    except SQLAlchemyError as e:
        db.session.rollback()
        logger.error(f'数据库错误: {str(e)}')
        return jsonify({'error': '评论发布失败'}), 500
    except Exception as e:
        logger.error(f'发布评论时发生错误: {str(e)}')
        return jsonify({'error': '服务器内部错误'}), 500

# 点赞帖子
@app.route('/api/posts/<int:post_id>/like', methods=['POST'])
@jwt_required()
def like_post(post_id):
    try:
        user_id = get_jwt_identity()
        
        # 检查帖子是否存在
        post = db.session.get(Post, post_id)
        if not post:
            return jsonify({'error': '帖子不存在'}), 404
        
        # 检查是否已经点赞
        existing_like = PostLike.query.filter_by(
            post_id=post_id,
            user_id=user_id
        ).first()
        
        if existing_like:
            # 取消点赞
            db.session.delete(existing_like)
            # 更新点赞数量
            post.likes = PostLike.query.filter_by(post_id=post_id).count()
            db.session.commit()
            return jsonify({
                'msg': '已取消点赞',
                'liked': False,
                'likes_count': post.likes
            })
        else:
            # 添加点赞
            like = PostLike(post_id=post_id, user_id=user_id)
            db.session.add(like)
            # 更新点赞数量
            post.likes = PostLike.query.filter_by(post_id=post_id).count()
            db.session.commit()
            return jsonify({
                'msg': '点赞成功',
                'liked': True,
                'likes_count': post.likes
            })
            
    except SQLAlchemyError as e:
        db.session.rollback()
        logger.error(f'数据库错误: {str(e)}')
        return jsonify({'error': '操作失败'}), 500
    except Exception as e:
        logger.error(f'点赞操作时发生错误: {str(e)}')
        return jsonify({'error': '服务器内部错误'}), 500

@app.route('/api/learner/profile', methods=['GET'])
@jwt_required()
def get_learner_profile():
    user_id = get_jwt_identity()
    print(f'[监测] 获取用户个人信息 - 用户ID: {user_id}')
    
    # 获取用户信息
    user = User.query.get(user_id)
    if not user:
        print('用户不存在')
        return jsonify({'error': '用户不存在'}), 404
        
    # 获取学习者信息
    learner = Learner.query.filter_by(user_id=user_id).first()
    if not learner:
        print('用户不是学习者')
        return jsonify({'error': '用户不是学习者'}), 400
        
    # 统计总学习时长（分钟）
    total_study_time = LearningRecord.query.filter(
        LearningRecord.learner_id == learner.id
    ).with_entities(
        func.sum(LearningRecord.real_duration)
    ).scalar() or 0
    
    # 统计掌握词汇数
    vocabulary_count = WordLearningRecord.query.filter(
        WordLearningRecord.user_id == user_id,
        WordLearningRecord.is_correct == True
    ).count()
    
    print(f'[监测] 用户统计 - 总学习时长: {total_study_time}秒, 掌握词汇: {vocabulary_count}个')
    
    return jsonify({
        'username': user.username,
        'avatar': user.avatar,
        'total_study_time': total_study_time // 60,  # 转为分钟
        'vocabulary_count': vocabulary_count
    })

# 删除帖子
@app.route('/api/posts/<int:post_id>', methods=['DELETE'])
@jwt_required()
def delete_post(post_id):
    try:
        current_user_id = get_jwt_identity()
        logger.debug(f'尝试删除帖子 {post_id}，当前用户ID: {current_user_id}')
        
        current_user = User.query.get(current_user_id)
        if not current_user:
            logger.error(f'用户不存在: {current_user_id}')
            return jsonify({'error': '用户不存在'}), 404
        
        # 获取要删除的帖子
        post = Post.query.get(post_id)
        if not post:
            logger.error(f'帖子不存在: {post_id}')
            return jsonify({'error': '帖子不存在'}), 404
            
        logger.debug(f'帖子作者ID: {post.user_id}, 当前用户角色: {current_user.role}')
        
        # 检查权限：只有帖子作者或管理员可以删除
        if current_user.role != 'admin' and post.user_id != current_user_id:
            logger.warning(f'权限不足: 用户 {current_user_id} 尝试删除帖子 {post_id}')
            return jsonify({'error': '没有权限删除此帖子'}), 403
            
        try:
            # 先删除关联的点赞记录
            PostLike.query.filter_by(post_id=post_id).delete()
            logger.debug(f'已删除帖子 {post_id} 的点赞记录')
            
            # 删除关联的评论
            Comment.query.filter_by(post_id=post_id).delete()
            logger.debug(f'已删除帖子 {post_id} 的评论')
            
            # 最后删除帖子
            db.session.delete(post)
            db.session.commit()
            logger.info(f'帖子 {post_id} 已成功删除')
            
            return jsonify({'msg': '帖子已删除'})
            
        except SQLAlchemyError as e:
            db.session.rollback()
            logger.error(f'删除帖子时发生数据库错误: {str(e)}')
            return jsonify({'error': '删除帖子失败'}), 500
            
    except Exception as e:
        logger.error(f'删除帖子时发生错误: {str(e)}')
        return jsonify({'error': '服务器内部错误'}), 500

# 获取用户列表（仅管理员可用）
@app.route('/api/admin/users', methods=['GET'])
@jwt_required()
def get_users():
    user_id = get_jwt_identity()
    current_user = User.query.get(user_id)
    
    # 检查是否是管理员
    if not current_user or current_user.role != 'admin':
        return jsonify({'error': '权限不足'}), 403
        
    try:
        # 获取所有用户，按角色分组
        learners = User.query.filter_by(role='learner').all()
        organizations = User.query.filter_by(role='organization').all()
        
        # 格式化返回数据
        learner_list = [{
            'id': user.id,
            'username': user.username,
            'created_at': user.created_at.strftime('%Y-%m-%d %H:%M:%S')
        } for user in learners]
        
        organization_list = [{
            'id': user.id,
            'username': user.username,
            'organization_name': user.organization.name if user.organization else None,
            'created_at': user.created_at.strftime('%Y-%m-%d %H:%M:%S')
        } for user in organizations]
        
        return jsonify({
            'learners': learner_list,
            'organizations': organization_list
        })
    except Exception as e:
        logger.error(f'获取用户列表失败: {str(e)}')
        return jsonify({'error': '获取用户列表失败'}), 500

# 注销其他用户账号（仅管理员可用）
@app.route('/api/admin/users/<int:target_user_id>', methods=['DELETE'])
@jwt_required()
def delete_user(target_user_id):
    user_id = get_jwt_identity()
    current_user = User.query.get(user_id)
    
    # 检查是否是管理员
    if not current_user or current_user.role != 'admin':
        return jsonify({'error': '权限不足'}), 403
        
    # 不能删除自己
    if target_user_id == user_id:
        return jsonify({'error': '不能删除自己的账号'}), 400
        
    try:
        # 获取目标用户
        target_user = User.query.get(target_user_id)
        if not target_user:
            return jsonify({'error': '用户不存在'}), 404
            
        # 删除用户（级联删除会同时删除关联的组织者/学习者信息）
        db.session.delete(target_user)
        db.session.commit()
        
        return jsonify({'msg': '用户已成功注销'})
    except Exception as e:
        db.session.rollback()
        logger.error(f'注销用户失败: {str(e)}')
        return jsonify({'error': '注销用户失败'}), 500

# 获取所有词语列表（管理员可用）
@app.route('/api/admin/words', methods=['GET'])
@jwt_required()
def get_words():
    user_id = get_jwt_identity()
    current_user = User.query.get(user_id)
    
    # 检查是否是管理员
    if not current_user or current_user.role != 'admin':
        return jsonify({'error': '权限不足'}), 403
        
    try:
        # 获取所有词语，按创建时间倒序排列
        words = CantoneseWord.query.order_by(CantoneseWord.created_at.desc()).all()
        
        # 格式化返回数据
        word_list = [{
            'id': word.id,
            'cantonese_word': word.cantonese_word,
            'mandarin_meaning': word.mandarin_meaning,
            'difficulty': word.difficulty,
            'created_at': word.created_at.strftime('%Y-%m-%d %H:%M:%S')
        } for word in words]
        
        return jsonify(word_list)
    except Exception as e:
        logger.error(f'获取词语列表失败: {str(e)}')
        return jsonify({'error': '获取词语列表失败'}), 500

# 添加新词语（管理员可用）
@app.route('/api/admin/words', methods=['POST'])
@jwt_required()
def add_word():
    user_id = get_jwt_identity()
    current_user = User.query.get(user_id)
    
    # 检查是否是管理员
    if not current_user or current_user.role != 'admin':
        return jsonify({'error': '权限不足'}), 403
        
    try:
        data = request.get_json()
        
        # 验证必填字段
        required_fields = ['cantonese_word', 'mandarin_meaning', 'difficulty']
        for field in required_fields:
            if not data.get(field):
                return jsonify({'error': f'缺少必填字段: {field}'}), 400
        
        # 检查词语是否已存在
        existing_word = CantoneseWord.query.filter_by(cantonese_word=data['cantonese_word']).first()
        if existing_word:
            return jsonify({'error': '该粤语词语已存在'}), 400
        
        # 创建新词语
        new_word = CantoneseWord(
            cantonese_word=data['cantonese_word'],
            mandarin_meaning=data['mandarin_meaning'],
            difficulty=data['difficulty']
        )
        
        db.session.add(new_word)
        db.session.commit()
        
        return jsonify({
            'msg': '词语添加成功',
            'word': {
                'id': new_word.id,
                'cantonese_word': new_word.cantonese_word,
                'mandarin_meaning': new_word.mandarin_meaning,
                'difficulty': new_word.difficulty,
                'created_at': new_word.created_at.strftime('%Y-%m-%d %H:%M:%S')
            }
        })
    except Exception as e:
        db.session.rollback()
        logger.error(f'添加词语失败: {str(e)}')
        return jsonify({'error': '添加词语失败'}), 500

# 更新词语（管理员可用）
@app.route('/api/admin/words/<int:word_id>', methods=['PUT'])
@jwt_required()
def update_word(word_id):
    user_id = get_jwt_identity()
    current_user = User.query.get(user_id)
    
    # 检查是否是管理员
    if not current_user or current_user.role != 'admin':
        return jsonify({'error': '权限不足'}), 403
        
    try:
        word = CantoneseWord.query.get(word_id)
        if not word:
            return jsonify({'error': '词语不存在'}), 404
            
        data = request.get_json()
        
        # 如果要更新粤语词语，检查是否与其他词语重复
        if 'cantonese_word' in data and data['cantonese_word'] != word.cantonese_word:
            existing_word = CantoneseWord.query.filter_by(cantonese_word=data['cantonese_word']).first()
            if existing_word:
                return jsonify({'error': '该粤语词语已存在'}), 400
        
        # 更新字段
        if 'cantonese_word' in data:
            word.cantonese_word = data['cantonese_word']
        if 'mandarin_meaning' in data:
            word.mandarin_meaning = data['mandarin_meaning']
        if 'difficulty' in data:
            word.difficulty = data['difficulty']
            
        db.session.commit()
        
        return jsonify({
            'msg': '词语更新成功',
            'word': {
                'id': word.id,
                'cantonese_word': word.cantonese_word,
                'mandarin_meaning': word.mandarin_meaning,
                'difficulty': word.difficulty,
                'created_at': word.created_at.strftime('%Y-%m-%d %H:%M:%S')
            }
        })
    except Exception as e:
        db.session.rollback()
        logger.error(f'更新词语失败: {str(e)}')
        return jsonify({'error': '更新词语失败'}), 500

# 删除词语（管理员可用）
@app.route('/api/admin/words/<int:word_id>', methods=['DELETE'])
@jwt_required()
def delete_word(word_id):
    user_id = get_jwt_identity()
    current_user = User.query.get(user_id)
    
    # 检查是否是管理员
    if not current_user or current_user.role != 'admin':
        return jsonify({'error': '权限不足'}), 403
        
    try:
        word = CantoneseWord.query.get(word_id)
        if not word:
            return jsonify({'error': '词语不存在'}), 404
            
        # 删除关联的学习记录
        WordLearningRecord.query.filter_by(word_id=word_id).delete()
        
        # 删除关联的使用记录
        DialectUsageRecord.query.filter_by(word_id=word_id).delete()
        
        # 最后删除词语
        db.session.delete(word)
        db.session.commit()
        
        return jsonify({'msg': '词语删除成功'})
    except Exception as e:
        db.session.rollback()
        logger.error(f'删除词语失败: {str(e)}')
        return jsonify({'error': '删除词语失败'}), 500

# 错误处理
@app.errorhandler(500)
def handle_500_error(e):
    logger.error(f'服务器错误: {str(e)}')
    return jsonify({'error': '服务器内部错误'}), 500

@app.errorhandler(404)
def handle_404_error(e):
    logger.warning(f'资源未找到: {str(e)}')
    return jsonify({'error': '资源未找到'}), 404

@app.errorhandler(400)
def handle_400_error(e):
    logger.warning(f'请求错误: {str(e)}')
    return jsonify({'error': '请求参数错误'}), 400

if __name__ == '__main__':
    # 确保上传目录存在
    os.makedirs(UPLOAD_FOLDER, exist_ok=True)
    
    # 初始化数据库
    with app.app_context():
        init_db()
    
    app.run(debug=True)
