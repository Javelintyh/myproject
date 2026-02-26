<template>
  <div class="consumer-home">
    <!-- 顶部品牌区域 -->
    <div class="brand-section">
      <div class="brand-content">
        <div class="logo-area">
          <div class="logo-icon">🍖</div>
          <h1 class="brand-title">肉类食品溯源平台</h1>
          <p class="brand-subtitle">让每一块肉都可追溯</p>
        </div>
        
        <!-- 三端切换 -->
        <div class="switch-tabs">
          <div 
            class="tab-item"
            @click="switchToCirculation"
          >
            <span class="tab-icon">🏭</span>
            流通节点
          </div>
          <div 
            class="tab-item active"
            @click="switchToConsumer"
          >
            <span class="tab-icon">👤</span>
            消费者
          </div>
          <div 
            class="tab-item"
            @click="switchToAdmin"
          >
            <span class="tab-icon">⚙️</span>
            管理员
          </div>
        </div>
      </div>
      
      <!-- 波浪装饰 -->
      <div class="wave-decoration"></div>
    </div>
    
    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 功能介绍 -->
      <div class="feature-section">
        <h2 class="section-title">产品溯源查询</h2>
        <p class="section-desc">输入溯源码，查看完整的产品信息链</p>
      </div>
      
      <!-- 输入查询区域 -->
      <div class="input-section">
        <div class="input-container">
          <el-form @submit.prevent="handleQuery">
            <el-form-item>
              <el-input
                v-model="traceabilityCode"
                placeholder="请输入溯源标识码"
                size="large"
                clearable
                class="trace-input"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-button 
                type="primary" 
                size="large"
                @click="handleQuery"
                :loading="queryLoading"
                class="query-btn"
              >
                <el-icon v-if="!queryLoading"><Search /></el-icon>
                {{ queryLoading ? '查询中...' : '开始溯源' }}
              </el-button>
            </el-form-item>
          </el-form>
          
          <!-- 示例溯源码 -->
          <div class="example-code">
            <div class="example-title">示例溯源码：</div>
            <div class="example-item" @click="fillExampleCode('SRC001')">
              <code>SRC001</code>
              <span class="fill-tip">点击填入</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 溯源流程说明 -->
      <div class="process-section">
        <h3 class="process-title">溯源流程</h3>
        <div class="process-steps">
          <div class="step-item">
            <div class="step-icon">🌾</div>
            <div class="step-name">养殖</div>
          </div>
          <div class="step-arrow">→</div>
          <div class="step-item">
            <div class="step-icon">🔪</div>
            <div class="step-name">屠宰</div>
          </div>
          <div class="step-arrow">→</div>
          <div class="step-item">
            <div class="step-icon">📦</div>
            <div class="step-name">批发</div>
          </div>
          <div class="step-arrow">→</div>
          <div class="step-item">
            <div class="step-icon">🏪</div>
            <div class="step-name">零售</div>
          </div>
          <div class="step-arrow">→</div>
          <div class="step-item highlight">
            <div class="step-icon">👤</div>
            <div class="step-name">消费者</div>
          </div>
        </div>
      </div>
      
      <!-- 特点说明 -->
      <div class="features-grid">
        <div class="feature-card">
          <div class="feature-icon">✅</div>
          <div class="feature-title">全程可追溯</div>
          <div class="feature-desc">从养殖到零售，每个环节都有记录</div>
        </div>
        <div class="feature-card">
          <div class="feature-icon">🔒</div>
          <div class="feature-title">信息安全</div>
          <div class="feature-desc">数据加密存储，确保信息真实可靠</div>
        </div>
        <div class="feature-card">
          <div class="feature-icon">⚡</div>
          <div class="feature-title">快速查询</div>
          <div class="feature-desc">扫码即查，一秒获取完整溯源信息</div>
        </div>
      </div>
    </div>
    
    <!-- 底部装饰 -->
    <div class="footer-section">
      <p>© 2025 肉类食品溯源平台 · 食品安全从源头开始</p>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { consumerAPI } from '@/api/consumer'

export default {
  name: 'ConsumerHome',
  components: {
    Search
  },
  setup() {
    const router = useRouter()
    const traceabilityCode = ref('')
    const queryLoading = ref(false)
    
    
    const handleQuery = async () => {
      if (!traceabilityCode.value.trim()) {
        ElMessage.warning('请输入溯源标识码')
        return
      }
      
      queryLoading.value = true
      try {
        const code = traceabilityCode.value.trim()
        const resp = await consumerAPI.getTraceabilityInfo(code)
        if (resp && (resp.code === 200 || resp.code === 0)) {
          router.push(`/consumer/traceability/${code}`)
        } else {
          ElMessage.error((resp && resp.message) || '未找到溯源信息')
        }
      } catch (e) {
        ElMessage.error('查询失败，请检查溯源码是否正确')
      } finally {
        queryLoading.value = false
      }
    }
    
    const fillExampleCode = (code) => {
      traceabilityCode.value = code
      ElMessage.success('已填入示例溯源码')
    }
    
    const switchToCirculation = () => {
      router.push('/circulation/login')
    }
    
    const switchToConsumer = () => {
      router.push('/consumer/home')
    }
    
    const switchToAdmin = () => {
      router.push('/admin/login')
    }
    
    return {
      traceabilityCode,
      queryLoading,
      handleQuery,
      fillExampleCode,
      switchToCirculation,
      switchToConsumer,
      switchToAdmin
    }
  }
}
</script>

