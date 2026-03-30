import request from '@/utils/request'

export function getCurrentMetrics() {
  return request({
    url: '/monitor/current',
    method: 'get'
  })
}

export function getHistoryMetrics(hours = 24) {
  return request({
    url: '/monitor/history',
    method: 'get',
    params: { hours }
  })
}
