<template>
  <div class="community-container">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="post-list">
          <template #header>
            <div class="card-header">
              <span>社区讨论</span>
              <el-button type="primary" @click="showPostDialog = true">
                发布帖子
              </el-button>
            </div>
          </template>
          
          <div v-if="posts.length > 0">
            <div v-for="post in posts" :key="post.id" class="post-item">
              <h3>{{ post.title }}</h3>
              <p class="post-meta">
                作者：{{ post.author }} | 
                发布时间：{{ post.created_at }} | 
                评论：{{ post.comments_count }}
              </p>
              <p class="post-content">{{ post.content }}</p>
              <div class="post-actions">
                <el-button link @click="showComments(post.id)">
                  <el-icon><ChatDotRound /></el-icon>
                  评论
                </el-button>
                <el-button link @click="likePost(post)">
                  <el-icon :class="{ 'is-liked': post.is_liked }"><Star /></el-icon>
                  点赞 ({{ post.likes }})
                </el-button>
                <el-button 
                  v-if="canDeletePost(post)"
                  link 
                  type="danger" 
                  @click="confirmDeletePost(post)"
                >
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </div>
              
              <div v-if="post.showComments" class="comments-section">
                <div v-for="comment in post.comments" :key="comment.id" class="comment-item">
                  <p class="comment-meta">
                    <strong>{{ comment.author }}</strong> | {{ comment.created_at }}
                  </p>
                  <p class="comment-content">{{ comment.content }}</p>
                </div>
                
                <div class="comment-form">
                  <el-input
                    v-model="post.newComment"
                    type="textarea"
                    :rows="2"
                    placeholder="写下你的评论..."
                  />
                  <el-button
                    type="primary"
                    size="small"
                    @click="addComment(post.id)"
                    :disabled="!post.newComment?.trim()"
                    style="margin-top: 10px"
                  >
                    发表评论
                  </el-button>
                </div>
              </div>
            </div>
          </div>
          
          <el-empty v-else description="暂无帖子" />
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="hot-topics">
          <template #header>
            <div class="card-header">
              <span>热门话题</span>
            </div>
          </template>
          
          <div class="topic-list">
            <div v-for="topic in hotTopics" :key="topic.id" class="topic-item">
              <span class="topic-title">{{ topic.title }}</span>
              <span class="topic-count">{{ topic.count }}人参与</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 发布帖子对话框 -->
    <el-dialog
      v-model="showPostDialog"
      title="发布帖子"
      width="50%"
    >
      <el-form :model="newPost" :rules="postRules" ref="postFormRef">
        <el-form-item label="标题" prop="title">
          <el-input v-model="newPost.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="newPost.content"
            type="textarea"
            :rows="6"
            placeholder="请输入内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showPostDialog = false">取消</el-button>
          <el-button type="primary" @click="submitPost" :loading="submitting">
            发布
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatDotRound, Star, Delete } from '@element-plus/icons-vue'
import axios from 'axios'

const posts = ref([])
const hotTopics = ref([])
const showPostDialog = ref(false)
const submitting = ref(false)
const postFormRef = ref(null)

const newPost = ref({
  title: '',
  content: ''
})

const postRules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 3, max: 50, message: '长度在 3 到 50 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' },
    { min: 10, message: '内容不能少于10个字符', trigger: 'blur' }
  ]
}

const fetchPosts = async () => {
  try {
    const response = await axios.get('http://localhost:5000/api/posts', {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('access_token')}`
      }
    })
    posts.value = response.data
  } catch (error) {
    ElMessage.error('获取帖子列表失败')
  }
}

const showComments = async (postId) => {
  try {
    console.log('开始获取评论，帖子ID:', postId)
    const post = posts.value.find(p => p.id === postId)
    if (!post) {
      console.warn('未找到帖子:', postId)
      return
    }
    
    // 切换显示状态
    post.showComments = !post.showComments
    console.log('评论显示状态:', post.showComments)
    
    // 如果显示评论且还没有加载过评论
    if (post.showComments && (!post.comments || post.comments.length === 0)) {
      console.log('加载评论数据...')
      const response = await axios.get(`/api/posts/${postId}/comments`, {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('access_token')}`
        }
      })
      console.log('获取到的评论数据:', response.data)
      post.comments = Array.isArray(response.data) ? response.data : []
    }
  } catch (error) {
    console.error('获取评论失败:', error)
    if (error.response) {
      console.error('错误响应:', error.response.data)
    }
    ElMessage.error(error.response?.data?.error || '获取评论失败')
  }
}

