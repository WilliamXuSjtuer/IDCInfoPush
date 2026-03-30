import request from '@/utils/request'

export function getRoleList(params) {
  return request({
    url: '/system/role/list',
    method: 'get',
    params
  })
}

export function getAllRoles() {
  return request({
    url: '/system/role/all',
    method: 'get'
  })
}

export function getRole(id) {
  return request({
    url: `/system/role/${id}`,
    method: 'get'
  })
}

export function createRole(data) {
  return request({
    url: '/system/role',
    method: 'post',
    data
  })
}

export function updateRole(data) {
  return request({
    url: '/system/role',
    method: 'put',
    data
  })
}

export function deleteRole(id) {
  return request({
    url: `/system/role/${id}`,
    method: 'delete'
  })
}

export function batchDeleteRoles(ids) {
  return request({
    url: '/system/role/batch',
    method: 'delete',
    data: ids
  })
}

export function getRoleMenus(roleId) {
  return request({
    url: `/system/role/menus/${roleId}`,
    method: 'get'
  })
}

export function assignMenus(roleId, menuIds) {
  return request({
    url: `/system/role/menus/${roleId}`,
    method: 'put',
    data: menuIds
  })
}
