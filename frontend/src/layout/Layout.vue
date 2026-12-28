<template>
  <div class="layout-root">
    <!-- 桌面端侧边栏 -->
    <aside v-if="!isMobile" class="sidebar" :class="{ collapsed: collapsed }">
      <div class="brand" @click="goHome">
        <div class="brand-logo">G</div>
        <transition name="fade">
          <div v-if="!collapsed" class="brand-text">
            <div class="brand-title">大学成绩管理系统</div>
            <div class="brand-sub">Grade Management</div>
          </div>
        </transition>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="collapsed"
        :collapse-transition="false"
        background-color="transparent"
        text-color="#c4d4e6"
        active-text-color="#ffffff"
        class="side-menu"
        router
      >
        <el-menu-item v-for="item in menus" :key="item.path" :index="'/' + item.path">
          <el-icon><component :is="item.meta.icon" /></el-icon>
          <template #title>{{ item.meta.title }}</template>
        </el-menu-item>
      </el-menu>
      <div v-if="!collapsed" class="sidebar-footer">
        <div class="dot"></div>
        <span>2026-2027 学年 · 教务演示</span>
      </div>
    </aside>

    <!-- 移动端抽屉菜单 -->
    <el-drawer v-model="drawerVisible" direction="ltr" size="240px" :with-header="false" class="mobile-drawer">
      <div class="drawer-inner">
        <div class="brand">
          <div class="brand-logo">G</div>
          <div class="brand-text">
            <div class="brand-title">大学成绩管理系统</div>
            <div class="brand-sub">Grade Management</div>
          </div>
        </div>
        <el-menu
          :default-active="activeMenu"
          background-color="transparent"
          text-color="#c4d4e6"
          active-text-color="#ffffff"
          class="side-menu"
          router
          @select="drawerVisible = false"
        >
          <el-menu-item v-for="item in menus" :key="item.path" :index="'/' + item.path">
            <el-icon><component :is="item.meta.icon" /></el-icon>
            <template #title>{{ item.meta.title }}</template>
          </el-menu-item>
        </el-menu>
      </div>
    </el-drawer>

    <div class="main-area">
      <header class="topbar">
        <div class="topbar-left">
          <button class="icon-btn" @click="toggleMenu" :title="isMobile ? '打开菜单' : '折叠菜单'">
            <el-icon size="20"><Expand v-if="collapsed || isMobile" /><Fold v-else /></el-icon>
          </button>
          <div class="page-title">
            <span class="title">{{ route.meta.title }}</span>
            <span class="crumb">首页 / {{ route.meta.title }}</span>
          </div>
        </div>
        <div class="topbar-right">
          <el-tag v-if="currentSemester && userStore.isStudent" effect="plain" round class="semester-tag">
            <el-icon style="margin-right: 4px"><Calendar /></el-icon>{{ currentSemester.name }}
          </el-tag>
          <el-dropdown trigger="click" @command="onCommand">
            <div class="user-chip">
              <div class="avatar" :style="{ background: roleColor }">{{ avatarText }}</div>
              <div class="user-meta">
                <div class="name">{{ userStore.displayName }}</div>
                <div class="role">{{ roleText }}</div>
              </div>
              <el-icon class="arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile" :icon="User">个人中心</el-dropdown-item>
                <el-dropdown-item command="password" :icon="Lock">修改密码</el-dropdown-item>
                <el-dropdown-item divided command="logout" :icon="SwitchButton">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="content">
        <router-view v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" :key="route.fullPath" />
          </transition>
        </router-view>
      </main>
    </div>

    <!-- 修改密码弹窗 -->
    <el-dialog v-model="pwdVisible" title="修改密码" width="420px" align-center>
      <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="88px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="6-20位新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirm">
          <el-input v-model="pwdForm.confirm" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" :loading="pwdLoading" @click="submitPwd">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Lock, SwitchButton } from '@element-plus/icons-vue'
import request from '@/api/request'
import { useUserStore } from '@/stores/user'
import { homeOf, menuRoutes } from '@/router'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isMobile = ref(window.innerWidth <= 768)
const collapsed = ref(false)
const drawerVisible = ref(false)
const currentSemester = ref(null)

const roleText = computed(() => ({ ADMIN: '系统管理员', TEACHER: '教师', STUDENT: '学生' }[userStore.role] || ''))
const roleColor = computed(() => ({ ADMIN: '#1f6fb2', TEACHER: '#0f9b8e', STUDENT: '#d98b1f' }[userStore.role] || '#1f6fb2'))
const avatarText = computed(() => (userStore.displayName || 'U').slice(0, 1))
const menus = computed(() => menuRoutes.filter((r) => !r.meta.hidden && r.meta.roles.includes(userStore.role)))
const activeMenu = computed(() => route.meta.activeMenu || route.path)

function onResize() {
  isMobile.value = window.innerWidth <= 768
}

function toggleMenu() {
  if (isMobile.value) {
    drawerVisible.value = true
  } else {
    collapsed.value = !collapsed.value
  }
}

function goHome() {
  router.push(homeOf(userStore.role))
}

