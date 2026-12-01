import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getColumnConfig,
  saveColumnConfig,
  resetColumnConfig,
  type ColumnItemVO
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
 * 用法：
 * const { visibleColumns, openConfig, dialogVisible } = useColumnConfig('crm_customer', defaultColumns)
 * 模板里：
 *   <el-button @click="openConfig">列配置</el-button>
 *   <el-table-column v-for="col in visibleColumns" :key="col.prop" v-bind="col" />
 *   <ColumnConfigDialog v-model="dialogVisible" :columns="columns" @save="saveConfig" @reset="resetConfig" />
 *
 * @param pageKey 页面唯一标识，如 crm_customer
 * @param defaultColumns 该页面默认列定义
 */
export function useColumnConfig(pageKey: string, defaultColumns: ColumnDef[]) {
  // 内部维护的完整列（含顺序与显隐），按 defaultColumns 初始化
  const columns = ref<ColumnDef[]>(defaultColumns.map((c, i) => ({ ...c, visible: true, order: i })))
  const dialogVisible = ref(false)
  const loading = ref(false)

  /** 按 order 排序后的可见列 */
  const visibleColumns = computed(() =>
    [...columns.value]
      .sort((a, b) => (a.order ?? 0) - (b.order ?? 0))
      .filter(c => c.visible)
  )

  /** 从服务端加载配置，没有配置则使用默认值 */
  const loadConfig = async () => {
    loading.value = true
    try {
      const data = await getColumnConfig(pageKey)
      if (data?.columns?.length) {
        // 用服务端配置覆盖默认值：按服务端顺序排列，并应用显隐
        const saved = data.columns as ColumnItemVO[]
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
    } catch (e) {
      // 加载失败不阻断页面，静默使用默认配置
      console.warn('[useColumnConfig] 加载列配置失败，使用默认配置', e)
    } finally {
      loading.value = false
    }
  }

  /** 保存配置到服务端 */
  const saveConfig = async (newColumns: ColumnDef[]) => {
    try {
      await saveColumnConfig({
        pageKey,
        columns: newColumns.map((c, i) => ({
          prop: c.prop,
          visible: c.visible !== false,
          order: i
        }))
      })
      columns.value = newColumns.map((c, i) => ({ ...c, order: i }))
      ElMessage.success('列配置已保存')
      return true
    } catch (e) {
      ElMessage.error('列配置保存失败')
      return false
    }
  }

  /** 重置为默认配置 */
  const resetConfig = async () => {
    try {
      await resetColumnConfig(pageKey)
      columns.value = defaultColumns.map((c, i) => ({ ...c, visible: true, order: i }))
      ElMessage.success('已恢复默认列配置')
      return true
    } catch (e) {
      ElMessage.error('重置失败')
      return false
    }
  }

  const openConfig = () => { dialogVisible.value = true }

  // 初始化时加载配置
  loadConfig()

  return {
    columns,
    visibleColumns,
    dialogVisible,
    loading,
    openConfig,
    saveConfig,
    resetConfig,
    loadConfig
  }
}
