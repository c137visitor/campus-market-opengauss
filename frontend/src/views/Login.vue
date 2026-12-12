<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2 class="title">校园二手集市</h2>
      <p class="subtitle">让闲置流转起来</p>
      <el-tabs v-model="tab" stretch>
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" label-width="0" @keyup.enter="doLogin">
            <el-form-item>
              <el-input v-model="loginForm.username" placeholder="用户名" :prefix-icon="User" />
            </el-form-item>
            <el-form-item>
              <el-input v-model="loginForm.password" type="password" placeholder="密码" show-password :prefix-icon="Lock" />
            </el-form-item>
            <el-button type="primary" class="submit" :loading="loading" @click="doLogin">登 录</el-button>
            <p class="tip">演示账号：admin / admin123（管理员），zhangsan / 123456（学生）</p>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <el-form :model="regForm" label-width="0" @keyup.enter="doRegister">
            <el-form-item><el-input v-model="regForm.username" placeholder="用户名（3-20 位）" :prefix-icon="User" /></el-form-item>
            <el-form-item><el-input v-model="regForm.nickname" placeholder="昵称" :prefix-icon="Postcard" /></el-form-item>
            <el-form-item><el-input v-model="regForm.phone" placeholder="手机号（选填）" :prefix-icon="Iphone" /></el-form-item>
            <el-form-item><el-input v-model="regForm.password" type="password" placeholder="密码（6-20 位）" show-password :prefix-icon="Lock" /></el-form-item>
            <el-button type="primary" class="submit" :loading="loading" @click="doRegister">注 册</el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Postcard, Iphone } from '@element-plus/icons-vue'
import { login, register } from '../api'
import { store } from '../store'

const router = useRouter()
const tab = ref('login')
const loading = ref(false)

const loginForm = reactive({ username: '', password: '' })
const regForm = reactive({ username: '', nickname: '', phone: '', password: '' })

async function doLogin() {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const data = await login(loginForm)
    store.setLogin(data.token, data.user)
    ElMessage.success('登录成功')
    router.push('/')
  } finally {
    loading.value = false
  }
}

async function doRegister() {
  if (!regForm.username || !regForm.nickname || !regForm.password) {
    ElMessage.warning('请填写完整的注册信息')
    return
  }
  loading.value = true
  try {
    const data = await register(regForm)
    store.setLogin(data.token, data.user)
    ElMessage.success('注册成功，已自动登录')
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  display: flex;
  justify-content: center;
  padding-top: 60px;
}
.login-card {
  width: 420px;
  padding: 10px 20px;
}
.title { text-align: center; color: #409eff; }
.subtitle { text-align: center; color: #909399; margin: 6px 0 20px; }
.submit { width: 100%; margin-top: 8px; }
.tip { font-size: 12px; color: #909399; text-align: center; margin-top: 14px; }
</style>
