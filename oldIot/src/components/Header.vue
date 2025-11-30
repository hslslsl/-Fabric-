<template>
    <el-header class="home-header" height="120px">
      <el-row>
        <el-col :span="3">
          <div class="home_logo">
            <i class="el-icon-shield"></i> 食品安全
          </div>
        </el-col>
        <el-col :span="16">
          <h3 class="system-title">
            <span class="title-icon">🛡️</span>
            高端食品安全系统
            <span class="subtitle">Premium Food Safety System</span>
          </h3>
        </el-col>
				<el-col :span="3" class="user">
          <span class="welcome">欢迎使用</span>
				  <span class="username">{{login_username}}</span>
				</el-col>
        <el-col :span="2" class="logout-desc">
          <a href="javascript:;" class="logout" @click.prevent="logout">
            <i class="el-icon-switch-button"></i> 退出
          </a>
        </el-col>
      </el-row>
    </el-header>
</template>

<script>
export default {
  name: 'navTop',
	data () {
	  return {
	    login_username: ''
	  }
	},
	created () {
	  this.login_username=localStorage.getItem('user_name')
    console.log("header")
    console.log(this.login_username)
    console.log("header")
	},
  methods: {
		open() {
        const h = this.$createElement;

        this.$notify({
          title: '标题名称',
          message: h('i', { style: 'color: teal'}, '这是提示文案这是提示文案这是提示文案这是提示文案这是提示文案这是提示文案这是提示文案这是提示文案')
        });
      },
    // 退出
    logout () {
      // 弹出确认对话框
      this.$confirm('是否确定退出?', '温馨提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          // 点击确定按钮
          this.$message({
            type: 'success',
            message: '退出成功'
          })

					this.$store.commit('clear_tabs', '/login')
          // 退出后，要跳转到登录页面
          this.$router.push('/login')
					localStorage.clear();
          // 移除token
          // localStorage.removeItem('token')
        })
        .catch(() => {
          // 点击取消按钮
          this.$message({
            type: 'info',
            message: '取消退出'
          })
        })
    }
  }

}
</script>

<style scoped>
.header{
    background-color: rgb(85, 201, 236);
    height: 60px;
}
.home-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  animation: slideInDown 0.6s ease-out;
  height: 120px;
}

@keyframes slideInDown {
  from {
    transform: translateY(-100%);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.home-header .home_logo{
  font-weight: bold;
  font-size: 24px;
  color: #fff;
  line-height: 120px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
  animation: fadeInLeft 0.8s ease-out;
}

@keyframes fadeInLeft {
  from {
    transform: translateX(-50px);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

.home-header .system-title {
  height: 120px;
  text-align: center;
  font-size: 26px;
  color: #fff;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
  animation: fadeInUp 0.8s ease-out;
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
}

@keyframes fadeInUp {
  from {
    transform: translateY(30px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.title-icon {
  font-size: 32px;
  margin-bottom: 4px;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
  100% {
    transform: scale(1);
  }
}

.subtitle {
  display: block;
  font-size: 14px;
  line-height: 18px;
  opacity: 0.9;
  font-weight: normal;
}

.home-header .logout-desc {
  line-height: 120px;
  font-weight: bold;
  color: #fff;
  animation: fadeInRight 0.8s ease-out;
}

@keyframes fadeInRight {
  from {
    transform: translateX(50px);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

.home-header .logout-desc .logout {
  color: #fff;
  text-decoration: none;
  padding: 8px 16px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.home-header .logout-desc .logout:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.username{
	line-height: 120px;
  font-size: 14px;
  font-weight: bold;
  color: #fff;
  animation: fadeInRight 0.8s ease-out;
}
.welcome{
	line-height: 120px;
  font-size: 16px;
  font-weight: bold;
  color: #fff;
  margin-right: 8px;
  animation: fadeInRight 0.8s ease-out;
}
</style>
