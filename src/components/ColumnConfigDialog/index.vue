<template>
  <el-dialog
    v-model="visible"
    title="列字段配置"
    width="480px"
    :close-on-click-modal="false"
    append-to-body
  >
    <el-alert
      type="info"
      :closable="false"
      show-icon
      style="margin-bottom: 12px"
    >
      <template #title>
        拖动字段可调整列顺序，开关控制显示/隐藏。配置按当前用户保存。
      </template>
    </el-alert>

    <div class="column-config-list">
      <div
        v-for="(col, index) in localColumns"
        :key="col.prop"
        class="column-config-row"
        draggable="true"
        @dragstart="onDragStart(index, $event)"
        @dragover.prevent="onDragOver(index, $event)"
        @dragleave="onDragLeave($event)"
        @drop.prevent="onDrop(index)"
        @dragend="onDragEnd($event)"
      >
        <span class="drag-handle">⋮⋮</span>
        <span class="column-label">{{ col.label }}</span>
        <span class="column-prop">{{ col.prop }}</span>
        <el-switch v-model="col.visible" size="small" />
      </div>
    </div>

    <template #footer>
      <el-button :loading="loading" @click="onReset">恢复默认</el-button>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="onSave">保存配置</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { ColumnDef } from '@/composables/useColumnConfig'

const props = defineProps<{
  modelValue: boolean
  columns: ColumnDef[]
  loading?: boolean
}>()
const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
  (e: 'save', columns: ColumnDef[]): void
  (e: 'reset'): void
}>()

const visible = ref(props.modelValue)
watch(() => props.modelValue, v => (visible.value = v))
watch(visible, v => emit('update:modelValue', v))

const localColumns = ref<ColumnDef[]>([])
const saving = ref(false)
let dragIndex = -1

// 每次打开弹窗时，深拷贝当前列配置，避免直接修改原数据
watch(visible, v => {
  if (v) {
    localColumns.value = [...props.columns]
      .sort((a, b) => (a.order ?? 0) - (b.order ?? 0))
      .map(c => ({ ...c }))
  }
})

function onDragStart(index: number, e: DragEvent) {
  dragIndex = index
  if (e.dataTransfer) {
    e.dataTransfer.effectAllowed = 'move'
    e.dataTransfer.setData('text/plain', String(index))
  }
}
function onDragOver(index: number, e: DragEvent) {
  ;(e.currentTarget as HTMLElement).classList.add('drag-over')
}
function onDragLeave(e: DragEvent) {
  ;(e.currentTarget as HTMLElement).classList.remove('drag-over')
}
function onDrop(index: number) {
  if (dragIndex < 0 || dragIndex === index) return
  const item = localColumns.value.splice(dragIndex, 1)[0]
  localColumns.value.splice(index, 0, item)
  dragIndex = -1
}
function onDragEnd(e: DragEvent) {
  ;(e.currentTarget as HTMLElement).classList.remove('drag-over')
  document.querySelectorAll('.drag-over').forEach(n => n.classList.remove('drag-over'))
}

function onSave() {
  saving.value = true
  try {
    emit('save', localColumns.value.map((c, i) => ({ ...c, order: i })))
    visible.value = false
  } finally {
    saving.value = false
  }
}

async function onReset() {
  try {
    await ElMessageBox.confirm('确定恢复默认列配置吗？', '提示', { type: 'warning' })
    emit('reset')
    visible.value = false
  } catch (e) {
    // 用户取消，不处理
  }
}
</script>

<style scoped>
.column-config-list {
  max-height: 400px;
  overflow-y: auto;
}
.column-config-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 10px;
  margin-bottom: 6px;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 4px;
  background: var(--el-bg-color);
  cursor: grab;
}
.column-config-row:hover {
  border-color: var(--el-color-primary);
}
.column-config-row.drag-over {
  border-color: var(--el-color-primary);
  background: var(--el-color-primary-light-9);
}
.drag-handle {
  color: var(--el-text-color-placeholder);
  user-select: none;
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
</style>
