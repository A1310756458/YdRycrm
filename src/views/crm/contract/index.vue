<template>
  <doc-alert title="【合同】合同管理、合同提醒" url="https://doc.iocoder.cn/crm/contract/" />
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
      <el-form-item label="合同编号" prop="no">
        <el-input
          v-model="queryParams.no"
          class="!w-240px"
          clearable
          placeholder="请输入合同编号"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="合同名称" prop="name">
        <el-input
          v-model="queryParams.name"
          class="!w-240px"
          clearable
          placeholder="请输入合同名称"
          @keyup.enter="handleQuery"
        />
        <el-form-item label="客户" prop="customerId">
          <el-select
            v-model="queryParams.customerId"
            class="!w-240px"
            clearable
            lable-key="name"
            placeholder="请选择客户"
            value-key="id"
            @keyup.enter="handleQuery"
          >
            <el-option
              v-for="item in customerList"
              :key="item.id"
              :label="item.name"
              :value="item.id!"
            />
          </el-select>
        </el-form-item>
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
        <el-button v-hasPermi="['crm:contract:create']" type="primary" @click="openForm('create')">
          <Icon class="mr-5px" icon="ep:plus" />
          新增
        </el-button>
        <el-button
          v-hasPermi="['crm:contract:export']"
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
        :prop="col.prop"
        :label="col.label"
        :width="col.width"
        :formatter="col.formatter"
        align="center"
      >
        <template v-if="col.slot" #default="scope">
          <template v-if="col.slot === 'name'">
            <el-link :underline="false" type="primary" @click="openDetail(scope.row.id)">
              {{ scope.row.name }}
            </el-link>
          </template>
          <template v-else-if="col.slot === 'customerName'">
            <el-link
              :underline="false"
              type="primary"
              @click="openCustomerDetail(scope.row.customerId)"
            >
              {{ scope.row.customerName }}
            </el-link>
          </template>
          <template v-else-if="col.slot === 'businessName'">
            <el-link
              :underline="false"
              type="primary"
              @click="openBusinessDetail(scope.row.businessId)"
            >
              {{ scope.row.businessName }}
            </el-link>
          </template>
          <template v-else-if="col.slot === 'signContactName'">
            <el-link
              :underline="false"
              type="primary"
              @click="openContactDetail(scope.row.signContactId)"
            >
              {{ scope.row.signContactName }}
            </el-link>
          </template>
          <template v-else-if="col.slot === 'notReceivablePrice'">
            {{ erpPriceInputFormatter(scope.row.totalPrice - scope.row.totalReceivablePrice) }}
          </template>
          <dict-tag
            v-else-if="col.slot === 'auditStatus'"
            :type="DICT_TYPE.CRM_AUDIT_STATUS"
            :value="scope.row.auditStatus"
          />
        </template>
      </el-table-column>
      <el-table-column fixed="right" label="操作" width="250">
        <template #default="scope">
          <el-button
            v-if="scope.row.auditStatus === 0"
            v-hasPermi="['crm:contract:update']"
            link
            type="primary"
            @click="openForm('update', scope.row.id)"
          >
            编辑
          </el-button>
          <el-button
            v-if="scope.row.auditStatus === 0"
            v-hasPermi="['crm:contract:update']"
            link
            type="primary"
            @click="handleSubmit(scope.row)"
          >
            提交审核
          </el-button>
          <el-button
            v-else
            link
            v-hasPermi="['crm:contract:update']"
            type="primary"
            @click="handleProcessDetail(scope.row)"
          >
            查看审批
          </el-button>
          <el-button
            v-hasPermi="['crm:contract:query']"
            link
            type="primary"
            @click="openDetail(scope.row.id)"
          >
            详情
          </el-button>
          <el-button
            v-hasPermi="['crm:contract:delete']"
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
  <ContractForm ref="formRef" @success="getList" />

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
import { dateFormatter, dateFormatter2 } from '@/utils/formatTime'
import download from '@/utils/download'
import * as ContractApi from '@/api/crm/contract'
import ContractForm from './ContractForm.vue'
import { DICT_TYPE } from '@/utils/dict'
import { erpPriceInputFormatter, erpPriceTableColumnFormatter } from '@/utils'
import * as CustomerApi from '@/api/crm/customer'
import { TabsPaneContext } from 'element-plus'
import ColumnConfigDialog from '@/components/ColumnConfigDialog/index.vue'
import { useColumnConfig, type ColumnDef } from '@/composables/useColumnConfig'