<style scoped>
.consumer-home {
  min-height: 100vh;
  background: #f5f7fa;
}

/* 品牌区域 */
.brand-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px 20px 60px;
  text-align: center;
  position: relative;
  color: white;
}

.brand-content {
  position: relative;
  z-index: 2;
  max-width: 1200px;
  margin: 0 auto;
}

.logo-area {
  margin-bottom: 30px;
}

.logo-icon {
  font-size: 64px;
  margin-bottom: 15px;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.brand-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 10px 0;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.brand-subtitle {
  font-size: 16px;
  opacity: 0.95;
  margin: 0;
  font-weight: 300;
  letter-spacing: 2px;
}

.switch-tabs {
  display: inline-flex;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 12px;
  padding: 6px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.tab-item {
  padding: 10px 20px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.9);
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 6px;
}

.tab-icon {
  font-size: 16px;
}

.tab-item:hover {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.tab-item.active {
  background: white;
  color: #667eea;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.wave-decoration {
  position: absolute;
  bottom: -1px;
  left: 0;
  width: 100%;
  height: 60px;
  background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1200 120" preserveAspectRatio="none"><path d="M321.39,56.44c58-10.79,114.16-30.13,172-41.86,82.39-16.72,168.19-17.73,250.45-.39C823.78,31,906.67,72,985.66,92.83c70.05,18.48,146.53,26.09,214.34,3V0H0V27.35A600.21,600.21,0,0,0,321.39,56.44Z" fill="%23f5f7fa"></path></svg>') no-repeat center bottom;
  background-size: cover;
}

/* 主要内容 */
.main-content {
  max-width: 800px;
  margin: 0 auto;
  padding: 40px 20px;
}

.feature-section {
  text-align: center;
  margin-bottom: 40px;
}

.section-title {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin: 0 0 10px 0;
}

.section-desc {
  font-size: 15px;
  color: #666;
  margin: 0;
}


/* 输入区域 */
.input-section {
  margin-bottom: 40px;
}

.input-container {
  background: white;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
  border: 1px solid #f0f0f0;
}

.trace-input {
  font-size: 16px;
  margin-bottom: 20px;
}

.trace-input :deep(.el-input__inner) {
  height: 60px;
  font-size: 16px;
  border-radius: 15px;
  border: 2px solid #e0e0e0;
  transition: all 0.3s;
  padding: 0 20px;
}

.trace-input :deep(.el-input__inner:focus) {
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.15);
  transform: translateY(-2px);
}

.query-btn {
  width: 100%;
  height: 60px;
  font-size: 18px;
  font-weight: 600;
  border-radius: 15px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  transition: all 0.3s;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.query-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 25px rgba(102, 126, 234, 0.4);
}

.example-code {
  margin-top: 30px;
  padding-top: 25px;
  border-top: 2px solid #f0f0f0;
}

.example-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
  font-weight: 500;
}

.example-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px 20px;
  background: #f8f9fa;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 10px;
  border: 1px solid #e9ecef;
}

.example-item:hover {
  background: #e9ecef;
  transform: translateX(6px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.example-item code {
  font-family: 'Courier New', monospace;
  color: #667eea;
  font-weight: 600;
  font-size: 14px;
}

.fill-tip {
  font-size: 12px;
  color: #999;
}

/* 流程说明 */
.process-section {
  background: white;
  border-radius: 20px;
  padding: 30px;
  margin-bottom: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.process-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0 0 25px 0;
  text-align: center;
}

.process-steps {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 10px;
}

.step-item {
  text-align: center;
  transition: all 0.3s;
}

.step-item:hover {
  transform: translateY(-4px);
}

.step-item.highlight {
  transform: scale(1.1);
}

.step-icon {
  font-size: 32px;
  margin-bottom: 8px;
  filter: grayscale(30%);
}

.step-item.highlight .step-icon {
  filter: none;
}

.step-name {
  font-size: 13px;
  color: #666;
  font-weight: 500;
}

.step-item.highlight .step-name {
  color: #667eea;
  font-weight: 600;
}

.step-arrow {
  color: #ccc;
  font-size: 20px;
  font-weight: 600;
}

/* 特点网格 */
.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.feature-card {
  background: white;
  border-radius: 16px;
  padding: 25px;
  text-align: center;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.15);
}

.feature-icon {
  font-size: 40px;
  margin-bottom: 15px;
}

.feature-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.feature-desc {
  font-size: 13px;
  color: #999;
  line-height: 1.6;
}

/* 底部 */
.footer-section {
  text-align: center;
  padding: 30px 20px;
  color: #999;
  font-size: 13px;
  background: white;
  border-top: 1px solid #f0f0f0;
}

/* 响应式 */
@media (max-width: 768px) {
  .brand-title {
    font-size: 24px;
  }
  
  .logo-icon {
    font-size: 48px;
  }
  
  .tab-item {
    padding: 8px 12px;
    font-size: 12px;
  }
  
  .tab-icon {
    font-size: 14px;
  }
  
  .process-steps {
    flex-direction: column;
    gap: 15px;
  }
  
  .step-arrow {
    transform: rotate(90deg);
  }
  
  .features-grid {
    grid-template-columns: 1fr;
  }
}
</style>
