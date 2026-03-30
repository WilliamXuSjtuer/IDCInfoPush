import request from '@/utils/request'

export function createBackup() {
  return request({
    url: '/idc/maintenance/backup',
    method: 'post'
  })
}

export function getBackupList() {
  return request({
    url: '/idc/maintenance/backups',
    method: 'get'
  })
}

export function restoreBackup(fileName) {
  return request({
    url: `/idc/maintenance/restore/${fileName}`,
    method: 'post'
  })
}

export function deleteBackup(fileName) {
  return request({
    url: `/idc/maintenance/backup/${fileName}`,
    method: 'delete'
  })
}

export function detectSimilarIdc(threshold) {
  return request({
    url: '/idc/maintenance/similar',
    method: 'get',
    params: { threshold }
  })
}

export function compareIdcInfo(sourceId, targetId) {
  return request({
    url: '/idc/maintenance/compare',
    method: 'get',
    params: { sourceId, targetId }
  })
}

export function mergeIdcInfo(data) {
  return request({
    url: '/idc/maintenance/merge',
    method: 'post',
    data
  })
}

export function detectConflicts() {
  return request({
    url: '/idc/maintenance/conflicts/detect',
    method: 'post'
  })
}

export function getConflictList(status) {
  return request({
    url: '/idc/maintenance/conflicts',
    method: 'get',
    params: { status }
  })
}

export function resolveConflict(conflictId, resolution) {
  return request({
    url: `/idc/maintenance/conflict/${conflictId}/resolve`,
    method: 'post',
    params: { resolution }
  })
}

export function calculateSimilarity(text1, text2) {
  return request({
    url: '/idc/maintenance/similarity',
    method: 'get',
    params: { text1, text2 }
  })
}
