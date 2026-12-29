const state = {
  loadingMap: {}
}

const mutations = {

  SET_LOADING_MAP: (state, value) => {
    state.loadingMap = value
  }
}

export default {
  namespaced: true,
  state,
  mutations
}
