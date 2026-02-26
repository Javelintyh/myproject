"""merge heads

Revision ID: 95c0342906ce
Revises: add_content_fields, update_comment_model
Create Date: 2025-06-15 14:33:52.671606

"""
from alembic import op
import sqlalchemy as sa


# revision identifiers, used by Alembic.
revision = '95c0342906ce'
down_revision = ('add_content_fields', 'update_comment_model')
branch_labels = None
depends_on = None


def upgrade():
    pass


def downgrade():
    pass