const likePost = async (post) => {
  try {
    const response = await axios.post(`/api/posts/${post.id}/like`, {}, {
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('access_token')}`
      }
    })
    post.likes = response.data.likes_count
    post.is_liked = response.data.liked
    ElMessage.success(response.data.msg)
    await fetchPosts()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const addComment = async (postId) => {
  const post = posts.value.find(p => p.id === postId)
  if (!post) {
    console.warn('未找到帖子:', postId)
    return
  }
  
  if (!post.newComment?.trim()) {
    console.warn('评论内容为空')
    ElMessage.warning('评论内容不能为空')
    return
  }

  try {
    console.log('提交评论，帖子ID:', postId, '内容:', post.newComment)
    const response = await axios.post(
      `http://localhost:5000/api/posts/${postId}/comments`,
      { content: post.newComment },
      {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('access_token')}`
        }
      }
    )
    console.log('评论提交成功:', response.data)
    
    // 确保 comments 是一个数组
    if (!Array.isArray(post.comments)) {
      post.comments = []
    }
    
    // 添加新评论
    post.comments.push(response.data)
    post.newComment = ''  // 清空评论输入框
    
    ElMessage.success('评论成功')
  } catch (error) {
    console.error('发表评论失败:', error)
    if (error.response) {
      console.error('错误响应:', error.response.data)
    }
    ElMessage.error(error.response?.data?.error || '发表评论失败')
  }
}

const submitPost = async () => {
  if (!postFormRef.value) return
  
  await postFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        await axios.post('http://localhost:5000/api/posts', newPost.value, {
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('access_token')}`
          }
        })
        
        ElMessage.success('发布成功')
        showPostDialog.value = false
        newPost.value = { title: '', content: '' }
        await fetchPosts()
      } catch (error) {
        ElMessage.error('发布失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

// 检查是否可以删除帖子
const canDeletePost = (post) => {
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  console.log('当前用户信息:', userInfo)
  console.log('帖子信息:', post)
  
  // 如果是管理员或者帖子作者，则可以删除
  return userInfo.role === 'admin' || post.user_id === userInfo.id
}

// 确认删除帖子
const confirmDeletePost = (post) => {
  ElMessageBox.confirm(
    '确定要删除这个帖子吗？此操作不可恢复。',
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      console.log('开始删除帖子:', post.id)
      const response = await axios.delete(`http://localhost:5000/api/posts/${post.id}`, {
        headers: {
          'Authorization': `Bearer ${localStorage.getItem('access_token')}`
        }
      })
      console.log('删除帖子响应:', response.data)
      ElMessage.success('帖子已删除')
      await fetchPosts() // 重新获取帖子列表
    } catch (error) {
      console.error('删除帖子失败:', error)
      if (error.response) {
        console.error('错误响应:', error.response.data)
        ElMessage.error(error.response.data.error || '删除失败')
      } else {
        ElMessage.error('删除失败，请稍后重试')
      }
    }
  }).catch(() => {
    // 用户取消删除
    console.log('用户取消删除帖子')
  })
}

onMounted(() => {
  fetchPosts()
  
  // 模拟热门话题数据
  hotTopics.value = [
    { id: 1, title: '粤语发音技巧分享', count: 128 },
    { id: 2, title: '日常粤语对话练习', count: 96 },
    { id: 3, title: '粤语文化趣谈', count: 85 },
    { id: 4, title: '粤语学习心得交流', count: 76 },
    { id: 5, title: '粤语歌曲推荐', count: 64 }
  ]
})
</script>

<style scoped>
.community-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.post-item {
  padding: 20px 0;
  border-bottom: 1px solid #eee;
}

.post-item:last-child {
  border-bottom: none;
}

.post-meta {
  color: #999;
  font-size: 14px;
  margin: 10px 0;
}

.post-content {
  margin: 15px 0;
  line-height: 1.6;
}

.post-actions {
  display: flex;
  gap: 20px;
}

.comments-section {
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.comment-item {
  margin: 10px 0;
  padding: 10px;
  border-bottom: 1px solid #eee;
}

.comment-meta {
  color: #666;
  font-size: 0.9em;
  margin-bottom: 5px;
}

.comment-content {
  margin: 0;
  line-height: 1.5;
}

.comment-form {
  margin-top: 15px;
  padding: 10px;
  background: #f9f9f9;
  border-radius: 4px;
}

.topic-list {
  padding: 10px 0;
}

.topic-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}

.topic-item:last-child {
  border-bottom: none;
}

.topic-title {
  color: #333;
}

.topic-count {
  color: #999;
  font-size: 12px;
}

.el-icon.is-liked {
  color: #ff9900;
}
</style> 