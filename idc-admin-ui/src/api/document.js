import request from '@/utils/request'

export function getDocumentList(params) {
  return request({
    url: '/system/document/list',
    method: 'get',
    params
  })
}

export function getDocumentInfo(id) {
  return request({
    url: `/system/document/${id}`,
    method: 'get'
  })
}

export function addDocument(data) {
  return request({
    url: '/system/document',
    method: 'post',
    data
  })
}

export function updateDocument(data) {
  return request({
    url: '/system/document',
    method: 'put',
    data
  })
}

export function deleteDocument(ids) {
  return request({
    url: `/system/document/${ids.join(',')}`,
    method: 'delete'
  })
}

export function getManualList() {
  return request({
    url: '/system/document/manual',
    method: 'get'
  })
}

export function getApiDocList() {
  return request({
    url: '/system/document/api-doc',
    method: 'get'
  })
}