defineOptions({ name: 'CrmContract' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化

const loading = ref(true) // 列表的加载中
const total = ref(0) // 列表的总页数
const list = ref<ContractApi.ContractVO[]>([]) // 列表的数据
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  sceneType: '1', // 默认和 activeName 相等
  name: null,
  customerId: null,
  orderDate: [],
  no: null
})
const queryFormRef = ref() // 搜索的表单
const exportLoading = ref(false) // 导出的加载中
const activeName = ref('1') // 列表 tab
const customerList = ref<CustomerApi.CustomerVO[]>([]) // 客户列表

/** 合同列表默认列：改动这里只会影响未配置过列的用户 */
const defaultColumns: ColumnDef[] = [
  { prop: 'no', label: '合同编号', width: 180 },
  { prop: 'name', label: '合同名称', width: 160, slot: 'name' },
  { prop: 'customerName', label: '客户名称', width: 120, slot: 'customerName' },
  { prop: 'businessName', label: '商机名称', width: 130, slot: 'businessName' },
  {
    prop: 'totalPrice',
    label: '合同金额（元）',
    width: 140,
    formatter: erpPriceTableColumnFormatter
  },
  { prop: 'orderDate', label: '下单时间', width: 120, formatter: dateFormatter2 },
  { prop: 'startTime', label: '合同开始时间', width: 120, formatter: dateFormatter2 },
  { prop: 'endTime', label: '合同结束时间', width: 120, formatter: dateFormatter2 },
  { prop: 'signContactName', label: '客户签约人', width: 130, slot: 'signContactName' },
  { prop: 'signUserName', label: '公司签约人', width: 130 },
  { prop: 'remark', label: '备注', width: 200 },
  {
    prop: 'totalReceivablePrice',
    label: '已回款金额（元）',
    width: 140,
    formatter: erpPriceTableColumnFormatter
  },
  // 原列表中该列与「已回款金额」同用 totalReceivablePrice，列配置以 prop 作为唯一标识，故使用独立 prop；展示值仍由下方插槽计算
  {
    prop: 'notReceivablePrice',
    label: '未回款金额（元）',
    width: 140,
    formatter: erpPriceTableColumnFormatter,
    slot: 'notReceivablePrice'
  },
  { prop: 'contactLastTime', label: '最后跟进时间', width: '180px', formatter: dateFormatter },
  { prop: 'ownerUserName', label: '负责人', width: 120 },
  { prop: 'ownerUserDeptName', label: '所属部门', width: '100px' },
  { prop: 'updateTime', label: '更新时间', width: '180px', formatter: dateFormatter },
  { prop: 'createTime', label: '创建时间', width: '180px', formatter: dateFormatter },
  { prop: 'creatorName', label: '创建人', width: 120 },
  { prop: 'auditStatus', label: '合同状态', width: 120, slot: 'auditStatus' }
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
} = useColumnConfig('crm_contract', defaultColumns)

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
  if (tab.paneName === undefined) {
    return
  }
  queryParams.sceneType = String(tab.paneName)
  handleQuery()
}

/** 查询列表 */
const getList = async () => {
  loading.value = true
  try {
    const data = await ContractApi.getContractPage(queryParams)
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

/** 删除按钮操作 */
const handleDelete = async (id: number) => {
  try {
    // 删除的二次确认
    await message.delConfirm()
    // 发起删除
    await ContractApi.deleteContract(id)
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
    const data = await ContractApi.exportContract(queryParams)
    download.excel(data, '合同.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 提交审核 **/
const handleSubmit = async (row: ContractApi.ContractVO) => {
  await message.confirm(`您确定提交【${row.name}】审核吗？`)
  await ContractApi.submitContract(row.id)
  message.success('提交审核成功！')
  await getList()
}

/** 查看审批 */
const handleProcessDetail = (row: ContractApi.ContractVO) => {
  push({ name: 'BpmProcessInstanceDetail', query: { id: row.processInstanceId } })
}

/** 打开合同详情 */
const { push } = useRouter()
const openDetail = (id: number) => {
  push({ name: 'CrmContractDetail', params: { id } })
}

/** 打开客户详情 */
const openCustomerDetail = (id: number) => {
  push({ name: 'CrmCustomerDetail', params: { id } })
}

/** 打开联系人详情 */
const openContactDetail = (id: number) => {
  push({ name: 'CrmContactDetail', params: { id } })
}

/** 打开商机详情 */
const openBusinessDetail = (id: number) => {
  push({ name: 'CrmBusinessDetail', params: { id } })
}

/** 初始化 **/
onMounted(async () => {
  await getList()
  customerList.value = await CustomerApi.getCustomerSimpleList()
})
</script>
