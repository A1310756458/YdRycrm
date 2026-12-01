import request from '@/config/axios'

/** 列配置项 */
export interface ColumnItemVO {
  prop: string
  visible: boolean
  order: number
}

/** 列配置响应 */
export interface ColumnConfigRespVO {
  pageKey: string
  columns: ColumnItemVO[]
}

/** 保存列配置请求 */
export interface ColumnConfigSaveReqVO {
  pageKey: string
  columns: ColumnItemVO[]
}

/** 保存列配置 */
export const saveColumnConfig = async (data: ColumnConfigSaveReqVO) => {
  return await request.post({ url: '/crm/column-config/save', data })
}

/** 获取列配置（无配置时返回 undefined） */
export const getColumnConfig = async (pageKey: string) => {
  return await request.get({ url: '/crm/column-config/get', params: { pageKey } })
}

/** 重置列配置 */
export const resetColumnConfig = async (pageKey: string) => {
  return await request.delete({ url: '/crm/column-config/reset', params: { pageKey } })
}
