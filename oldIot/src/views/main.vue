<template>
  <div class="home_main">
    <el-container>
      <el-main>
        <el-row>
          <div class="page-header">
            <span class="header-title">在售商品列表</span>
          </div>
        </el-row>

        <transition-group name="list" tag="div" class="product-list">
          <div v-for="(item, index) in saleProducts" :key="index" class="product-card-container" :style="{ animationDelay: index * 0.1 + 's' }">
            <el-card shadow="hover" class="product-card">
              <div class="card-content">
                <div class="card-image">
                  <img v-if="item.imageUrl" :src="item.imageUrl" :alt="item.gname" class="product-img">
                  <div v-else class="no-image">暂无图片</div>
                </div>
                <div class="card-info">
                  <div class="info-row primary">
                    <span class="label">商品名称：</span>
                    <span class="value highlight">{{ item.gname }}</span>
                  </div>
                  <div class="info-row">
                    <span class="label">商品ID：</span>
                    <span class="value">{{ item.traid }}</span>
                  </div>
                  <div class="info-row">
                    <span class="label">销售商：</span>
                    <span class="value">{{ item.sname }}</span>
                  </div>
                  <div class="info-row">
                    <span class="label">销售地址：</span>
                    <span class="value">{{ item.saddress }}</span>
                  </div>
                  <div class="info-row">
                    <span class="label">销售时间：</span>
                    <span class="value">{{ item.stime }}</span>
                  </div>
                </div>
              </div>
            </el-card>
          </div>
        </transition-group>
      </el-main>
    </el-container>
  </div>
</template>

<style scoped>
  .home_main {
    padding: 20px;
    background-color: #f5f7fa;
    min-height: 100vh;
  }

  .page-header {
    margin-bottom: 20px;
    border-bottom: 2px solid #409EFF;
    padding-bottom: 10px;
  }

  .header-title {
    font-size: 24px;
    font-weight: bold;
    color: #303133;
  }

  .product-list {
    display: flex;
    flex-direction: column;
    gap: 15px;
  }

  .product-card-container {
    opacity: 0;
    animation: slideUp 0.5s ease-out forwards;
  }

  .product-card {
    border-radius: 10px;
    border: none;
    transition: transform 0.3s, box-shadow 0.3s;
  }

  .product-card:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }

  .card-content {
    display: flex;
    align-items: center;
  }

  .card-image {
    width: 120px;
    height: 120px;
    flex-shrink: 0;
    margin-right: 20px;
    border-radius: 8px;
    overflow: hidden;
    background-color: #eef1f6;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .product-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .no-image {
    color: #909399;
    font-size: 14px;
  }

  .card-info {
    flex-grow: 1;
    display: flex;
    flex-direction: column;
    justify-content: center;
  }

  .info-row {
    margin-bottom: 8px;
    font-size: 14px;
    color: #606266;
  }

  .info-row.primary {
    margin-bottom: 12px;
  }

  .label {
    font-weight: bold;
    color: #909399;
    margin-right: 5px;
  }

  .value {
    color: #303133;
  }

  .value.highlight {
    font-size: 18px;
    color: #409EFF;
    font-weight: bold;
  }

  @keyframes slideUp {
    from {
      opacity: 0;
      transform: translateY(20px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }
</style>
<script>

	import axios from 'axios'

export default {
	created () {
		// let myChart = this.$echarts.init(document.getElementById('myChart'))
		console.log('---')
		// this.searchOlds()
		// this.getCount()
		// this.seachPicShow()
		this.getSaleProducts()
		// this.searchposition()

		console.log('---')
	// this.drawLine()
	},
	methods: {
		getSaleProducts() {
			var _this = this
			axios.post('restful/trace/findSaleProducts', {}, {
				headers: {
					'content-type': 'application/json'
				},
				withCredentials: true
			}).then(function (response) {
				console.log(response)
				var products = (response && response.data && response.data.saleProducts) || []
				_this.saleProducts = products
				// Process images
				for(var i=0; i<_this.saleProducts.length; i++){
					 if(_this.saleProducts[i].gimage){
						 _this.saleProducts[i].imageUrl = 'http://localhost:9999/restful/image/download?name=' + _this.saleProducts[i].gimage
					 }
				}
			}).catch(function (error) {
				console.log(error)
			})
		},
      handleEdit(index, row) {

        console.log(index, row);
				 // this.$router.push({path: '/text'})
				var nametwo = row.title
				var textMain = row.textmain
				this.$router.push({
					path: '/text',
					query: {
						nametwo: nametwo,
						textMain: textMain
					}
				})
      },
	  open(){

	  },
	  handleSizeChange (val) {
	    console.log(`每页 ${val} 条`)
	    this.pageSize = val
	  },
	  handleCurrentChange (val) {
	    console.log(`当前页: ${val}`)
	    this.currentPage = val
	  },
	  changePage (val) {
	    console.log(`当前页: ${val}`)
	    this.currentPage = val
	  },
	  getDetail(row, column, event){
		  console.log(row, column, event)
		  var textId = row.textId
		  var picId = row.picId
		  console.log('-------------------------------')
		  this.$router.push({
		  	path: '/textMainUser',
		  	query: {
		  		textId: textId,
		  		picId: picId
		  	}
		  })
	  },
      handleDelete(index, row) {
        console.log(index, row);
      },

			addtext(){
				this.$router.push('/text')
			},

    },
  data() {
    return {
      saleProducts: [],
      imgList:[]
    };
  }
}
</script>
