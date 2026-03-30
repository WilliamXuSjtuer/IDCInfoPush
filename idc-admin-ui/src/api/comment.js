import request from '@/utils/request'

export function getCommentList(idcId) {
  return request({
    url: `/idc/comment/list/${idcId}`,
    method: 'get'
  })
}

export function addComment(idcId, content) {
  return request({
    url: `/idc/comment/${idcId}`,
    method: 'post',
    data: content,
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

export function deleteComment(id) {
  return request({
    url: `/idc/comment/${id}`,
    method: 'delete'
  })
}

export function likeComment(id) {
  return request({
    url: `/idc/comment/like/${id}`,
    method: 'post'
  })
}
