import request from '@/utils/request'

export function getIdcList(params) {
  return request({
    url: '/idc/info/list',
    method: 'get',
    params
  })
}

export function getIdcInfo(id) {
  return request({
    url: `/idc/info/${id}`,
    method: 'get'
  })
}

export function addIdc(data) {
  return request({
    url: '/idc/info',
    method: 'post',
    data
  })
}

export function updateIdc(data) {
  return request({
    url: '/idc/info',
    method: 'put',
    data
  })
}

export function deleteIdc(ids) {
  return request({
    url: `/idc/info/${ids.join(',')}`,
    method: 'delete'
  })
}

export function searchIdc(keyword) {
  return request({
    url: '/idc/info/search',
    method: 'get',
    params: { keyword }
  })
}

export function updateReliabilityScore(id, score) {
  return request({
    url: `/idc/info/score/${id}/${score}`,
    method: 'put'
  })
}
