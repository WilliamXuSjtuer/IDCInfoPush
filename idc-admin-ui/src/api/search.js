import request from '@/utils/request'

export function search(params) {
  return request({
    url: '/search',
    method: 'post',
    data: params
  })
}

export function advancedSearch(params) {
  return request({
    url: '/search/advanced',
    method: 'post',
    data: params
  })
}

export function getSuggestions(prefix, limit = 10) {
  return request({
    url: '/search/suggest',
    method: 'get',
    params: { prefix, limit }
  })
}

export function getHotKeywords(limit = 10) {
  return request({
    url: '/search/hot',
    method: 'get',
    params: { limit }
  })
}

export function getSearchHistory(limit = 10) {
  return request({
    url: '/search/history',
    method: 'get',
    params: { limit }
  })
}

export function multiSourceSearch(keyword) {
  return request({
    url: '/search/multi-source',
    method: 'get',
    params: { keyword }
  })
}
