import request from '@/utils/request'

export function searchAppTemplate(data) {
  return request({
    url: '/appTemplate/find',
    method: 'post',
    loading: true,
    hideMsg: true,
    data
  })
}