function onCommand(cmd) {
  if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'password') {
    pwdVisible.value = true
  } else if (cmd === 'logout') {
    ElMessageBox.confirm('确定要退出当前账号吗？', '退出登录', { type: 'warning' })
      .then(() => {
        userStore.logout()
        router.push('/login')
        ElMessage.success('已安全退出')
      })
      .catch(() => {})
  }
}

// ---------------- 修改密码 ----------------
const pwdVisible = ref(false)
const pwdLoading = ref(false)
const pwdFormRef = ref(null)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, cb) => {
        if (value !== pwdForm.newPassword) cb(new Error('两次输入的密码不一致'))
        else cb()
      },
      trigger: 'blur'
    }
  ]
}

async function submitPwd() {
  await pwdFormRef.value.validate()
  pwdLoading.value = true
  try {
    await request.put('/auth/password', { oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    pwdVisible.value = false
    userStore.logout()
    router.push('/login')
  } finally {
    pwdLoading.value = false
  }
}

onMounted(async () => {
  window.addEventListener('resize', onResize)
  try {
    await userStore.fetchInfo()
    const res = await request.get('/common/current-semester')
    currentSemester.value = res.data
  } catch (e) {
    // 忽略初始化异常
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
})
</script>

<style scoped>
.layout-root {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background: var(--gms-bg);
}

.sidebar {
  width: 236px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, var(--gms-sidebar) 0%, var(--gms-sidebar-deep) 100%);
  color: #fff;
  transition: width 0.25s ease;
  overflow: hidden;
}

.sidebar.collapsed {
  width: 68px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 20px 16px 18px;
  cursor: pointer;
  white-space: nowrap;
}

.brand-logo {
  width: 38px;
  height: 38px;
  border-radius: 11px;
  background: linear-gradient(135deg, #2f8fd8, #0f9b8e);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 20px;
  color: #fff;
  flex-shrink: 0;
  box-shadow: 0 4px 14px rgba(15, 155, 142, 0.35);
}

.brand-title {
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.brand-sub {
  font-size: 11px;
  color: #8fa9c4;
  margin-top: 2px;
  letter-spacing: 0.6px;
}

.side-menu {
  flex: 1;
  border-right: none !important;
  overflow-y: auto;
  padding: 6px 10px;
}

.side-menu :deep(.el-menu-item) {
  height: 46px;
  line-height: 46px;
  border-radius: 10px;
  margin-bottom: 4px;
  font-size: 14px;
}

.side-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.08) !important;
}

.side-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(47, 143, 216, 0.95), rgba(15, 155, 142, 0.85)) !important;
  box-shadow: 0 6px 16px rgba(15, 155, 142, 0.3);
  font-weight: 600;
}

.side-menu.el-menu--collapse {
  padding: 6px 8px;
}

.sidebar-footer {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 18px;
  font-size: 12px;
  color: #7e99b5;
  white-space: nowrap;
}

.sidebar-footer .dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #2fd4a7;
  box-shadow: 0 0 8px #2fd4a7;
}

.main-area {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.topbar {
  height: 64px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 22px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid var(--gms-border);
  gap: 12px;
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.icon-btn {
  width: 38px;
  height: 38px;
  border: none;
  border-radius: 10px;
  background: #eef3f9;
  color: #40536a;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s;
}

.icon-btn:hover {
  background: #e0ebf6;
}

.page-title {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.page-title .title {
  font-size: 16px;
  font-weight: 700;
  color: var(--gms-text);
  white-space: nowrap;
}

.page-title .crumb {
  font-size: 12px;
  color: #93a1b3;
  margin-top: 2px;
  white-space: nowrap;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-shrink: 0;
}

.semester-tag {
  background: #e9f6f4 !important;
  color: #0d8579 !important;
  border-color: #bfe6e0 !important;
  font-weight: 600;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 5px 10px 5px 6px;
  border-radius: 12px;
  cursor: pointer;
  transition: background 0.2s;
}

.user-chip:hover {
  background: #eef3f9;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 15px;
}

.user-meta .name {
  font-size: 14px;
  font-weight: 600;
  line-height: 1.2;
}

.user-meta .role {
  font-size: 12px;
  color: #8a97a8;
  margin-top: 2px;
}

.user-chip .arrow {
  color: #8a97a8;
}

.content {
  flex: 1;
  overflow-y: auto;
  padding: 20px 22px 28px;
}

/* 移动端抽屉 */
.drawer-inner {
  height: 100%;
  background: linear-gradient(180deg, var(--gms-sidebar) 0%, var(--gms-sidebar-deep) 100%);
  display: flex;
  flex-direction: column;
  padding: 0 0 12px;
}

.drawer-inner .brand {
  color: #fff;
}

.mobile-drawer :deep(.el-drawer__body) {
  padding: 0;
}

.page-enter-active,
.page-leave-active {
  transition: opacity 0.18s ease, transform 0.18s ease;
}

.page-enter-from {
  opacity: 0;
  transform: translateY(8px);
}

.page-leave-to {
  opacity: 0;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 768px) {
  .topbar {
    padding: 0 12px;
    height: 58px;
  }

  .page-title .crumb,
  .user-meta,
  .user-chip .arrow {
    display: none;
  }

  .content {
    padding: 14px 12px 22px;
  }
}
</style>