import request from '@/utils/request'

export function getTagList() {
  return request({
    url: '/idc/tag/list',
    method: 'get'
  })
}

export function getTagInfo(id) {
  return request({
    url: `/idc/tag/${id}`,
    method: 'get'
  })
}

export function addTag(data) {
  return request({
    url: '/idc/tag',
    method: 'post',
    data
  })
}

export function updateTag(data) {
  return request({
    url: '/idc/tag',
    method: 'put',
    data
  })
}

export function deleteTag(ids) {
  return request({
    url: `/idc/tag/${ids.join(',')}`,
    method: 'delete'
  })
}
