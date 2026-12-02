import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getColumnConfig,
  saveColumnConfig,
  saveGlobalColumnConfig,
  setColumnConfigMode,
  resetColumnConfig,
  resetGlobalColumnConfig,
  type ColumnItemVO,
  type ColumnConfigMode
} from '@/api/crm/columnConfig'

/**
 * 列配置定义：每个列表页需要声明自己的默认列
 */
export interface ColumnDef {
  prop: string
  label: string
  width?: string | number
  fixed?: string
  align?: string
  [key: string]: any // 允许携带列的其他属性，供 el-table-column 透传
}

/**
 * CRM 列表列配置 composable
 *
 * 支持两级配置：
 * - 管理员：保存/重置全局配置，所有未自定义的用户默认使用；
 * - 普通用户：可使用全局配置，也可保存自己的个人配置覆盖全局配置。
 *
 * @param pageKey 页面唯一标识，如 crm_customer
 * @param defaultColumns 该页面默认列定义
 */
export function useColumnConfig(pageKey: string, defaultColumns: ColumnDef[]) {
  // 内部维护的完整列（含顺序与显隐），按 defaultColumns 初始化
  const defaultColumnsWithMeta = () =>
    defaultColumns.map((c, i) => ({ ...c, visible: true, order: i }))

  const columns = ref<ColumnDef[]>(defaultColumnsWithMeta())
  const dialogVisible = ref(false)
  const loading = ref(false)

  // 全局/个人模式状态
  const useGlobal = ref(true)
  const globalEditable = ref(false)
  const hasGlobal = ref(false)
  const hasPersonal = ref(false)
  const mode = ref<ColumnConfigMode>('default')

  /** 按 order 排序后的可见列 */
  const visibleColumns = computed(() =>
    [...columns.value]
      .sort((a, b) => (a.order ?? 0) - (b.order ?? 0))
      .filter(c => c.visible)
  )

  /** 用服务端配置覆盖默认列；没有配置时使用默认列 */
  const applyServerColumns = (saved: ColumnItemVO[] | null | undefined) => {
    if (!saved?.length) {
      columns.value = defaultColumnsWithMeta()
      return
    }
    columns.value = saved
      .map((s, i) => {
        const def = defaultColumns.find(c => c.prop === s.prop)
        return def ? { ...def, visible: s.visible, order: s.order ?? i } : null
      })
      .filter(Boolean) as ColumnDef[]
    // 补上服务端配置里没有的新增列（版本升级后可能出现）
    defaultColumns.forEach(def => {
      if (!columns.value.some(c => c.prop === def.prop)) {
        columns.value.push({ ...def, visible: true, order: columns.value.length })
      }
    })
  }

  /** 从服务端加载实际生效的配置 */
  const loadConfig = async () => {
    loading.value = true
    try {
      const data = await getColumnConfig(pageKey)
      useGlobal.value = data?.useGlobal ?? true
      globalEditable.value = data?.globalEditable ?? false
      hasGlobal.value = data?.hasGlobal ?? false
      hasPersonal.value = data?.hasPersonal ?? false
      mode.value = data?.mode ?? 'default'
      applyServerColumns(data?.columns)
    } catch (e) {
      // 加载失败不阻断页面，静默使用默认配置
      console.warn('[useColumnConfig] 加载列配置失败，使用默认配置', e)
      columns.value = defaultColumnsWithMeta()
    } finally {
      loading.value = false
    }
  }

  /** 保存配置：管理员保存全局，普通用户保存个人 */
  const saveConfig = async (newColumns: ColumnDef[]) => {
    try {
      const payload = {
        pageKey,
        columns: newColumns.map((c, i) => ({
          prop: c.prop,
          visible: c.visible !== false,
          order: i
        }))
      }
      if (globalEditable.value) {
        await saveGlobalColumnConfig(payload)
        hasGlobal.value = true
        useGlobal.value = true
        mode.value = 'global'
        ElMessage.success('全局列配置已保存')
      } else {
        await saveColumnConfig(payload)
        hasPersonal.value = true
        useGlobal.value = false
        mode.value = 'personal'
        ElMessage.success('个人列配置已保存')
      }
      columns.value = newColumns.map((c, i) => ({ ...c, order: i }))
      return true
    } catch (e) {
      ElMessage.error('列配置保存失败')
      return false
    }
  }

  /** 切换普通用户是否采用全局配置 */
  const changeUseGlobal = async (value: boolean) => {
    if (globalEditable.value) {
      return true
    }
    try {
      if (value) {
        // 采用全局：服务端只需切换个人配置标记
        await setColumnConfigMode(pageKey, true)
        useGlobal.value = true
        await loadConfig()
      } else if (hasPersonal.value) {
        // 已有个人配置：切回个人配置
        await setColumnConfigMode(pageKey, false)
        useGlobal.value = false
        mode.value = 'personal'
        await loadConfig()
      } else {
        // 还没有个人配置：先以当前列为基础进入编辑态，保存时再落库
        useGlobal.value = false
        mode.value = 'personal'
      }
      return true
    } catch (e) {
      ElMessage.error('切换配置模式失败')
      return false
    }
  }

  /** 重置：管理员重置全局，普通用户重置个人 */
  const resetConfig = async () => {
    try {
      if (globalEditable.value) {
        await resetGlobalColumnConfig(pageKey)
        hasGlobal.value = false
        mode.value = 'default'
        columns.value = defaultColumnsWithMeta()
        ElMessage.success('全局列配置已恢复默认')
      } else {
        await resetColumnConfig(pageKey)
        hasPersonal.value = false
        useGlobal.value = true
        await loadConfig()
        ElMessage.success('已恢复使用全局/默认列配置')
      }
      return true
    } catch (e) {
      ElMessage.error('重置失败')
      return false
    }
  }

  const openConfig = () => {
    dialogVisible.value = true
  }

  // 初始化时加载配置
  loadConfig()

  return {
    columns,
    visibleColumns,
    dialogVisible,
    loading,
    useGlobal,
    globalEditable,
    hasGlobal,
    hasPersonal,
    mode,
    openConfig,
    saveConfig,
    changeUseGlobal,
    resetConfig,
    loadConfig
  }
}
