import request from '@/utils/request'

export function getUserList(params) {
  return request({
    url: '/system/user/list',
    method: 'get',
    params
  })
}

export function getUser(id) {
  return request({
    url: `/system/user/${id}`,
    method: 'get'
  })
}

export function createUser(data) {
  return request({
    url: '/system/user',
    method: 'post',
    data
  })
}

export function updateUser(data) {
  return request({
    url: '/system/user',
    method: 'put',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/system/user/${id}`,
    method: 'delete'
  })
}

export function batchDeleteUsers(ids) {
  return request({
    url: '/system/user/batch',
    method: 'delete',
    data: ids
  })
}

export function resetPassword(id, newPassword) {
  return request({
    url: `/system/user/resetPassword/${id}`,
    method: 'put',
    params: { newPassword }
  })
}

export function updateUserStatus(id, status) {
  return request({
    url: `/system/user/status/${id}`,
    method: 'put',
    params: { status }
  })
}

export function getUsersByDept(deptId) {
  return request({
    url: `/system/user/dept/${deptId}`,
    method: 'get'
  })
}

export function updateUserProfile(data) {
  return request({
    url: '/system/user/profile',
    method: 'put',
    data
  })
}

export function updatePassword(data) {
  return request({
    url: '/system/user/password',
    method: 'put',
    data
  })
}
