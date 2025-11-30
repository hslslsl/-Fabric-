<template>
  <el-row class="login" type="flex" justify="center" align="middle">
    <el-col
      :xs="14"
      :sm="12"
      :md="10"
      :lg="8"
      :xl="6"
    >
      <el-form
        label-position="left"
        :model="loginForm"
        :rules="rules"
        ref="loginForm"
        label-width="80px"
        class="login-form"
      >
        <div style="height: 80px;text-align: left;" class="login-header">
          <span style="font-size: 30px;" class="login-title">🛡️ 高端食品安全系统</span>
          <span style="font-size: 16px; color: #666; display: block; margin-top: 10px;">Premium Food Safety System</span>
        </div>
        <el-form-item
          label="电话"
          prop="phone"
        >
          <el-input v-model="loginForm.phone"></el-input>
        </el-form-item>
        <el-form-item
          label="密码"
          prop="password"
        >
          <el-input
            type="password"
            v-model="loginForm.password"
          ></el-input>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            @click="submitForm"
            icon="el-icon-key"
            class="login-btn"
          >🔐 登录</el-button>
          <el-button @click="resetForm('loginForm')" icon="el-icon-refresh">🔄 重置</el-button>
        </el-form-item>
      </el-form>
    </el-col>
  </el-row>
</template>

<script>

import axios from 'axios'
export default {

  data () {
		var checkPhone = (rule, value, callback) => {
		  const phoneReg = /^1[3|4|5|7|8][0-9]{9}$/
		  if (!value) {
		    return callback(new Error('电话号码不能为空'))
		  }
		  setTimeout(() => {
		    // Number.isInteger是es6验证数字是否为整数的方法,但是我实际用的时候输入的数字总是识别成字符串
		    // 所以我就在前面加了一个+实现隐式转换

		    if (!Number.isInteger(+value)) {
		      callback(new Error('请输入数字值'))
		    } else {
		      if (phoneReg.test(value)) {
		        callback()
		      } else {
		        callback(new Error('电话号码格式不正确'))
		      }
		    }
		  }, 100)
		}
    return {
      // 表单数据
      loginForm: {
        phone: '',
        password: ''
      },
      paccount:'',
      saccount:'',
      taccount:'',
			user:'',
			familyTouPic:'',
			familyPhone:'',
			oldId:'',
      customer:'',
      customerId:'',
      customerPhone:'',
      // 表单验证规则
      rules: {
        phone: [
				{ required: true, message: '请输入电话', trigger: 'blur' },
			  { validator: checkPhone, trigger: 'blur'}
			],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
        ]
      }
    }
  },
  methods: {
	  resetForm(){
		  this.loginForm.phone=''
		  this.loginForm.password=''
	  },
      submitForm (formName) {
        console.log(formName)
        var _this = this

        axios.post('restful/userLogin/login',
          _this.loginForm,
          {
            headers: {
              'content-type': 'application/json'
            },
            withCredentials: true
	      }).then(function (response) {
					console.log(response)
					if(response.data.users1!=null){
						_this.user=response.data.users1.userName
						console.log("管理员")
						localStorage.setItem('token', true)
						_this.$router.push({ path: '/home' })
					}else if(response.data.family!=null) {
            _this.user = response.data.family.familyName
            _this.familyTouPic = response.data.family.familyTouPic
            _this.familyPhone = response.data.family.familyPhone
            _this.oldId = response.data.family.oldId
            console.log("家属")
            console.log(_this.oldId)
            console.log(_this.familyTouPic + '----' + _this.familyPhone + '====' + _this.oldId)
            localStorage.setItem('oldIdfamily', _this.oldId)
            localStorage.setItem('familyPhone', _this.familyPhone)
            localStorage.setItem('familyTouPic', _this.familyTouPic)
            localStorage.setItem('token', true)
            _this.$router.push({path: '/familyHome'})
					}else if(response.data.produce!=null) {
            _this.user = response.data.produce.pname
            _this.paccount = response.data.produce.paccount
            console.log("生产商")
            localStorage.setItem('pname', _this.pname)
            localStorage.setItem('paccount', _this.paccount)
            localStorage.setItem('token', true)
            localStorage.setItem('user_produce', _this.user)
            _this.$router.push({path: '/produceHome'})
          }else if(response.data.transport!=null) {
					  console.log(response.data)
            _this.user = response.data.transport.tname
            _this.taccount = response.data.transport.taccount
            console.log("运输商")
            localStorage.setItem('tname', _this.tname)
            localStorage.setItem('taccount', _this.taccount)
            localStorage.setItem('token', true)
            localStorage.setItem('user_transport', _this.user)
            _this.$router.push({path: '/transportHome'})
          }else if(response.data.sale!=null) {
            _this.user = response.data.sale.sname
            _this.saccount = response.data.sale.saccount
            console.log("运输商")
            localStorage.setItem('sname', _this.sname)
            localStorage.setItem('saccount', _this.saccount)
            localStorage.setItem('token', true)
            localStorage.setItem('user_sale', _this.user)
            _this.$router.push({path: '/saleHome'})
          }
					else{
            _this.user=response.data.customer.customerName
            _this.customerPhone=response.data.customer.customerPhone
            _this.customerId=response.data.customer.customerId
            // _this.oldId=response.data.family.oldId
            console.log("护士===")
            console.log(_this.customerId)
            // console.log(_this.oldId)
            // console.log(_this.familyTouPic+'----'+_this.familyPhone+'===='+_this.oldId)
            localStorage.setItem('customerId', _this.customerId)
            localStorage.setItem('customerPhone', _this.customerPhone)
            // localStorage.setItem('familyTouPic', _this.familyTouPic)
            localStorage.setItem('token', true)
            _this.$router.push({ path: '/customerHome' })
          }
					localStorage.setItem('user_name', _this.user)

	  console.log(response.data.returnCode+'返回')
	    })
	      .catch(function (error) {
	        console.log(error)
	      })

    }
  }
}
</script>

<style scoped>
.login {
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  animation: gradientShift 10s ease infinite;
}

@keyframes gradientShift {
  0% {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }
  50% {
    background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
  }
  100% {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }
}

.login-header {
  text-align: center !important;
  margin-bottom: 30px;
}

.login-title {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-weight: bold;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
  animation: titleGlow 2s ease-in-out infinite alternate;
}

@keyframes titleGlow {
  from {
    text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
  }
  to {
    text-shadow: 2px 2px 8px rgba(102, 126, 234, 0.3);
  }
}

.login-form {
  padding: 40px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  animation: slideInUp 0.8s ease-out;
  min-width: 400px;
}

@keyframes slideInUp {
  from {
    transform: translateY(50px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.login-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 25px;
  padding: 12px 30px;
  font-weight: bold;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.6);
}
</style>
