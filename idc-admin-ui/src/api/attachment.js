import request from '@/utils/request'

export function getAttachmentList(params) {
  return request({
    url: '/idc/attachment/list',
    method: 'get',
    params
  })
}

export function uploadAttachment(file, idcId, description) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('idcId', idcId)
  formData.append('description', description || '')
  return request({
    url: '/idc/attachment/upload',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function downloadAttachment(id) {
  return request({
    url: `/idc/attachment/download/${id}`,
    method: 'get',
    responseType: 'blob'
  })
}

export function deleteAttachment(id) {
  return request({
    url: `/idc/attachment/${id}`,
    method: 'delete'
  })
}

export function parseAttachment(id) {
  return request({
    url: `/idc/attachment/parse/${id}`,
    method: 'post'
  })
}
