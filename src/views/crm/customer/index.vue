<template>
  <doc-alert title="【客户】客户管理、公海客户" url="https://doc.iocoder.cn/crm/customer/" />
  <doc-alert title="【通用】数据权限" url="https://doc.iocoder.cn/crm/permission/" />

  <ContentWrap>
    <!-- 搜索工作栏 -->
    <el-form
      ref="queryFormRef"
      :inline="true"
      :model="queryParams"
      class="-mb-15px"
      label-width="68px"
    >
      <el-form-item label="客户名称" prop="name">
        <el-input
          v-model="queryParams.name"
          class="!w-240px"
          clearable
          placeholder="请输入客户名称"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="手机" prop="mobile">
        <el-input
          v-model="queryParams.mobile"
          class="!w-240px"
          clearable
          placeholder="请输入手机"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="所属行业" prop="industryId">
        <el-select
          v-model="queryParams.industryId"
          class="!w-240px"
          clearable
          placeholder="请选择所属行业"
        >
          <el-option
            v-for="dict in getIntDictOptions(DICT_TYPE.CRM_CUSTOMER_INDUSTRY)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="客户级别" prop="level">
        <el-select
          v-model="queryParams.level"
          class="!w-240px"
          clearable
          placeholder="请选择客户级别"
        >
          <el-option
            v-for="dict in getIntDictOptions(DICT_TYPE.CRM_CUSTOMER_LEVEL)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="客户来源" prop="source">
        <el-select
          v-model="queryParams.source"
          class="!w-240px"
          clearable
          placeholder="请选择客户来源"
        >
          <el-option
            v-for="dict in getIntDictOptions(DICT_TYPE.CRM_CUSTOMER_SOURCE)"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery">
          <Icon class="mr-5px" icon="ep:search" />
          搜索
        </el-button>
        <el-button @click="resetQuery">
          <Icon class="mr-5px" icon="ep:refresh" />
          重置
        </el-button>
        <el-button v-hasPermi="['crm:customer:create']" type="primary" @click="openForm('create')">
          <Icon class="mr-5px" icon="ep:plus" />
          新增
        </el-button>
        <el-button v-hasPermi="['crm:customer:import']" plain type="warning" @click="handleImport">
          <Icon icon="ep:upload" />
          导入
        </el-button>
        <el-button
          v-hasPermi="['crm:customer:export']"
          :loading="exportLoading"
          plain
          type="success"
          @click="handleExport"
        >
          <Icon class="mr-5px" icon="ep:download" />
          导出
        </el-button>
        <el-button plain @click="openConfig">
          <Icon class="mr-5px" icon="ep:setting" />
          列配置
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <!-- 列表 -->
  <ContentWrap>
    <el-tabs v-model="activeName" @tab-click="handleTabClick">
      <el-tab-pane label="我负责的" name="1" />
      <el-tab-pane label="我参与的" name="2" />
      <el-tab-pane label="下属负责的" name="3" />
    </el-tabs>
    <el-table v-loading="loading" :data="list" :show-overflow-tooltip="true" :stripe="true">
      <el-table-column
        v-for="col in visibleColumns"
        :key="col.prop"
        :fixed="col.fixed"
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
            v-else-if="col.slot === 'source'"
            :type="DICT_TYPE.CRM_CUSTOMER_SOURCE"
            :value="scope.row.source"
          />
          <dict-tag
            v-else-if="col.slot === 'level'"
            :type="DICT_TYPE.CRM_CUSTOMER_LEVEL"
            :value="scope.row.level"
          />
          <dict-tag
            v-else-if="col.slot === 'industry'"
            :type="DICT_TYPE.CRM_CUSTOMER_INDUSTRY"
            :value="scope.row.industryId"
          />
          <dict-tag
            v-else-if="col.slot === 'lock'"
            :type="DICT_TYPE.INFRA_BOOLEAN_STRING"
            :value="scope.row.lockStatus"
          />
          <dict-tag
            v-else-if="col.slot === 'deal'"
            :type="DICT_TYPE.INFRA_BOOLEAN_STRING"
            :value="scope.row.dealStatus"
          />
          <template v-else-if="col.slot === 'poolDay'"> {{ scope.row.poolDay }} 天</template>
        </template>
      </el-table-column>
      <el-table-column align="center" fixed="right" label="操作" min-width="150">
        <template #default="scope">
          <el-button
            v-hasPermi="['crm:customer:update']"
            link
            type="primary"
            @click="openForm('update', scope.row.id)"
          >
            编辑
          </el-button>
          <el-button
            v-hasPermi="['crm:customer:delete']"
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 分页 -->
    <Pagination
      v-model:limit="queryParams.pageSize"
      v-model:page="queryParams.pageNo"
      :total="total"
      @pagination="getList"
    />
  </ContentWrap>

  <!-- 表单弹窗：添加/修改 -->
  <CustomerForm ref="formRef" @success="getList" />
  <CustomerImportForm ref="importFormRef" @success="getList" />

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

