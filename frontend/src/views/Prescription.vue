<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>处方列表</span>
          <el-button type="primary" @click="openDialog">新增处方</el-button>
        </div>
      </template>
      <el-table :data="tableData" border stripe>
        <el-table-column prop="prescriptionNo" label="处方号" />
        <el-table-column prop="patientName" label="患者姓名" />
        <el-table-column prop="doctorName" label="医生姓名" />
        <el-table-column prop="hospital" label="医院" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 'VERIFIED' ? 'success' : 'warning'">
              {{ row.status === 'VERIFIED' ? '已审核' : '待审核' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="verifyPrescription(row.id)" v-if="row.status !== 'VERIFIED'">
              审核
            </el-button>
            <el-button size="small" @click="viewDetail(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新增处方" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="处方号">
          <el-input v-model="form.prescriptionNo" />
        </el-form-item>
        <el-form-item label="患者姓名">
          <el-input v-model="form.patientName" />
        </el-form-item>
        <el-form-item label="医生姓名">
          <el-input v-model="form.doctorName" />
        </el-form-item>
        <el-form-item label="医院">
          <el-input v-model="form.hospital" />
        </el-form-item>
        <el-form-item label="药品明细">
          <el-table :data="form.items" border style="width: 100%">
            <el-table-column prop="medicineName" label="药品名称" width="150">
              <template #default="{ row, $index }">
                <el-select v-model="row.medicineId" placeholder="选择" style="width: 100%" @change="(val) => onMedicineChange(val, $index)">
                  <el-option v-for="med in medicines" :key="med.id" :label="med.name" :value="med.id" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="100">
              <template #default="{ row }">
                <el-input-number v-model="row.quantity" :min="1" />
              </template>
            </el-table-column>
            <el-table-column prop="dosage" label="用法">
              <template #default="{ row }">
                <el-input v-model="row.dosage" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ $index }">
                <el-button type="danger" size="small" @click="removeItem($index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-button style="margin-top: 10px" size="small" @click="addItem">添加药品</el-button>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePrescription">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="处方详情" width="500px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="处方号">{{ currentDetail.prescriptionNo }}</el-descriptions-item>
        <el-descriptions-item label="患者姓名">{{ currentDetail.patientName }}</el-descriptions-item>
        <el-descriptions-item label="医生姓名">{{ currentDetail.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="医院">{{ currentDetail.hospital }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="currentDetail.items" border style="margin-top: 20px">
        <el-table-column prop="medicineName" label="药品名称" />
        <el-table-column prop="quantity" label="数量" />
        <el-table-column prop="dosage" label="用法" />
      </el-table>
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
const detailDialogVisible = ref(false)
const form = ref({})
const currentDetail = ref({})

const loadData = async () => {
  const res = await axios.get('/api/prescription')
  tableData.value = res.data.data || []
}

const loadMedicines = async () => {
  const res = await axios.get('/api/medicine')
  medicines.value = res.data.data || []
}

const openDialog = () => {
  form.value = {
    prescriptionNo: '',
    patientName: '',
    doctorName: '',
    hospital: '',
    items: []
  }
  dialogVisible.value = true
}

const addItem = () => {
  form.value.items.push({
    medicineId: '',
    medicineName: '',
    quantity: 1,
    dosage: ''
  })
}

const removeItem = (index) => {
  form.value.items.splice(index, 1)
}

const onMedicineChange = (id, index) => {
  const med = medicines.value.find(m => m.id === id)
  if (med) {
    form.value.items[index].medicineName = med.name
  }
}

const savePrescription = async () => {
  try {
    await axios.post('/api/prescription', form.value)
    dialogVisible.value = false
    loadData()
    ElMessage.success('保存成功')
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

const verifyPrescription = async (id) => {
  try {
    await axios.post(`/api/prescription/${id}/verify`)
    loadData()
    ElMessage.success('审核成功')
  } catch (e) {
    ElMessage.error('审核失败')
  }
}

const viewDetail = (row) => {
  currentDetail.value = row
  detailDialogVisible.value = true
}

onMounted(() => {
  loadData()
  loadMedicines()
})
</script>
