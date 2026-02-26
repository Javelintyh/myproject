from app import app, db
from models import User, Organization, CantoneseWord, DialectUsageRecord, LearningFeedback
from datetime import datetime, timedelta
import random

def init_test_data():
    with app.app_context():
        # 清空现有数据
        DialectUsageRecord.query.delete()
        LearningFeedback.query.delete()
        CantoneseWord.query.delete()
        
        # 创建测试用户
        test_user = User.query.filter_by(username='study').first()
        if not test_user:
            test_user = User(
                username='study',
                password='123456',
                role='learner'
            )
            db.session.add(test_user)
            db.session.commit()
        
        # 创建测试词语
        test_words = [
            ('你好', '你好'),
            ('多谢', '谢谢'),
            ('唔该', '请'),
            ('早晨', '早上好'),
            ('晚安', '晚安'),
            ('再见', '再见'),
            ('食饭', '吃饭'),
            ('饮茶', '喝茶'),
            ('行街', '逛街'),
            ('睇戏', '看电影')
        ]
        
        words = []
        for cantonese, mandarin in test_words:
            word = CantoneseWord(
                cantonese_word=cantonese,
                mandarin_meaning=mandarin,
                difficulty=random.choice(['初级', '中级', '高级'])
            )
            db.session.add(word)
            words.append(word)
        db.session.commit()
        
        # 创建方言使用记录
        contexts = ['日常对话', '学习场景', '工作场合', '社交活动', '家庭生活']
        for i in range(50):  # 创建50条使用记录
            record = DialectUsageRecord(
                user_id=test_user.id,
                word_id=random.choice(words).id,
                context=random.choice(contexts),
                created_at=datetime.utcnow() - timedelta(days=random.randint(0, 30))
            )
            db.session.add(record)
        
        # 创建学习反馈
        content_types = ['word', 'scene', 'post']
        difficulties = ['easy', 'medium', 'hard']
        for i in range(30):  # 创建30条反馈
            feedback = LearningFeedback(
                user_id=test_user.id,
                content_type=random.choice(content_types),
                content_id=random.randint(1, 10),
                rating=random.randint(1, 5),
                difficulty=random.choice(difficulties),
                comment=f'测试反馈 {i+1}',
                created_at=datetime.utcnow() - timedelta(days=random.randint(0, 30))
            )
            db.session.add(feedback)
        
        db.session.commit()
        print('测试数据初始化完成！')

if __name__ == '__main__':
    init_test_data() 