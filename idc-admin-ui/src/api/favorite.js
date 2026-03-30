import request from '@/utils/request'

export function checkFavorite(idcId, type) {
  return request({
    url: `/idc/favorite/check/${idcId}`,
    method: 'get',
    params: { type }
  })
}

export function addFavorite(idcId, type) {
  return request({
    url: `/idc/favorite/${idcId}`,
    method: 'post',
    params: { type }
  })
}

export function removeFavorite(idcId, type) {
  return request({
    url: `/idc/favorite/${idcId}`,
    method: 'delete',
    params: { type }
  })
}

export function getFavoriteList(type) {
  return request({
    url: '/idc/favorite/list',
    method: 'get',
    params: { type }
  })
}

export function getFavoriteCount(idcId, type) {
  return request({
    url: `/idc/favorite/count/${idcId}`,
    method: 'get',
    params: { type }
  })
}

export function toggleFavorite(idcId, type, isFavorited) {
  if (isFavorited) {
    return removeFavorite(idcId, type)
  } else {
    return addFavorite(idcId, type)
  }
}
