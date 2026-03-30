import request from '@/utils/request'

export function getNotificationList() {
  return request({
    url: '/idc/notification/list',
    method: 'get'
  })
}

export function getUnreadCount() {
  return request({
    url: '/idc/notification/unread-count',
    method: 'get'
  })
}

export function markAsRead(id) {
  return request({
    url: `/idc/notification/read/${id}`,
    method: 'put'
  })
}

export function markAllAsRead() {
  return request({
    url: '/idc/notification/read-all',
    method: 'put'
  })
}

export function deleteNotification(id) {
  return request({
    url: `/idc/notification/${id}`,
    method: 'delete'
  })
}

export function batchDeleteNotification(ids) {
  return request({
    url: '/idc/notification/batch',
    method: 'delete',
    data: ids
  })
}

export function getNotificationConfig() {
  return request({
    url: '/idc/notification/config',
    method: 'get'
  })
}

export function updateNotificationConfig(data) {
  return request({
    url: '/idc/notification/config',
    method: 'post',
    data
  })
}

export function deleteNotificationConfig(id) {
  return request({
    url: `/idc/notification/config/${id}`,
    method: 'delete'
  })
}

export function getSubscriptionList() {
  return request({
    url: '/idc/notification/subscription/list',
    method: 'get'
  })
}

export function checkSubscription(idcId) {
  return request({
    url: `/idc/notification/subscription/check/${idcId}`,
    method: 'get'
  })
}

export function subscribeIdc(idcId, notificationType = 1) {
  return request({
    url: `/idc/notification/subscribe/${idcId}`,
    method: 'post',
    data: { notificationType }
  })
}

export function unsubscribeIdc(idcId) {
  return request({
    url: `/idc/notification/subscribe/${idcId}`,
    method: 'delete'
  })
}
