<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>库存操作</span>
        </div>
      </template>
      <el-space wrap>
        <el-button type="success" @click="openInboundDialog">入库</el-button>
        <el-button type="primary" @click="openOutboundDialog">出库</el-button>
      </el-space>
    </el-card>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="全部库存" name="all">
        <el-card>
          <el-table :data="allBatches" border stripe>
            <el-table-column prop="medicineName" label="药品名称" />
            <el-table-column prop="batchNo" label="批次号" />
            <el-table-column prop="quantity" label="入库数量" />
            <el-table-column prop="availableQuantity" label="可用数量" />
            <el-table-column prop="expiryDate" label="有效期" />
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-dropdown @command="(cmd) => changeStatus(row.id, cmd)">
                  <el-button size="small" type="primary">
                    状态变更<el-icon class="el-icon--right"><arrow-down /></el-icon>
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item command="NORMAL">正常</el-dropdown-item>
                      <el-dropdown-item command="PROMOTION">促销</el-dropdown-item>
                      <el-dropdown-item command="OFFSHELF">下架</el-dropdown-item>
                      <el-dropdown-item command="DAMAGED">报损</el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
      <el-tab-pane label="临期药品" name="expiring">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>临期药品列表（30天内到期）</span>
              <el-space>
                <el-button size="small" type="warning" @click="autoMarkExpiring">
                  <el-icon><MagicStick /></el-icon>
                  自动标记促销
                </el-button>
              </el-space>
            </div>
          </template>
          <el-alert
            title="临期药品处理规则：系统可自动将临期药品标记为促销状态，也可手动选择下架"
            type="warning"
            show-icon
            :closable="false"
            style="margin-bottom: 15px"
          />
          <el-table :data="expiringBatches" border stripe>
            <el-table-column prop="medicineName" label="药品名称" />
            <el-table-column prop="batchNo" label="批次号" />
            <el-table-column prop="availableQuantity" label="可用数量" />
            <el-table-column prop="expiryDate" label="有效期">
              <template #default="{ row }">
                <el-tag size="small" type="danger">{{ row.expiryDate }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="当前状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="候选状态" width="150">
              <template #default="{ row }">
                <div style="display: flex; gap: 5px">
                  <el-tag 
                    size="small" 
                    :type="row.status === 'PROMOTION' ? 'warning' : 'info'"
                    effect="plain"
                  >
                    促销候选
                  </el-tag>
                  <el-tag 
                    size="small" 
                    :type="row.status === 'OFFSHELF' ? 'danger' : 'info'"
                    effect="plain"
                  >
                    下架候选
                  </el-tag>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-space>
                  <el-button 
                    size="small" 
                    type="warning" 
                    @click="markAsPromotion(row.id)"
                    :disabled="row.status === 'PROMOTION'"
                  >
                    促销
                  </el-button>
                  <el-button 
                    size="small" 
                    type="danger" 
                    @click="markAsOffShelf(row.id)"
                    :disabled="row.status === 'OFFSHELF'"
                  >
                    下架
                  </el-button>
                </el-space>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
      <el-tab-pane label="过期药品" name="expired">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>过期药品列表</span>
              <el-button size="small" type="danger" @click="autoMarkExpired">
                <el-icon><Warning /></el-icon>
                批量报损
              </el-button>
            </div>
          </template>
          <el-alert
            title="过期药品处理规则：过期药品不能销售，必须进入报损流程"
            type="error"
            show-icon
            :closable="false"
            style="margin-bottom: 15px"
          />
          <el-table :data="expiredBatches" border stripe>
            <el-table-column prop="medicineName" label="药品名称" />
            <el-table-column prop="batchNo" label="批次号" />
            <el-table-column prop="availableQuantity" label="可用数量" />
            <el-table-column prop="expiryDate" label="有效期">
              <template #default="{ row }">
                <el-tag size="small" type="danger">{{ row.expiryDate }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="当前状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button 
                  size="small" 
                  type="danger" 
                  @click="markAsDamaged(row.id)"
                  :disabled="row.status === 'DAMAGED'"
                >
                  报损
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
      <el-tab-pane label="低库存" name="lowstock">
        <el-card>
          <el-table :data="lowStockBatches" border stripe>
            <el-table-column prop="medicineName" label="药品名称" />
            <el-table-column prop="batchNo" label="批次号" />
            <el-table-column prop="availableQuantity" label="可用数量" />
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="inboundDialogVisible" title="药品入库" width="500px">
      <el-form :model="inboundForm" label-width="100px">
        <el-form-item label="药品">
          <el-select v-model="inboundForm.medicineId" placeholder="选择药品" style="width: 100%" @change="onMedicineChange">
            <el-option v-for="med in medicines" :key="med.id" :label="med.name" :value="med.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="批次号">
          <el-input v-model="inboundForm.batchNo" />
        </el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="inboundForm.quantity" :min="1" />
        </el-form-item>
        <el-form-item label="有效期">
          <el-date-picker v-model="inboundForm.expiryDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="inboundDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="doInbound">确认入库</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="outboundDialogVisible" title="药品出库" width="500px">
      <el-form :model="outboundForm" label-width="100px">
        <el-form-item label="药品">
          <el-select v-model="outboundForm.medicineId" placeholder="选择药品" style="width: 100%" @change="onOutboundMedicineChange">
            <el-option v-for="med in medicines" :key="med.id" :label="med.name" :value="med.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="outboundForm.quantity" :min="1" />
        </el-form-item>
        <el-form-item label="处方ID" v-if="isPrescriptionSelected">
          <el-input v-model="outboundForm.prescriptionId" placeholder="处方药需要有效处方" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="outboundDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="doOutbound">确认出库</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="inboundResultVisible" title="入库记录详情" width="500px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="药品名称">{{ inboundResult.medicineName }}</el-descriptions-item>
        <el-descriptions-item label="批次号">{{ inboundResult.batchNo }}</el-descriptions-item>
        <el-descriptions-item label="入库数量">{{ inboundResult.quantity }}</el-descriptions-item>
        <el-descriptions-item label="可用数量">{{ inboundResult.availableQuantity }}</el-descriptions-item>
        <el-descriptions-item label="有效期" :span="2">{{ inboundResult.expiryDate }}</el-descriptions-item>
        <el-descriptions-item label="入库时间" :span="2">{{ inboundResult.inboundTime }}</el-descriptions-item>
        <el-descriptions-item label="状态" :span="2">
          <el-tag :type="getStatusType(inboundResult.status)">
            {{ getStatusText(inboundResult.status) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="inboundResultVisible = false">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="outboundResultVisible" title="出库记录详情（近效期优先）" width="650px">
      <el-alert
        title="近效期优先扣减规则：系统自动按效期从近到远依次扣减库存"
        type="info"
        show-icon
        :closable="false"
        style="margin-bottom: 15px"
      />
      <el-descriptions :column="2" border>
        <el-descriptions-item label="药品名称">{{ outboundResult.medicineName }}</el-descriptions-item>
        <el-descriptions-item label="药品ID">{{ outboundResult.medicineId }}</el-descriptions-item>
        <el-descriptions-item label="出库总数量" label-class-name="outbound-qty">
          <span style="font-size: 20px; font-weight: bold; color: #409eff">{{ outboundResult.totalQuantity }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="扣减批次数">{{ (outboundResult.usedBatches || []).length }}</el-descriptions-item>
      </el-descriptions>
      <div style="margin-top: 20px">
        <div style="font-weight: bold; margin-bottom: 10px; display: flex; align-items: center">
          <el-icon style="margin-right: 5px; color: #e6a23c"><Sort /></el-icon>
          扣减批次明细（按效期由近到远）
        </div>
        <el-table :data="outboundResult.usedBatches || []" border size="small">
          <el-table-column type="index" label="扣减顺序" width="80" align="center">
            <template #default="{ $index }">
              <el-tag size="small" :type="$index === 0 ? 'danger' : $index === 1 ? 'warning' : 'info'">
                第{{ $index + 1 }}批
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="batchNo" label="批次号" />
          <el-table-column prop="expiryDate" label="有效期">
            <template #default="{ row }">
              <el-tag size="small" :type="getExpiryTagType(row.expiryDate)">
                {{ row.expiryDate }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="usedQuantity" label="扣减数量" align="center">
            <template #default="{ row }">
              <span style="font-weight: bold">{{ row.usedQuantity }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div v-if="(outboundResult.blockedBatches || []).length > 0" style="margin-top: 20px">
        <el-alert
          :title="'有 ' + (outboundResult.blockedBatches || []).length + ' 个批次被拦截，禁止销售'"
          type="error"
          show-icon
          :closable="false"
          style="margin-bottom: 10px"
        />
        <div style="font-weight: bold; margin-bottom: 10px; display: flex; align-items: center">
          <el-icon style="margin-right: 5px; color: #f56c6c"><Warning /></el-icon>
          拦截批次明细
        </div>
        <el-table :data="outboundResult.blockedBatches || []" border size="small">
          <el-table-column prop="batchNo" label="批次号" />
          <el-table-column prop="expiryDate" label="有效期">
            <template #default="{ row }">
              <el-tag size="small" type="danger">{{ row.expiryDate }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="availableQuantity" label="库存数量" align="center" />
          <el-table-column prop="blockReason" label="拦截原因" min-width="200">
            <template #default="{ row }">
              <el-tag size="small" type="danger" effect="plain">
                {{ row.blockReason }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button type="primary" @click="outboundResultVisible = false">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const activeTab = ref('all')
const allBatches = ref([])
const expiringBatches = ref([])
const expiredBatches = ref([])
const lowStockBatches = ref([])
const medicines = ref([])

const inboundDialogVisible = ref(false)
const inboundForm = ref({})

const outboundDialogVisible = ref(false)
const outboundForm = ref({})
const isPrescriptionSelected = ref(false)

const inboundResultVisible = ref(false)
const inboundResult = ref({})

const outboundResultVisible = ref(false)
const outboundResult = ref({})

const loadBatches = async () => {
  const allRes = await axios.get('/api/inventory/batch')
  allBatches.value = allRes.data.data || []

  const expiringRes = await axios.get('/api/inventory/expiring/30')
  expiringBatches.value = expiringRes.data.data || []

  const expiredRes = await axios.get('/api/inventory/expired')
  expiredBatches.value = expiredRes.data.data || []

  const lowStockRes = await axios.get('/api/inventory/lowstock/10')
  lowStockBatches.value = lowStockRes.data.data || []
}

const loadMedicines = async () => {
  const res = await axios.get('/api/medicine')
  medicines.value = res.data.data || []
}

const openInboundDialog = () => {
  inboundForm.value = {
    medicineId: '',
    medicineName: '',
    batchNo: '',
    quantity: 1,
    expiryDate: ''
  }
  inboundDialogVisible.value = true
}

const onMedicineChange = (id) => {
  const med = medicines.value.find(m => m.id === id)
  if (med) {
    inboundForm.value.medicineName = med.name
  }
}

const doInbound = async () => {
  try {
    const res = await axios.post('/api/inventory/inbound', inboundForm.value)
    inboundDialogVisible.value = false
    loadBatches()
    if (res.data && res.data.data) {
      inboundResult.value = res.data.data
      inboundResultVisible.value = true
    }
    ElMessage.success('入库成功')
  } catch (e) {
    ElMessage.error('入库失败')
  }
}

const openOutboundDialog = () => {
  outboundForm.value = {
    medicineId: '',
    quantity: 1,
    prescriptionId: ''
  }
  isPrescriptionSelected.value = false
  outboundDialogVisible.value = true
}

const onOutboundMedicineChange = (id) => {
  const med = medicines.value.find(m => m.id === id)
  if (med) {
    isPrescriptionSelected.value = med.isPrescription
    if (!med.isPrescription) {
      outboundForm.value.prescriptionId = ''
    }
  }
}

const doOutbound = async () => {
  try {
    const res = await axios.post('/api/inventory/outbound', outboundForm.value)
    outboundDialogVisible.value = false
    loadBatches()
    if (res.data && res.data.data) {
      outboundResult.value = res.data.data
      outboundResultVisible.value = true
    }
    if ((res.data.data.blockedBatches || []).length > 0) {
      ElMessage.warning('出库完成，但有部分批次被拦截')
    } else {
      ElMessage.success('出库成功')
    }
  } catch (e) {
    ElMessage.error(e.response?.data?.message || '出库失败')
  }
}

const changeStatus = async (id, status) => {
  try {
    await axios.put(`/api/inventory/batch/${id}/status`, { status })
    loadBatches()
    ElMessage.success('状态变更成功')
  } catch (e) {
    ElMessage.error('状态变更失败')
  }
}

const getStatusType = (status) => {
  const map = {
    NORMAL: 'success',
    PROMOTION: 'warning',
    EXPIRED: 'danger',
    OFFSHELF: 'info',
    DAMAGED: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    NORMAL: '正常',
    PROMOTION: '促销',
    EXPIRED: '过期',
    OFFSHELF: '下架',
    DAMAGED: '报损'
  }
  return map[status] || status
}

const getExpiryTagType = (expiryDate) => {
  if (!expiryDate) return 'info'
  const today = new Date()
  const expiry = new Date(expiryDate)
  const diffDays = Math.ceil((expiry - today) / (1000 * 60 * 60 * 24))
  if (diffDays <= 30) return 'danger'
  if (diffDays <= 90) return 'warning'
  return 'success'
}

const markAsPromotion = async (id) => {
  try {
    await axios.put(`/api/inventory/batch/${id}/status`, { status: 'PROMOTION' })
    loadBatches()
    ElMessage.success('已标记为促销状态')
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const markAsOffShelf = async (id) => {
  try {
    await axios.put(`/api/inventory/batch/${id}/status`, { status: 'OFFSHELF' })
    loadBatches()
    ElMessage.success('已标记为下架状态')
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const autoMarkExpiring = async () => {
  try {
    let count = 0
    for (const batch of expiringBatches.value) {
      if (batch.status === 'NORMAL') {
        await axios.put(`/api/inventory/batch/${batch.id}/status`, { status: 'PROMOTION' })
        count++
      }
    }
    loadBatches()
    ElMessage.success(`已自动将 ${count} 个临期批次标记为促销状态`)
  } catch (e) {
    ElMessage.error('自动标记失败')
  }
}

const markAsDamaged = async (id) => {
  try {
    await axios.put(`/api/inventory/batch/${id}/status`, { status: 'DAMAGED' })
    loadBatches()
    ElMessage.success('已完成报损处理')
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const autoMarkExpired = async () => {
  try {
    let count = 0
    for (const batch of expiredBatches.value) {
      if (batch.status !== 'DAMAGED') {
        await axios.put(`/api/inventory/batch/${batch.id}/status`, { status: 'DAMAGED' })
        count++
      }
    }
    loadBatches()
    ElMessage.success(`已完成 ${count} 个过期批次的报损处理`)
  } catch (e) {
    ElMessage.error('批量报损失败')
  }
}

onMounted(() => {
  loadBatches()
  loadMedicines()
})
</script>
