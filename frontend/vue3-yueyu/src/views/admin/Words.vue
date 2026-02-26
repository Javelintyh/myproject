<template>
  <div class="words-container">
    <h2>词语管理</h2>
    
    <el-card class="words-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span>词语列表</span>
            <el-input
              v-model="searchQuery"
              placeholder="搜索词语..."
              style="width: 200px; margin-left: 20px;"
              clearable
              @input="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>
          <div class="header-actions">
            <el-button 
              type="danger" 
              :disabled="!selectedWords.length"
              @click="handleBatchDelete"
            >
              批量删除
            </el-button>
            <el-button type="primary" @click="handleAdd">添加词语</el-button>
            <el-button @click="refreshWords">刷新</el-button>
          </div>
        </div>
      </template>
      
      <el-table 
        :data="filteredWords" 
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="cantonese_word" label="粤语词语" />
        <el-table-column prop="mandarin_meaning" label="普通话释义" />
        <el-table-column prop="difficulty" label="难度">
          <template #default="{ row }">
            <el-tag :type="getDifficultyType(row.difficulty)">
              {{ getDifficultyLabel(row.difficulty) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button 
              type="primary" 
              size="small" 
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button 
              type="danger" 
              size="small" 
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 添加/编辑词语对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑词语' : '添加词语'"
      width="500px"
    >
      <el-form 
        :model="wordForm" 
        :rules="rules"
        ref="wordFormRef"
        label-width="100px"
      >
        <el-form-item label="粤语词语" prop="cantonese_word">
          <el-input 
            v-model="wordForm.cantonese_word"
            @input="checkWordExists"
            :class="{ 'is-duplicate': isDuplicate }"
          />
          <div v-if="isDuplicate" class="duplicate-warning">
            该词语已存在
          </div>
        </el-form-item>
        
        <el-form-item label="普通话释义" prop="mandarin_meaning">
          <el-input v-model="wordForm.mandarin_meaning" />
        </el-form-item>
        
        <el-form-item label="难度" prop="difficulty">
          <el-select v-model="wordForm.difficulty" style="width: 100%">
            <el-option label="简单" value="easy" />
            <el-option label="中等" value="medium" />
            <el-option label="困难" value="hard" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button 
            type="primary" 
            @click="handleSave"
            :disabled="isDuplicate"
          >
            保存
          </el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 删除确认对话框 -->
    <el-dialog
      v-model="deleteDialogVisible"
      title="删除词语"
      width="30%"
    >
      <span>确定要删除这个词语吗？此操作不可恢复。</span>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="deleteDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmDelete">确认删除</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 批量删除确认对话框 -->
    <el-dialog
      v-model="batchDeleteDialogVisible"
      title="批量删除词语"
      width="30%"
    >
      <span>确定要删除选中的 {{ selectedWords.length }} 个词语吗？此操作不可恢复。</span>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="batchDeleteDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmBatchDelete">确认删除</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import axios from 'axios'

const words = ref([])
const dialogVisible = ref(false)
const deleteDialogVisible = ref(false)
const isEditing = ref(false)
const wordFormRef = ref(null)
const currentWord = ref(null)
const searchQuery = ref('')
const isDuplicate = ref(false)
const selectedWords = ref([])
const batchDeleteDialogVisible = ref(false)

// 表单数据
const wordForm = reactive({
  cantonese_word: '',
  mandarin_meaning: '',
  difficulty: 'medium'
})

// 添加 authHeaders 计算属性
const authToken = computed(() => {
  return localStorage.getItem('access_token')
})

const authHeaders = computed(() => {
  return {
    'Authorization': `Bearer ${authToken.value}`
  }
})

// 过滤后的词语列表
const filteredWords = computed(() => {
  if (!searchQuery.value) return words.value
  
  const query = searchQuery.value.toLowerCase()
  return words.value.filter(word => 
    word.cantonese_word.toLowerCase().includes(query) ||
    word.mandarin_meaning.toLowerCase().includes(query)
  )
})

// 表单验证规则
const rules = {
  cantonese_word: [
    { required: true, message: '请输入粤语词语', trigger: 'blur' }
  ],
  mandarin_meaning: [
    { required: true, message: '请输入普通话释义', trigger: 'blur' }
  ],
  difficulty: [
    { required: true, message: '请选择难度', trigger: 'change' }
  ]
}

// 获取词语列表
const fetchWords = async () => {
  try {
    const response = await axios.get('/api/admin/words')
    words.value = response.data
  } catch (error) {
    console.error('获取词语列表失败:', error)
    ElMessage.error(error.response?.data?.error || '获取词语列表失败')
  }
}

// 刷新词语列表
const refreshWords = () => {
  fetchWords()
  searchQuery.value = '' // 清空搜索
}

// 处理搜索
const handleSearch = () => {
  // 搜索逻辑已通过计算属性实现
}

// 检查词语是否存在
const checkWordExists = async () => {
  if (!wordForm.cantonese_word) {
    isDuplicate.value = false
    return
  }
  
  // 如果是编辑模式且词语没有改变，则不检查
  if (isEditing.value && wordForm.cantonese_word === currentWord.value?.cantonese_word) {
    isDuplicate.value = false
    return
  }
  
  // 检查当前词语列表中是否已存在该词语
  isDuplicate.value = words.value.some(word => 
    word.cantonese_word === wordForm.cantonese_word
  )
}

// 获取难度标签
const getDifficultyLabel = (difficulty) => {
  const labels = {
    easy: '简单',
    medium: '中等',
    hard: '困难'
  }
  return labels[difficulty] || difficulty
}

// 获取难度标签类型
const getDifficultyType = (difficulty) => {
  const types = {
    easy: 'success',
    medium: 'warning',
    hard: 'danger'
  }
  return types[difficulty] || ''
}

// 处理添加词语
const handleAdd = () => {
  isEditing.value = false
  wordForm.cantonese_word = ''
  wordForm.mandarin_meaning = ''
  wordForm.difficulty = 'medium'
  isDuplicate.value = false
  dialogVisible.value = true
}

// 处理编辑词语
const handleEdit = (word) => {
  isEditing.value = true
  currentWord.value = word
  wordForm.cantonese_word = word.cantonese_word
  wordForm.mandarin_meaning = word.mandarin_meaning
  wordForm.difficulty = word.difficulty
  isDuplicate.value = false
  dialogVisible.value = true
}

// 处理删除词语
const handleDelete = (word) => {
  currentWord.value = word
  deleteDialogVisible.value = true
}

// 保存词语
const handleSave = async () => {
  if (!wordFormRef.value) return
  
  await wordFormRef.value.validate(async (valid) => {
    if (valid && !isDuplicate.value) {
      try {
        if (isEditing.value) {
          // 更新词语
          const response = await axios.put(`/api/admin/words/${currentWord.value.id}`, wordForm)
          ElMessage.success('词语更新成功')
        } else {
          // 添加词语
          const response = await axios.post('/api/admin/words', wordForm)
          ElMessage.success('词语添加成功')
        }
        
        dialogVisible.value = false
        await fetchWords()
      } catch (error) {
        console.error('保存词语失败:', error)
        if (error.response?.data?.error === '该粤语词语已存在') {
          isDuplicate.value = true
        }
        ElMessage.error(error.response?.data?.error || '保存失败')
      }
    }
  })
}

// 确认删除词语
const confirmDelete = async () => {
  if (!currentWord.value) return
  
  try {
    await axios.delete(`/api/admin/words/${currentWord.value.id}`)
    ElMessage.success('词语删除成功')
    deleteDialogVisible.value = false
    await fetchWords()
  } catch (error) {
    console.error('删除词语失败:', error)
    ElMessage.error(error.response?.data?.error || '删除失败')
  }
}

// 添加新的方法
const handleSelectionChange = (selection) => {
  selectedWords.value = selection
}

const handleBatchDelete = () => {
  if (selectedWords.value.length === 0) {
    ElMessage.warning('请先选择要删除的词语')
    return
  }
  batchDeleteDialogVisible.value = true
}

const confirmBatchDelete = async () => {
  try {
    // 获取所有选中词语的ID
    const wordIds = selectedWords.value.map(word => word.id)
    
    // 发送批量删除请求
    await Promise.all(wordIds.map(id => 
      axios.delete(`/api/admin/words/${id}`, {
        headers: authHeaders.value
      })
    ))
    
    ElMessage.success(`成功删除 ${wordIds.length} 个词语`)
    batchDeleteDialogVisible.value = false
    selectedWords.value = [] // 清空选择
    await fetchWords() // 刷新列表
  } catch (error) {
    console.error('批量删除失败:', error)
    ElMessage.error(error.response?.data?.error || '批量删除失败')
  }
}

onMounted(() => {
  fetchWords()
})
</script>

<style scoped>
.words-container {
  padding: 20px;
}

h2 {
  margin-bottom: 20px;
  color: #303133;
}

.words-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.duplicate-warning {
  color: #f56c6c;
  font-size: 12px;
  margin-top: 5px;
}

.is-duplicate {
  border-color: #f56c6c;
}

.is-duplicate:focus {
  border-color: #f56c6c;
  box-shadow: 0 0 0 2px rgba(245, 108, 108, 0.2);
}

.el-button.is-disabled {
  cursor: not-allowed;
}
</style> 