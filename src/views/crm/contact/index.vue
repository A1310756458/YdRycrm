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
      <el-form-item label="姓名" prop="name">
        <el-input
          v-model="queryParams.name"
          class="!w-240px"
          clearable
          placeholder="请输入姓名"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="手机号" prop="mobile">
        <el-input
          v-model="queryParams.mobile"
          class="!w-240px"
          clearable
          placeholder="请输入手机号"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="电话" prop="telephone">
        <el-input
          v-model="queryParams.telephone"
          class="!w-240px"
          clearable
          placeholder="请输入电话"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="微信" prop="wechat">
        <el-input
          v-model="queryParams.wechat"
          class="!w-240px"
          clearable
          placeholder="请输入微信"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="电子邮箱" prop="email">
        <el-input
          v-model="queryParams.email"
          class="!w-240px"
          clearable
          placeholder="请输入电子邮箱"
          @keyup.enter="handleQuery"
        />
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
        <el-button v-hasPermi="['crm:contact:create']" type="primary" @click="openForm('create')">
          <Icon class="mr-5px" icon="ep:plus" />
          新增
        </el-button>
        <el-button
          v-hasPermi="['crm:contact:export']"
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
          <template v-else-if="col.slot === 'customerName'">
            <el-link
              :underline="false"
              type="primary"
              @click="openCustomerDetail(scope.row.customerId)"
            >
              {{ scope.row.customerName }}
            </el-link>
          </template>
          <dict-tag
            v-else-if="col.slot === 'master'"
            :type="DICT_TYPE.INFRA_BOOLEAN_STRING"
            :value="scope.row.master"
          />
          <template v-else-if="col.slot === 'parentName'">
            <el-link :underline="false" type="primary" @click="openDetail(scope.row.parentId)">
              {{ scope.row.parentName }}
            </el-link>
          </template>
          <dict-tag
            v-else-if="col.slot === 'sex'"
            :type="DICT_TYPE.SYSTEM_USER_SEX"
            :value="scope.row.sex"
          />
        </template>
      </el-table-column>
      <el-table-column align="center" fixed="right" label="操作" width="200">
        <template #default="scope">
          <el-button
            v-hasPermi="['crm:contact:update']"
            link
            type="primary"
            @click="openForm('update', scope.row.id)"
          >
            编辑
          </el-button>
          <el-button
            v-hasPermi="['crm:contact:delete']"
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
  <ContactForm ref="formRef" @success="getList" />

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
import { dateFormatter } from '@/utils/formatTime'
import download from '@/utils/download'
import * as ContactApi from '@/api/crm/contact'
import ContactForm from './ContactForm.vue'
import { DICT_TYPE } from '@/utils/dict'
import * as CustomerApi from '@/api/crm/customer'
import ColumnConfigDialog from '@/components/ColumnConfigDialog/index.vue'
import { useColumnConfig, type ColumnDef } from '@/composables/useColumnConfig'
import { TabsPaneContext } from 'element-plus'

defineOptions({ name: 'CrmContact' })

const message = useMessage() // 消息弹窗
const { t } = useI18n() // 国际化

const loading = ref(true) // 列表的加载中
const total = ref(0) // 列表的总页数
const list = ref([]) // 列表的数据
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  sceneType: '1', // 默认和 activeName 相等
  mobile: undefined,
  telephone: undefined,
  email: undefined,
  customerId: undefined,
  name: undefined,
  wechat: undefined
})
const queryFormRef = ref() // 搜索的表单
const exportLoading = ref(false) // 导出的加载中
const activeName = ref('1') // 列表 tab
const customerList = ref<CustomerApi.CustomerVO[]>([]) // 客户列表

/** 联系人列表默认列：改动这里只会影响未配置过列的用户 */
const defaultColumns: ColumnDef[] = [
  { prop: 'name', label: '联系人姓名', width: 160, slot: 'name' },
  { prop: 'customerName', label: '客户名称', width: 120, slot: 'customerName' },
  { prop: 'mobile', label: '手机', width: 120 },
  { prop: 'telephone', label: '电话', width: 130 },
  { prop: 'email', label: '邮箱', width: 180 },
  { prop: 'post', label: '职位', width: 120 },
  { prop: 'detailAddress', label: '地址', width: 120 },
  { prop: 'master', label: '关键决策人', width: 100, slot: 'master' },
  { prop: 'parentName', label: '直属上级', width: 160, slot: 'parentName' },
  { prop: 'contactNextTime', label: '下次联系时间', width: '180px', formatter: dateFormatter },
  { prop: 'sex', label: '性别', slot: 'sex' },
  { prop: 'remark', label: '备注' },
  { prop: 'contactLastTime', label: '最后跟进时间', width: '180px', formatter: dateFormatter },
  { prop: 'ownerUserName', label: '负责人', width: 120 },
  { prop: 'ownerUserDeptName', label: '所属部门', width: 100 },
  { prop: 'updateTime', label: '更新时间', width: '180px', formatter: dateFormatter },
  { prop: 'createTime', label: '创建时间', width: '180px', formatter: dateFormatter },
  { prop: 'creatorName', label: '创建人', width: 120 }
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
} = useColumnConfig('crm_contact', defaultColumns)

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
    const data = await ContactApi.getContactPage(queryParams)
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

/** tab 切换 */
const handleTabClick = (tab: TabsPaneContext) => {
  if (tab.paneName === undefined) {
    return
  }
  queryParams.sceneType = String(tab.paneName)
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
    await ContactApi.deleteContact(id)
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
    const data = await ContactApi.exportContact(queryParams)
    download.excel(data, '联系人.xls')
  } catch {
  } finally {
    exportLoading.value = false
  }
}

/** 打开联系人详情 */
const { push } = useRouter()
const openDetail = (id: number) => {
  push({ name: 'CrmContactDetail', params: { id } })
}

/** 打开客户详情 */
const openCustomerDetail = (id: number) => {
  push({ name: 'CrmCustomerDetail', params: { id } })
}

/** 初始化 **/
onMounted(async () => {
  await getList()
  customerList.value = await CustomerApi.getCustomerSimpleList()
})
</script>