<script lang="ts" setup>
import { DICT_TYPE, getIntDictOptions } from '@/utils/dict'
import { dateFormatter } from '@/utils/formatTime'
import download from '@/utils/download'
import * as CustomerApi from '@/api/crm/customer'
import CustomerForm from './CustomerForm.vue'
import CustomerImportForm from './CustomerImportForm.vue'
import ColumnConfigDialog from '@/components/ColumnConfigDialog/index.vue'
import { useColumnConfig, type ColumnDef } from '@/composables/useColumnConfig'
import { TabsPaneContext } from 'element-plus'

defineOptions({ name: 'CrmCustomer' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化

const loading = ref(true) // 列表的加载中
const total = ref(0) // 列表的总页数
const list = ref([]) // 列表的数据
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  sceneType: '1', // 默认和 activeName 相等
  name: '',
  mobile: '',
  industryId: undefined,
  level: undefined,
  source: undefined,
  pool: undefined
})
const queryFormRef = ref() // 搜索的表单
const exportLoading = ref(false) // 导出的加载中
const activeName = ref('1') // 列表 tab

/** 客户列表默认列：改动这里只会影响未配置过列的用户 */
const defaultColumns: ColumnDef[] = [
  { prop: 'name', label: '客户名称', width: 160, slot: 'name' },
  { prop: 'source', label: '客户来源', width: 100, slot: 'source' },
  { prop: 'mobile', label: '手机', width: 120 },
  { prop: 'telephone', label: '电话', width: 130 },
  { prop: 'email', label: '邮箱', width: 180 },
  { prop: 'level', label: '客户级别', width: 135, slot: 'level' },
  { prop: 'industryId', label: '客户行业', width: 100, slot: 'industry' },
  { prop: 'contactNextTime', label: '下次联系时间', width: '180px', formatter: dateFormatter },
  { prop: 'remark', label: '备注', width: 200 },
  { prop: 'lockStatus', label: '锁定状态', slot: 'lock' },
  { prop: 'dealStatus', label: '成交状态', slot: 'deal' },
  { prop: 'contactLastTime', label: '最后跟进时间', width: '180px', formatter: dateFormatter },
  { prop: 'contactLastContent', label: '最后跟进记录', width: 200 },
  { prop: 'detailAddress', label: '地址', width: 180 },
  { prop: 'poolDay', label: '距离进入公海天数', width: 140, slot: 'poolDay' },
  { prop: 'ownerUserName', label: '负责人', width: '100px' },
  { prop: 'ownerUserDeptName', label: '所属部门', width: '100px' },
  { prop: 'updateTime', label: '更新时间', width: '180px', formatter: dateFormatter },
  { prop: 'createTime', label: '创建时间', width: '180px', formatter: dateFormatter },
  { prop: 'creatorName', label: '创建人', width: '100px' }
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
} = useColumnConfig('crm_customer', defaultColumns)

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

/** tab 切换 */
const handleTabClick = (tab: TabsPaneContext) => {
  queryParams.sceneType = tab.paneName as string
  handleQuery()
}

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await CustomerApi.getCustomerPage(queryParams)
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

/** 打开客户详情 */
const { currentRoute, push } = useRouter()
const openDetail = (id: number) => {
  push({ name: 'CrmCustomerDetail', params: { id } })
}

/** 添加/修改操作 */
const formRef = ref()
const openForm = (type: string, id?: number) => {
  formRef.value.open(type, id)
}

/** 删除按钮操作 */
const handleDelete = async (id: number) => {
  try {
    // 删除的二次确认
    await message.delConfirm()
    // 发起删除
    await CustomerApi.deleteCustomer(id)
    message.success(t('common.delSuccess'))
    // 刷新列表
    await getList()
  } catch {}
}

/** 导入按钮操作 */
const importFormRef = ref<InstanceType<typeof CustomerImportForm>>()
const handleImport = () => {
  importFormRef.value?.open()
}

/** 导出按钮操作 */
const handleExport = async () => {
  try {
    // 导出的二次确认
    await message.exportConfirm()
    // 发起导出
    exportLoading.value = true
    const data = await CustomerApi.exportCustomer(queryParams)
    download.excel(data, '客户.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 监听路由变化更新列表 */
watch(
  () => currentRoute.value,
  () => {
    getList()
  }
)

/** 初始化 **/
onMounted(() => {
  getList()
})
</script>
