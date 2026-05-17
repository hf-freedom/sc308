<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>药品列表</span>
          <el-button type="primary" @click="openDialog">新增药品</el-button>
        </div>
      </template>
      <el-table :data="tableData" border stripe>
        <el-table-column prop="name" label="药品名称" />
        <el-table-column prop="code" label="药品编码" />
        <el-table-column prop="specification" label="规格" />
        <el-table-column prop="manufacturer" label="生产厂家" />
        <el-table-column prop="price" label="价格">
          <template #default="{ row }">
            ¥{{ row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="isPrescription" label="处方药">
          <template #default="{ row }">
            <el-tag :type="row.isPrescription ? 'danger' : 'success'">
              {{ row.isPrescription ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isHighRisk" label="高风险">
          <template #default="{ row }">
            <el-tag :type="row.isHighRisk ? 'warning' : 'info'">
              {{ row.isHighRisk ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" @click="editMedicine(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteMedicine(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑药品' : '新增药品'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="药品名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="药品编码">
          <el-input v-model="form.code" />
        </el-form-item>
        <el-form-item label="规格">
          <el-input v-model="form.specification" />
        </el-form-item>
        <el-form-item label="生产厂家">
          <el-input v-model="form.manufacturer" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" :min="0" />
        </el-form-item>
        <el-form-item label="单位">
          <el-input v-model="form.unit" />
        </el-form-item>
        <el-form-item label="处方药">
          <el-switch v-model="form.isPrescription" />
        </el-form-item>
        <el-form-item label="高风险">
          <el-switch v-model="form.isHighRisk" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveMedicine">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({})

const loadData = async () => {
  const res = await axios.get('/api/medicine')
  tableData.value = res.data.data || []
}

const openDialog = () => {
  isEdit.value = false
  form.value = {
    name: '',
    code: '',
    specification: '',
    manufacturer: '',
    price: 0,
    unit: '',
    isPrescription: false,
    isHighRisk: false
  }
  dialogVisible.value = true
}

const editMedicine = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const saveMedicine = async () => {
  try {
    if (isEdit.value) {
      await axios.put(`/api/medicine/${form.value.id}`, form.value)
    } else {
      await axios.post('/api/medicine', form.value)
    }
    dialogVisible.value = false
    loadData()
    ElMessage.success('保存成功')
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

const deleteMedicine = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该药品吗？', '提示')
    await axios.delete(`/api/medicine/${id}`)
    loadData()
    ElMessage.success('删除成功')
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadData()
})
</script>
