<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>退货列表</span>
          <el-button type="primary" @click="openDialog">新增退货</el-button>
        </div>
      </template>
      <el-table :data="tableData" border stripe>
        <el-table-column prop="medicineName" label="药品名称" />
        <el-table-column prop="batchNo" label="批次号" />
        <el-table-column prop="quantity" label="退货数量" />
        <el-table-column prop="returnReason" label="退货原因" />
        <el-table-column prop="canRestock" label="可重新入库">
          <template #default="{ row }">
            <el-tag :type="row.canRestock ? 'success' : 'danger'">
              {{ row.canRestock ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="processReturn(row.id, true)" 
              v-if="row.status === 'PENDING' && row.canRestock">
              入库
            </el-button>
            <el-button size="small" type="warning" @click="processReturn(row.id, false)" 
              v-if="row.status === 'PENDING'">
              拒绝
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新增退货" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="药品">
          <el-select v-model="form.medicineId" placeholder="选择药品" style="width: 100%" @change="onMedicineChange">
            <el-option v-for="med in medicines" :key="med.id" :label="med.name" :value="med.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="批次号">
          <el-input v-model="form.batchNo" />
        </el-form-item>
        <el-form-item label="退货数量">
          <el-input-number v-model="form.quantity" :min="1" />
        </el-form-item>
        <el-form-item label="退货原因">
          <el-select v-model="form.returnReason" placeholder="选择原因" style="width: 100%">
            <el-option label="质量问题" value="质量问题" />
            <el-option label="包装破损" value="包装破损" />
            <el-option label="其他原因" value="其他原因" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveReturn">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const medicines = ref([])
const dialogVisible = ref(false)
const form = ref({})

const loadData = async () => {
  const res = await axios.get('/api/return')
  tableData.value = res.data.data || []
}

const loadMedicines = async () => {
  const res = await axios.get('/api/medicine')
  medicines.value = res.data.data || []
}

const openDialog = () => {
  form.value = {
    medicineId: '',
    medicineName: '',
    batchNo: '',
    quantity: 1,
    returnReason: '',
    remark: ''
  }
  dialogVisible.value = true
}

const onMedicineChange = (id) => {
  const med = medicines.value.find(m => m.id === id)
  if (med) {
    form.value.medicineName = med.name
  }
}

const saveReturn = async () => {
  try {
    await axios.post('/api/return', form.value)
    dialogVisible.value = false
    loadData()
    ElMessage.success('提交成功')
  } catch (e) {
    ElMessage.error('提交失败')
  }
}

const processReturn = async (id, restock) => {
  try {
    await axios.post(`/api/return/${id}/process`, { restock })
    loadData()
    ElMessage.success(restock ? '入库成功' : '已拒绝')
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const getStatusType = (status) => {
  const map = {
    PENDING: 'warning',
    RESTOCKED: 'success',
    REJECTED: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    PENDING: '待处理',
    RESTOCKED: '已入库',
    REJECTED: '已拒绝'
  }
  return map[status] || status
}

onMounted(() => {
  loadData()
  loadMedicines()
})
</script>
