<template>
  <doc-alert title="【产品】产品管理、产品分类" url="https://doc.iocoder.cn/crm/product/" />

  <ContentWrap>
    <!-- 搜索工作栏 -->
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="68px"
    >
      <el-form-item label="产品名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入产品名称"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable class="!w-240px">
          <el-option
            v-for="dict in getIntDictOptions(DICT_TYPE.CRM_PRODUCT_STATUS)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"> <Icon icon="ep:search" class="mr-5px" /> 搜索 </el-button>
        <el-button @click="resetQuery"> <Icon icon="ep:refresh" class="mr-5px" /> 重置 </el-button>
        <el-button type="primary" @click="openForm('create')" v-hasPermi="['crm:product:create']">
          <Icon icon="ep:plus" class="mr-5px" /> 新增
        </el-button>
        <el-button
          type="success"
          plain
          @click="handleExport"
          :loading="exportLoading"
          v-hasPermi="['crm:product:export']"
        >
          <Icon icon="ep:download" class="mr-5px" />
          导出
        </el-button>
        <el-button plain @click="openConfig">
          <Icon icon="ep:setting" class="mr-5px" />
          列配置
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-table v-loading="loading" :data="list" :stripe="true" :show-overflow-tooltip="true">
      <el-table-column
        v-for="col in visibleColumns"
        :key="col.prop"
        :formatter="col.formatter"
        :label="col.label"
        :prop="col.prop"
        :width="col.width"
        align="center"
      >
        <template v-if="col.slot" #default="scope">
          <template v-if="col.slot === 'name'">
            <el-link :underline="false" type="primary" @click="openDetail(scope.row.id)">
              {{ scope.row.name }}
            </el-link>
          </template>
          <dict-tag
            v-else-if="col.slot === 'unit'"
            :type="DICT_TYPE.CRM_PRODUCT_UNIT"
            :value="scope.row.unit"
          />
          <dict-tag
            v-else-if="col.slot === 'status'"
            :type="DICT_TYPE.CRM_PRODUCT_STATUS"
            :value="scope.row.status"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" fixed="right" width="160">
        <template #default="scope">
          <el-button
            link
            type="primary"
            @click="openForm('update', scope.row.id)"
            v-hasPermi="['crm:product:update']"
          >
            编辑
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
            v-hasPermi="['crm:product:delete']"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 分页 -->
    <Pagination
      :total="total"
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </ContentWrap>

  <!-- 表单弹窗：添加/修改 -->
  <ProductForm ref="formRef" @success="getList" />

  <!-- 列配置弹窗 -->
  <ColumnConfigDialog
    v-model="dialogVisible"
    :columns="columns"
    :loading="columnConfigLoading"
    :use-global="useGlobal"
    :global-editable="globalEditable"
    :has-global="hasGlobal"
    :has-personal="hasPersonal"
    :mode="mode"
    @reset="handleResetColumns"
    @save="handleSaveColumns"
    @update:use-global="handleUseGlobalChange"
  />
</template>

<script setup lang="ts">
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { dateFormatter } from '@/utils/formatTime'
import download from '@/utils/download'
import * as ProductApi from '@/api/crm/product'
import ProductForm from './ProductForm.vue'
import { erpPriceTableColumnFormatter } from '@/utils'
import ColumnConfigDialog from '@/components/ColumnConfigDialog/index.vue'
import { useColumnConfig, type ColumnDef } from '@/composables/useColumnConfig'

defineOptions({ name: 'CrmProduct' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化

const loading = ref(true) // 列表的加载中
const total = ref(0) // 列表的总页数
const list = ref([]) // 列表的数据
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: undefined,
  status: undefined
})
const queryFormRef = ref() // 搜索的表单
const exportLoading = ref(false) // 导出的加载中

/** 产品列表默认列：改动这里只会影响未配置过列的用户 */
const defaultColumns: ColumnDef[] = [
  { prop: 'name', label: '产品名称', width: 160, slot: 'name' },
  { prop: 'categoryName', label: '产品类型', width: 160 },
  { prop: 'unit', label: '产品单位', slot: 'unit' },
  { prop: 'no', label: '产品编码' },
  { prop: 'price', label: '价格（元）', width: 100, formatter: erpPriceTableColumnFormatter },
  { prop: 'description', label: '产品描述', width: 150 },
  { prop: 'status', label: '上架状态', width: 120, slot: 'status' },
  { prop: 'ownerUserName', label: '负责人', width: 120 },
  { prop: 'updateTime', label: '更新时间', width: '180px', formatter: dateFormatter },
  { prop: 'creatorName', label: '创建人', width: 120 },
  { prop: 'createTime', label: '创建时间', width: '180px', formatter: dateFormatter }
]

const {
  columns,
  visibleColumns,
  dialogVisible,
  loading: columnConfigLoading,
  useGlobal,
  globalEditable,
  hasGlobal,
  hasPersonal,
  mode,
  openConfig,
  saveConfig,
  changeUseGlobal,
  resetConfig
} = useColumnConfig('crm_product', defaultColumns)

/** 保存列配置：失败时重新打开弹窗，避免误以为已经保存成功 */
const handleSaveColumns = async (newColumns: ColumnDef[]) => {
  const ok = await saveConfig(newColumns)
  if (!ok) {
    dialogVisible.value = true
  }
}

/** 重置列配置：失败时重新打开弹窗 */
const handleResetColumns = async () => {
  const ok = await resetConfig()
  if (!ok) {
    dialogVisible.value = true
  }
}

/** 切换采用全局/个人配置 */
const handleUseGlobalChange = async (value: boolean) => {
  const ok = await changeUseGlobal(value)
  if (!ok) {
    dialogVisible.value = true
  }
}

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await ProductApi.getProductPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

/** 搜索按钮操作 */
const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

/** 重置按钮操作 */
const resetQuery = () => {
  queryFormRef.value.resetFields()
  handleQuery()
}

/** 添加/修改操作 */
const formRef = ref()
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

/** 打开详情 */
const { push } = useRouter()
const openDetail = (id: number) => {
  push({ name: 'CrmProductDetail', params: { id } })
}

/** 删除按钮操作 */
const handleDelete = async (id: number) => {
  try {
    // 删除的二次确认
    await message.delConfirm()
    // 发起删除
    await ProductApi.deleteProduct(id)
    message.success(t('common.delSuccess'))
    // 刷新列表
    await getList()
  } catch {}
}

/** 导出按钮操作 */
const handleExport = async () => {
  try {
    // 导出的二次确认
    await message.exportConfirm()
    // 发起导出
    exportLoading.value = true
    const data = await ProductApi.exportProduct(queryParams)
    download.excel(data, '产品.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 激活时 */
onActivated(() => {
  getList()
})

/** 初始化 **/
onMounted(() => {
  getList()
})
</script>
