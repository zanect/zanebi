import store from '@/store'

let tokenSeq = 0
const pendingTokens = {}

const syncLoadingMap = () => {
  const map = {}
  Object.keys(pendingTokens).forEach(key => {
    if (pendingTokens[key].size > 0) {
      map[key] = pendingTokens[key].size
    }
  })
  store.commit('request/SET_LOADING_MAP', map)
}

export const tryShowLoading = identification => {
  if (!identification) return null
  const token = ++tokenSeq
  if (!pendingTokens[identification]) {
    pendingTokens[identification] = new Set()
  }
  pendingTokens[identification].add(token)
  syncLoadingMap()
  return token
}

export const tryHideLoading = (identification, token) => {
  if (!identification || !token || !pendingTokens[identification]) return
  pendingTokens[identification].delete(token)
  if (pendingTokens[identification].size === 0) {
    delete pendingTokens[identification]
  }
  syncLoadingMap()
}

/**
 * 说明
 * 要在view中加loading只需要两个步骤
 * 1.在vue页面文件中加 v-loading="$store.getters.loadingMap[$store.getters.currentPath]"
 *     例如：views/system/user/index.vue
 * 2.在需要loading的api中添加config {loading: true}
 *     例如：api/system/user.js中userLists方法 需要配置loading: true
 * 针对整个view页面，需要局部loading请在对应页面中自己添加
 */
