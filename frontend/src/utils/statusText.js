export const inventoryStatusText = {
  AVAILABLE: '可借閱',
  BORROWED: '出借中',
  PROCESSING: '整理中',
  LOST: '遺失',
  DAMAGED: '損毀',
  DISCARDED: '廢棄'
}

export const borrowingStatusText = {
  BORROWING: '借閱中',
  RETURNED: '已歸還'
}

export function statusClass(status) {
  return String(status || '').toLowerCase()
}
