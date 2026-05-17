<template>
  <div>
    <el-card>
      <template #header>
        <span>操作日志</span>
      </template>
      <el-table :data="tableData" border stripe>
        <el-table-column prop="medicineName" label="药品名称" />
        <el-table-column prop="operationType" label="操作类型">
          <template #default="{ row }">
            <el-tag :type="row.operationType === 'INBOUND' ? 'success' : 'primary'">
              {{ row.operationType === 'INBOUND' ? '入库' : '出库' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="quantityBefore" label="变更前数量" />
        <el-table-column prop="quantityAfter" label="变更后数量" />
        <el-table-column prop="operator" label="操作人" />
        <el-table-column prop="operationTime" label="操作时间" />
        <el-table-column prop="remark" label="备注" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const tableData = ref([])

const loadData = async () => {
  const res = await axios.get('/api/log')
  tableData.value = res.data.data || []
}

onMounted(() => {
  loadData()
})
</script>
