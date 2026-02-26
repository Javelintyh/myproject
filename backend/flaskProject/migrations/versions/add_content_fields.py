"""add content and content_type fields to learning_contents

Revision ID: add_content_fields
Revises: 93776818b42e
Create Date: 2024-03-19 10:00:00.000000

"""
from alembic import op
import sqlalchemy as sa


# revision identifiers, used by Alembic.
revision = 'add_content_fields'
down_revision = '93776818b42e'
branch_labels = None
depends_on = None


def upgrade():
    # 添加 content 和 content_type 字段
    op.add_column('learning_contents', sa.Column('content', sa.Text(), nullable=True))
    op.add_column('learning_contents', sa.Column('content_type', sa.String(20), nullable=True))
    
    # 更新现有记录，设置默认值
    op.execute("UPDATE learning_contents SET content_type = 'scene' WHERE content_type IS NULL")
    
    # 将字段设置为非空
    op.alter_column('learning_contents', 'content', nullable=False)
    op.alter_column('learning_contents', 'content_type', nullable=False)


def downgrade():
    # 删除添加的字段
    op.drop_column('learning_contents', 'content_type')
    op.drop_column('learning_contents', 'content') 