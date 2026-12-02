<template>
  <el-dialog
    v-model="visible"
    title="列字段配置"
    width="480px"
    :close-on-click-modal="false"
    append-to-body
  >
    <el-alert
      v-if="globalEditable"
      type="warning"
      :closable="false"
      show-icon
      style="margin-bottom: 12px"
    >
      <template #title>
        管理员模式：保存后作为全局配置，所有未自定义的人员都会使用这套列顺序。
      </template>
    </el-alert>

    <div v-else class="config-mode-row">
      <div class="config-mode-text">
        <div class="config-mode-title">使用管理员全局配置</div>
        <div class="config-mode-desc">
          <template v-if="localUseGlobal">当前采用管理员配置，拖动或切换字段会自动转为个人配置</template>
          <template v-else>当前使用个人配置，保存后仅对你自己生效</template>
        </div>
      </div>
      <el-switch
        v-model="localUseGlobal"
        size="small"
        :disabled="!hasGlobal"
        @change="onUseGlobalChange"
      />
    </div>

    <el-alert
      v-if="!globalEditable && !localUseGlobal && !hasPersonal"
      type="info"
      :closable="false"
      show-icon
      style="margin-bottom: 12px"
    >
      <template #title>
        你还没有个人配置。当前显示的是全局/默认列，拖动后保存即创建你的个人配置。
      </template>
    </el-alert>

    <div class="column-config-list">
      <VueDraggable
        v-model="localColumns"
        :animation="180"
        handle=".drag-handle"
        ghost-class="column-config-ghost"
        chosen-class="column-config-chosen"
        drag-class="column-config-drag"
        @change="onColumnsChange"
      >
        <div v-for="(col, index) in localColumns" :key="col.prop" class="column-config-row">
          <span class="drag-handle" title="按住拖动排序">⋮⋮</span>
          <span class="column-order">{{ index + 1 }}</span>
          <span class="column-label">{{ col.label }}</span>
          <span class="column-prop">{{ col.prop }}</span>
          <el-switch v-model="col.visible" size="small" @change="onColumnsChange" />
        </div>
      </VueDraggable>
    </div>

    <template #footer>
      <el-button :loading="loading" @click="onReset">
        {{ globalEditable ? '重置全局' : '恢复默认' }}
      </el-button>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="onSave">
        {{ globalEditable ? '保存全局配置' : localUseGlobal ? '采用全局配置' : '保存我的配置' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { ElMessageBox } from 'element-plus'
import { VueDraggable } from 'vue-draggable-plus'
import type { ColumnConfigMode } from '@/api/crm/columnConfig'
import type { ColumnDef } from '@/composables/useColumnConfig'

const props = defineProps<{
  modelValue: boolean
  columns: ColumnDef[]
  loading?: boolean
  useGlobal?: boolean
  globalEditable?: boolean
  hasGlobal?: boolean
  hasPersonal?: boolean
  mode?: ColumnConfigMode
}>()
const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
  (e: 'update:useGlobal', value: boolean): void
  (e: 'save', columns: ColumnDef[]): void
  (e: 'reset'): void
}>()

const visible = ref(props.modelValue)
watch(() => props.modelValue, v => (visible.value = v))
watch(visible, v => emit('update:modelValue', v))

const localColumns = ref<ColumnDef[]>([])
const localUseGlobal = ref(props.useGlobal ?? true)
const saving = ref(false)

watch(
  () => props.useGlobal,
  v => {
    localUseGlobal.value = v ?? true
  }
)

// 每次打开弹窗时，深拷贝当前列配置，避免直接修改原数据
watch(visible, v => {
  if (v) {
    localUseGlobal.value = props.useGlobal ?? true
    localColumns.value = [...props.columns]
      .sort((a, b) => (a.order ?? 0) - (b.order ?? 0))
      .map(c => ({ ...c }))
  }
})

/** 普通用户切换是否采用全局配置 */
function onUseGlobalChange(value: boolean) {
  emit('update:useGlobal', value)
}

/** 一旦用户改动了列，就自动切到个人配置 */
function onColumnsChange() {
  if (!props.globalEditable && localUseGlobal.value) {
    localUseGlobal.value = false
    emit('update:useGlobal', false)
  }
}

function onSave() {
  saving.value = true
  try {
    if (!props.globalEditable && localUseGlobal.value) {
      // 没有列改动，只是确认采用全局配置
      emit('update:useGlobal', true)
      visible.value = false
      return
    }
    emit(
      'save',
      localColumns.value.map((c, i) => ({ ...c, order: i }))
    )
    visible.value = false
  } finally {
    saving.value = false
  }
}

async function onReset() {
  const tip = props.globalEditable ? '确定重置全局列配置吗？' : '确定恢复默认列配置吗？'
  try {
    await ElMessageBox.confirm(tip, '提示', { type: 'warning' })
    emit('reset')
    visible.value = false
  } catch (e) {
    // 用户取消，不处理
  }
}
</script>

<style scoped>
.config-mode-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 12px;
  margin-bottom: 12px;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 4px;
  background: var(--el-fill-color-blank);
}
.config-mode-title {
  font-size: 13px;
  color: var(--el-text-color-primary);
}
.config-mode-desc {
  margin-top: 3px;
  font-size: 11px;
  color: var(--el-text-color-secondary);
}
.column-config-list {
  max-height: 400px;
  overflow-y: auto;
}
.column-config-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 10px;
  margin-bottom: 6px;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 4px;
  background: var(--el-bg-color);
}
.column-config-row:hover {
  border-color: var(--el-color-primary);
}
.drag-handle {
  color: var(--el-text-color-placeholder);
  cursor: grab;
  user-select: none;
  font-size: 14px;
  line-height: 1;
  padding: 2px 4px;
}
.drag-handle:active {
  cursor: grabbing;
}
.column-order {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: var(--el-fill-color-light);
  color: var(--el-text-color-secondary);
  font-size: 12px;
  line-height: 22px;
  text-align: center;
  flex-shrink: 0;
}
.column-label {
  flex: 1;
  font-size: 13px;
  color: var(--el-text-color-primary);
}
.column-prop {
  font-size: 11px;
  color: var(--el-text-color-placeholder);
}
.column-config-ghost {
  opacity: 0.6;
  border: 1px dashed var(--el-color-primary);
  background: var(--el-color-primary-light-9);
}
.column-config-chosen {
  border-color: var(--el-color-primary);
}
.column-config-drag {
  opacity: 0.85;
}
</style>
