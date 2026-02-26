// 批号状态统一配置
export const BATCH_STATE_CONFIG = {
  // 状态值定义
  DRAFT: 0,        // 草稿
  PENDING: 1,      // 待确认
  CONFIRMED: 2,    // 已确认
  
  // 状态文本映射（详细版，用于编辑页面）
  STATE_TEXT_DETAILED: {
    0: '草稿（可编辑）',
    1: '待确认（已提交）',
    2: '已确认（可流转）'
  },
  
  // 状态文本映射（简洁版，用于管理页面）
  STATE_TEXT_SIMPLE: {
    0: '草稿',
    1: '待确认',
    2: '已确认'
  },
  
  // 状态标签类型映射
  STATE_TAG_TYPE: {
    0: 'info',     // 草稿 - 蓝色
    1: 'warning',  // 待确认 - 橙色
    2: 'success'   // 已确认 - 绿色
  },
  
  // 状态操作映射
  STATE_ACTIONS: {
    0: {
      next: 1,
      nextText: '提交审核',
      nextType: 'warning'
    },
    1: {
      next: 2,
      nextText: '确认通过',
      nextType: 'success'
    },
    2: {
      // 已确认状态没有下一步操作
    }
  }
}

// 获取状态文本（简洁版，用于管理页面）
export function getStateText(state) {
  return BATCH_STATE_CONFIG.STATE_TEXT_SIMPLE[state] || '未知'
}

// 获取状态文本（详细版，用于编辑页面）
export function getStateTextDetailed(state) {
  return BATCH_STATE_CONFIG.STATE_TEXT_DETAILED[state] || '未知'
}

// 获取状态标签类型
export function getStateTagType(state) {
  return BATCH_STATE_CONFIG.STATE_TAG_TYPE[state] || 'default'
}

// 获取状态的下一个操作
export function getStateNextAction(state) {
  return BATCH_STATE_CONFIG.STATE_ACTIONS[state] || null
}

// 检查状态是否可以执行某个操作
export function canExecuteAction(currentState, targetState) {
  const action = BATCH_STATE_CONFIG.STATE_ACTIONS[currentState]
  return action && action.next === targetState
}
