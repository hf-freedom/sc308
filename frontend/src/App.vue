<template>
  <el-container style="height: 100vh">
    <el-aside width="200px" style="background-color: #2f4050">
      <div style="padding: 20px; text-align: center; color: white; font-size: 18px; font-weight: bold">
        药品库存系统
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#2f4050"
        text-color="#fff"
        active-text-color="#1890ff"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataLine /></el-icon>
          <span>数据看板</span>
        </el-menu-item>
        <el-menu-item index="/medicine">
          <el-icon><MedicineBox /></el-icon>
          <span>药品管理</span>
        </el-menu-item>
        <el-menu-item index="/inventory">
          <el-icon><Warehouse /></el-icon>
          <span>库存管理</span>
        </el-menu-item>
        <el-menu-item index="/prescription">
          <el-icon><Document /></el-icon>
          <span>处方管理</span>
        </el-menu-item>
        <el-menu-item index="/return">
          <el-icon><RefreshLeft /></el-icon>
          <span>退货管理</span>
        </el-menu-item>
        <el-menu-item index="/logs">
          <el-icon><DocumentCopy /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="background-color: #fff; border-bottom: 1px solid #eee; padding: 0 20px">
        <div style="line-height: 60px; font-size: 16px; font-weight: bold">
          药品库存效期管理系统
        </div>
      </el-header>
      <el-main style="background-color: #f5f5f5">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
</style>
