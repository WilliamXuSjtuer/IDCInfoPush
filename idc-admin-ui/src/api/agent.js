import request from '@/utils/request'

export function createSearchTask(keyword) {
  return request({
    url: '/agent/search',
    method: 'post',
    data: keyword,
    headers: { 'Content-Type': 'application/json' }
  })
}

export function getTaskById(id) {
  return request({
    url: `/agent/search/task/${id}`,
    method: 'get'
  })
}

export function getTaskList() {
  return request({
    url: '/agent/search/tasks',
    method: 'get'
  })
}

export function executeTask(id) {
  return request({
    url: `/agent/search/task/${id}/execute`,
    method: 'post'
  })
}

export function cancelTask(id) {
  return request({
    url: `/agent/search/task/${id}/cancel`,
    method: 'post'
  })
}

export function parseIntent(keyword) {
  return request({
    url: '/agent/search/intent',
    method: 'get',
    params: { keyword }
  })
}
