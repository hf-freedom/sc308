<template>
  <div>
    <el-alert
      v-for="(alert, index) in alerts"
      :key="index"
      :title="alert"
      type="warning"
      show-icon
      style="margin-bottom: 10px"
    />
    
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <div style="font-size: 30px; color: #409eff">{{ medicineCount }}</div>
            <div style="color: #909399; margin-top: 10px">药品总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <div style="font-size: 30px; color: #67c23a">{{ batchCount }}</div>
            <div style="color: #909399; margin-top: 10px">库存批次</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <div style="font-size: 30px; color: #e6a23c">{{ expiringCount }}</div>
            <div style="color: #909399; margin-top: 10px">临期药品</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <div style="font-size: 30px; color: #f56c6c">{{ expiredCount }}</div>
            <div style="color: #909399; margin-top: 10px">过期药品</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <template #header>
        <span>快速操作</span>
      </template>
      <el-space wrap>
        <el-button type="primary" @click="goTo('/medicine')">药品管理</el-button>
        <el-button type="success" @click="goTo('/inventory')">库存管理</el-button>
        <el-button type="warning" @click="goTo('/prescription')">处方管理</el-button>
        <el-button type="info" @click="goTo('/return')">退货管理</el-button>
      </el-space>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()

const alerts = ref([])
const medicineCount = ref(0)
const batchCount = ref(0)
const expiringCount = ref(0)
const expiredCount = ref(0)

const goTo = (path) => {
  router.push(path)
}

const loadData = async () => {
  try {
    const alertRes = await axios.get('/api/inventory/alerts')
    alerts.value = alertRes.data.data || []

    const medicineRes = await axios.get('/api/medicine')
    medicineCount.value = medicineRes.data.data?.length || 0

    const batchRes = await axios.get('/api/inventory/batch')
    batchCount.value = batchRes.data.data?.length || 0

    const expiringRes = await axios.get('/api/inventory/expiring/30')
    expiringCount.value = expiringRes.data.data?.length || 0

    const expiredRes = await axios.get('/api/inventory/expired')
    expiredCount.value = expiredRes.data.data?.length || 0
  } catch (e) {
    ElMessage.error('加载数据失败')
  }
}

onMounted(() => {
  loadData()
})
</script>
