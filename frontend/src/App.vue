<template>
  <div class="app">
    <header class="app-header">
      <div class="header-inner">
        <div class="logo" @click="$router.push('/')">
          <el-icon :size="22"><Shop /></el-icon>
          <span>校园二手集市</span>
        </div>
        <nav class="nav">
          <router-link to="/" :class="{ active: $route.path === '/' }">首页</router-link>
          <router-link v-if="store.token" to="/publish" :class="{ active: $route.path === '/publish' }">发布商品</router-link>
          <router-link v-if="store.token" to="/profile" :class="{ active: $route.path === '/profile' }">个人中心</router-link>
          <router-link v-if="isAdmin" to="/admin" :class="{ active: $route.path === '/admin' }">管理后台</router-link>
        </nav>
        <div class="user-area">
          <template v-if="store.token">
            <el-dropdown @command="onCommand">
              <span class="user-name">
                {{ store.user?.nickname }}
                <el-tag v-if="isAdmin" size="small" type="danger">管理员</el-tag>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" size="small" @click="$router.push('/login')">登录 / 注册</el-button>
          </template>
        </div>
      </div>
    </header>
    <main class="app-main">
      <router-view />
    </main>
    <footer class="app-footer">
      校园二手集市 · Spring Boot + Vue 3 + openGauss · Docker 部署
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { store } from './store'

const router = useRouter()
const isAdmin = computed(() => store.user?.role === 'admin')

function onCommand(cmd) {
  if (cmd === 'logout') {
    store.logout()
    router.push('/')
  } else if (cmd === 'profile') {
    router.push('/profile')
  }
}
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { background: #f5f7fa; font-family: 'Helvetica Neue', Arial, 'PingFang SC', 'Microsoft YaHei', sans-serif; }

.app-header {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  position: sticky;
  top: 0;
  z-index: 100;
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 40px;
  padding: 0 20px;
  height: 60px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: 700;
  color: #409eff;
  cursor: pointer;
  white-space: nowrap;
}
.nav { display: flex; gap: 28px; flex: 1; }
.nav a {
  color: #606266;
  text-decoration: none;
  font-size: 15px;
  line-height: 60px;
  border-bottom: 2px solid transparent;
}
.nav a:hover { color: #409eff; }
.nav a.active { color: #409eff; border-bottom-color: #409eff; }
.user-area { display: flex; align-items: center; }
.user-name { display: flex; align-items: center; gap: 6px; cursor: pointer; color: #303133; font-size: 14px; outline: none; }

.app-main { max-width: 1200px; margin: 20px auto; padding: 0 20px; min-height: calc(100vh - 140px); }
.app-footer { text-align: center; color: #909399; font-size: 13px; padding: 20px 0; }
</style>
