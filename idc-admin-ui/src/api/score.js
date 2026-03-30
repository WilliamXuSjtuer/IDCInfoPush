import request from '@/utils/request'

export function getScoreDetail(idcId) {
  return request({
    url: `/idc/score/${idcId}`,
    method: 'get'
  })
}

export function submitFeedback(idcId, data) {
  return request({
    url: '/idc/score/feedback',
    method: 'post',
    data
  })
}
