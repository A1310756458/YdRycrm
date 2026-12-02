import request from '@/config/axios'

/** 列配置项 */
export interface ColumnItemVO {
  prop: string
  visible: boolean
  order: number
}

/** 配置生效来源 */
export type ColumnConfigMode = 'global' | 'personal' | 'default'

/** 列配置响应 */
export interface ColumnConfigRespVO {
  pageKey: string
  columns: ColumnItemVO[] | null
  /** global-全局配置；personal-个人配置；default-系统默认 */
  mode?: ColumnConfigMode
  /** 当前用户是否采用管理员全局配置 */
  useGlobal?: boolean
  /** 是否存在管理员全局配置 */
  hasGlobal?: boolean
  /** 当前用户是否保存过个人配置 */
  hasPersonal?: boolean
  /** 当前用户是否可以编辑全局配置（管理员） */
  globalEditable?: boolean
}

/** 保存列配置请求 */
export interface ColumnConfigSaveReqVO {
  pageKey: string
  columns: ColumnItemVO[]
}

/** 保存当前用户个人列配置 */
export const saveColumnConfig = async (data: ColumnConfigSaveReqVO) => {
  return await request.post({ url: '/crm/column-config/save', data })
}

/** 保存管理员全局列配置 */
export const saveGlobalColumnConfig = async (data: ColumnConfigSaveReqVO) => {
  return await request.post({ url: '/crm/column-config/global/save', data })
}

/** 获取列配置（含全局/个人模式信息） */
export const getColumnConfig = async (pageKey: string) => {
  return await request.get({ url: '/crm/column-config/get', params: { pageKey } })
}

/** 切换当前用户是否采用全局配置 */
export const setColumnConfigMode = async (pageKey: string, useGlobal: boolean) => {
  const url = `/crm/column-config/mode?pageKey=${encodeURIComponent(pageKey)}&useGlobal=${useGlobal}`
  return await request.post({ url })
}

/** 重置当前用户个人列配置 */
export const resetColumnConfig = async (pageKey: string) => {
  return await request.delete({ url: '/crm/column-config/reset', params: { pageKey } })
}

/** 重置管理员全局列配置 */
export const resetGlobalColumnConfig = async (pageKey: string) => {
  return await request.delete({ url: '/crm/column-config/global/reset', params: { pageKey } })
}
