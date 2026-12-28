<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>个人中心</h2>
        <p>查看个人档案信息，维护联系方式与登录密码</p>
      </div>
    </div>

    <div class="profile-grid">
      <!-- 左：名片 -->
      <div class="gms-card card-id">
        <div class="id-banner">
          <div class="avatar">{{ (user.realName || user.username || '用').slice(0, 1) }}</div>
          <div class="id-name">
            <h3>{{ user.realName || user.username }}</h3>
            <div class="id-tags">
              <el-tag :type="roleTag" effect="light" round size="small">{{ roleText }}</el-tag>
              <span class="username">账号：{{ user.username }}</span>
            </div>
          </div>
        </div>
        <div class="id-list">
          <div class="id-item"><span>性别</span><b>{{ user.gender || '-' }}</b></div>
          <template v-if="user.role === 'STUDENT'">
            <div class="id-item"><span>学号</span><b>{{ user.studentNo || '-' }}</b></div>
            <div class="id-item"><span>学院</span><b>{{ user.collegeName || '-' }}</b></div>
            <div class="id-item"><span>专业</span><b>{{ user.majorName || '-' }}</b></div>
            <div class="id-item"><span>行政班</span><b>{{ user.className || '-' }}</b></div>
          </template>
          <template v-if="user.role === 'TEACHER'">
            <div class="id-item"><span>工号</span><b>{{ user.teacherNo || '-' }}</b></div>
            <div class="id-item"><span>所属学院</span><b>{{ user.collegeName || '-' }}</b></div>
            <div class="id-item"><span>职称</span><b>{{ user.title || '-' }}</b></div>
          </template>
          <template v-if="user.role === 'ADMIN'">
            <div class="id-item"><span>角色说明</span><b>教务管理员 · 拥有全局管理权限</b></div>
          </template>
          <div class="id-item"><span>联系电话</span><b>{{ user.phone || '-' }}</b></div>
          <div class="id-item"><span>电子邮箱</span><b>{{ user.email || '-' }}</b></div>
        </div>
      </div>

      <!-- 右：表单 -->
      <div class="right-col">
        <div class="gms-card">
          <div class="card-head">
            <h3>联系方式</h3>
            <span class="card-sub">更新手机号与邮箱，用于教务通知联系</span>
          </div>
          <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="86px" style="max-width: 460px">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" maxlength="20" />
            </el-form-item>
            <el-form-item label="电子邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" maxlength="60" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="savingProfile" @click="saveProfile">保存资料</el-button>
              <el-button @click="resetProfile">还原</el-button>
            </el-form-item>
          </el-form>
        </div>

        <div class="gms-card">
          <div class="card-head">
            <h3>修改密码</h3>
            <span class="card-sub">修改成功后需重新登录</span>
          </div>
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="86px" style="max-width: 460px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入当前密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="6-20 位新密码" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="savingPwd" @click="changePwd">修改密码</el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api/request'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const user = computed(() => userStore.user || {})
const roleText = computed(() => ({ ADMIN: '教务管理员', TEACHER: '教师', STUDENT: '学生' }[user.value.role] || '用户'))
const roleTag = computed(() => ({ ADMIN: 'danger', TEACHER: 'warning', STUDENT: 'primary' }[user.value.role] || 'info'))

// ---------------- 联系方式 ----------------
const profileFormRef = ref(null)
const savingProfile = ref(false)
const profileForm = reactive({ phone: '', email: '' })
const profileRules = {
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

function resetProfile() {
  profileForm.phone = user.value.phone || ''
  profileForm.email = user.value.email || ''
}

async function saveProfile() {
  await profileFormRef.value.validate()
  savingProfile.value = true
  try {
    await request.put('/auth/profile', { phone: profileForm.phone, email: profileForm.email })
    ElMessage.success('个人资料已更新')
    await userStore.fetchInfo()
  } finally {
    savingProfile.value = false
  }
}

// ---------------- 修改密码 ----------------
const pwdFormRef = ref(null)
const savingPwd = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度须为 6-20 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.newPassword) callback(new Error('两次输入的新密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

async function changePwd() {
  await pwdFormRef.value.validate()
  savingPwd.value = true
  try {
    await request.put('/auth/password', { oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    ElMessage.success('密码修改成功，请使用新密码重新登录')
    userStore.logout()
    router.push('/login')
  } finally {
    savingPwd.value = false
  }
}

onMounted(async () => {
  try {
    await userStore.fetchInfo()
  } catch (e) {
    // 忽略，使用本地缓存
  }
  resetProfile()
})
</script>

<style scoped>
.profile-grid {
  display: grid;
  grid-template-columns: 360px minmax(0, 1fr);
  gap: 16px;
  align-items: start;
}

.id-banner {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-bottom: 16px;
  border-bottom: 1px dashed #dbe5f0;
  margin-bottom: 8px;
}

.avatar {
  width: 58px;
  height: 58px;
  border-radius: 18px;
  background: linear-gradient(135deg, #2f8fd8, #1f6fb2);
  color: #fff;
  font-size: 26px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
}

.id-name h3 {
  margin: 0;
  font-size: 19px;
  font-weight: 700;
  color: #1c2a3a;
}

.id-tags {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 6px;
}

.username {
  font-size: 12.5px;
  color: #8a97a8;
}

.id-list {
  display: flex;
  flex-direction: column;
}

.id-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 11px 2px;
  border-bottom: 1px solid #f0f4f9;
  font-size: 13.5px;
}

.id-item:last-child {
  border-bottom: none;
}

.id-item span {
  color: #8a97a8;
  flex-shrink: 0;
}

.id-item b {
  color: #1c2a3a;
  font-weight: 600;
  text-align: right;
  word-break: break-all;
}

.right-col {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.card-head {
  margin-bottom: 16px;
}

.card-head h3 {
  margin: 0 0 4px;
  font-size: 15px;
  font-weight: 700;
  color: #1c2a3a;
}

.card-sub {
  font-size: 12px;
  color: #8a97a8;
}

@media (max-width: 960px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }
}
</style>