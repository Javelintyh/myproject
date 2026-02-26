import api from './index'

// 消费者端API
export const consumerAPI = {
  // 根据溯源码查询溯源信息
  getTraceabilityInfo(sourceId) {
    return api.get('/trace', { params: { sid: sourceId } })
  }
}

