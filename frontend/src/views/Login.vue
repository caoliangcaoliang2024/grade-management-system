<template>
  <div class="login-page">
    <!-- 左侧品牌区 -->
    <section class="brand-panel">
      <div class="glow glow-1"></div>
      <div class="glow glow-2"></div>
      <div class="brand-inner">
        <div class="brand-top">
          <div class="logo">G</div>
          <span class="school">江西理工大学 · 教务数字化</span>
        </div>
        <h1>大学成绩管理系统</h1>
        <p class="slogan">从选课、成绩录入到审核发布与学情分析，一站贯通高校教务核心业务。</p>
        <ul class="features">
          <li>
            <span class="f-icon"><el-icon><ShoppingCart /></el-icon></span>
            <div>
              <strong>学生选课</strong>
              <small>容量控制、时间冲突检测、已修课程防重</small>
            </div>
          </li>
          <li>
            <span class="f-icon"><el-icon><EditPen /></el-icon></span>
            <div>
              <strong>成绩录入</strong>
              <small>平时 30% + 期末 70% 自动计算总评与绩点</small>
            </div>
          </li>
          <li>
            <span class="f-icon"><el-icon><Finished /></el-icon></span>
            <div>
              <strong>审核与统计</strong>
              <small>成绩提交—审核—发布闭环，多维度可视化分析</small>
            </div>
          </li>
        </ul>
        <div class="brand-foot">2026-2027 学年第一学期 · 课程设计演示系统</div>
      </div>
    </section>

    <!-- 右侧登录表单 -->
    <section class="form-panel">
      <div class="form-card">
        <div class="form-head">
          <h2>欢迎登录</h2>
          <p>请使用学号 / 工号 / 管理员账号登录系统</p>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="账号（学号 / 工号 / admin）" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-button type="primary" class="submit-btn" :loading="loading" @click="submit">登 录</el-button>
        </el-form>

        <div class="quick-area">
          <div class="quick-title">演示账号一键填充（初始密码均为 123456）</div>
          <div class="quick-list">
            <button type="button" class="quick-chip admin" @click="fill('admin')">
              <el-icon><Setting /></el-icon><span>管理员 admin</span>
            </button>
            <button type="button" class="quick-chip teacher" @click="fill('T1001')">
              <el-icon><Avatar /></el-icon><span>教师 T1001</span>
            </button>
            <button type="button" class="quick-chip student" @click="fill('2024020301')">
              <el-icon><User /></el-icon><span>学生 2024020301</span>
            </button>
          </div>
        </div>
      </div>
      <div class="copyright">© 2026 大学成绩管理系统 · Spring Boot 4 + Vue 3</div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { homeOf } from '@/router'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fill(username) {
  form.username = username
  form.password = '123456'
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const user = await userStore.login({ username: form.username.trim(), password: form.password })
    ElMessage.success(`欢迎回来，${user.realName}`)
    router.push(homeOf(user.role))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  background: #eef3f8;
}

.brand-panel {
  position: relative;
  flex: 1.15;
  overflow: hidden;
  color: #fff;
  background: linear-gradient(150deg, #0b2742 0%, #10406b 48%, #0c6b74 100%);
  display: flex;
  align-items: center;
  padding: 56px 64px;
}

.glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(10px);
  opacity: 0.55;
}

.glow-1 {
  width: 420px;
  height: 420px;
  right: -120px;
  top: -120px;
  background: radial-gradient(circle, rgba(47, 143, 216, 0.55), transparent 65%);
}

.glow-2 {
  width: 360px;
  height: 360px;
  left: -100px;
  bottom: -120px;
  background: radial-gradient(circle, rgba(15, 155, 142, 0.55), transparent 65%);
}

.brand-inner {
  position: relative;
  z-index: 1;
  max-width: 560px;
}

.brand-top {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 34px;
}

.logo {
  width: 44px;
  height: 44px;
  border-radius: 13px;
  background: linear-gradient(135deg, #2f8fd8, #16b3a3);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  font-weight: 800;
  box-shadow: 0 8px 22px rgba(15, 155, 142, 0.4);
}

.school {
  font-size: 13px;
  letter-spacing: 2px;
  color: #b7d2ea;
}

.brand-panel h1 {
  margin: 0;
  font-size: 42px;
  font-weight: 800;
  letter-spacing: 2px;
  line-height: 1.25;
}

.slogan {
  margin: 18px 0 38px;
  font-size: 15px;
  line-height: 1.8;
  color: #b9d3e8;
  max-width: 460px;
}

.features {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.features li {
  display: flex;
  align-items: center;
  gap: 14px;
}

.f-icon {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.18);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #7fe0d3;
  flex-shrink: 0;
}

.features strong {
  display: block;
  font-size: 15px;
  font-weight: 600;
}

.features small {
  display: block;
  margin-top: 3px;
  font-size: 12.5px;
  color: #9fbdd6;
}

.brand-foot {
  margin-top: 46px;
  font-size: 12px;
  color: #7fa1bf;
  letter-spacing: 1px;
}

.form-panel {
  flex: 1;
  min-width: 420px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 32px;
  position: relative;
}

.form-card {
  width: 100%;
  max-width: 400px;
  background: #fff;
  border-radius: 20px;
  padding: 38px 34px 30px;
  box-shadow: 0 18px 50px rgba(15, 42, 71, 0.12);
  border: 1px solid rgba(227, 233, 241, 0.8);
}

.form-head h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 800;
  color: #15263a;
}

.form-head p {
  margin: 8px 0 26px;
  font-size: 13px;
  color: #7b8a9c;
}

.submit-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 4px;
  border-radius: 10px;
  background: linear-gradient(90deg, #1f6fb2, #0f9b8e);
  border: none;
}

.submit-btn:hover {
  opacity: 0.92;
  background: linear-gradient(90deg, #1a629f, #0c887d);
}

.quick-area {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px dashed #e1e8f0;
}

.quick-title {
  font-size: 12px;
  color: #8a97a8;
  margin-bottom: 12px;
}

.quick-list {
  display: flex;
  flex-direction: column;
  gap: 9px;
}

.quick-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 9px 12px;
  border-radius: 9px;
  border: 1px solid #e3e9f1;
  background: #f8fafc;
  cursor: pointer;
  font-size: 13px;
  color: #33465c;
  transition: all 0.18s ease;
}

.quick-chip:hover {
  transform: translateX(3px);
  border-color: #b9d3e9;
  background: #f0f6fc;
}

.quick-chip.admin .el-icon { color: #1f6fb2; }
.quick-chip.teacher .el-icon { color: #0f9b8e; }
.quick-chip.student .el-icon { color: #d98b1f; }

.copyright {
  position: absolute;
  bottom: 22px;
  font-size: 12px;
  color: #93a1b3;
}

@media (max-width: 900px) {
  .brand-panel {
    display: none;
  }

  .form-panel {
    min-width: 0;
    flex: 1;
    padding: 24px 16px;
  }

  .form-card {
    padding: 30px 22px 24px;
  }
}
</style>