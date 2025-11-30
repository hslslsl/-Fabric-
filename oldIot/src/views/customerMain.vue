<template>
  <div class="home_main">
			
			<el-container>
				
				
	  	<el-header style="height: 400px;">
	  		<el-carousel :interval="4000" type="card" height="350px" arrow="never">
				<el-carousel-item v-for="(img,index) in imgList" :key="index">
				  <img v-bind:src="img.url">
				</el-carousel-item>
			  </el-carousel>
		  </el-header>
  <el-main>
    <div class="sale-section" style="position: relative; z-index: 10; min-height: 200px; background-color: #fff; padding: 10px;">
      <div class="sale-title">到达销售商的商品 (共 {{ saleProducts.length }} 件)</div>
      <el-row :gutter="16">
        <el-col :span="6" v-for="p in saleProducts" :key="p.traid">
          <el-card class="sale-card" shadow="hover" @click="openProduct(p)">
            <img v-if="p.gimage" :src="'/restful/image/download?name='+p.gimage" class="image" style="height: 150px; object-fit: cover;">
            <div v-else style="height: 150px; background-color: #f0f0f0; display: flex; align-items: center; justify-content: center; color: #999;">无图片</div>
            <div style="padding: 14px;">
              <div class="sale-card-name">{{ p.gname || '未命名商品' }}</div>
              <div class="sale-card-id">ID：{{ p.traid }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <el-empty v-if="!saleProducts.length" description="暂无到达销售商的商品"></el-empty>
    </div>
      
		  <el-row type="flex" >
		  	<span style="margin-left: 30px;font-weight: bold;padding-top: 8px;margin-right: 50px;">公告动态</span>
		  	
		  	<!-- <el-col :span="8">
		  		<el-input
		  			placeholder="请输入搜索内容"
		  			v-model="searchText"
		  			class="input-with-select">
		  			<el-button
		  				slot="append"
		  				icon="el-icon-search"
		  				@click="searchOlds"></el-button>
		  		</el-input>
		  	</el-col> -->
			
			
		  </el-row>
		  
		  <!--表格-->
		  <el-table
		  :data="tableData.slice((currentPage-1)*pageSize,currentPage*pageSize)"
		  @row-click="getDetail"
		  style="width: 100%">
		  <el-table-column
		  label=" "
		  	type="index">
		  </el-table-column>
		  <el-table-column
		  	label=" "
		  	width="180"
		  	prop="title">
		  </el-table-column>
		  <el-table-column
		  	label=""
		  	width="180"
		  	prop="time">
		  </el-table-column>
		  
		  <el-table-column label="">
		  	
		  </el-table-column>
		  </el-table>
		  <!-- start 分页 -->
		  <div style="margin-top: 10px;text-align: center">
		    <el-pagination
		      @size-change="handleSizeChange"
		      @current-change="changePage"
		      :current-page.sync="currentPage"
		      :page-size="pageSize"
		      layout="total, sizes, prev, pager, next, jumper"
		      :total="total">
		    </el-pagination>
		  </div>
		  <!-- end 分页 -->
	  </el-main>
	</el-container>
  </div>
</template>
<style scoped>
	.time {
    font-size: 13px;
    color: #999;
  }
  
  .bottom {
    margin-top: 13px;
    line-height: 12px;
  }

  .button {
    padding: 0;
    float: right;
  }

  .image {
    width: 100%;
    display: block;
  }

  .clearfix:before,
  .clearfix:after {
      display: table;
      content: "";
  }
  
  .clearfix:after {
      clear: both
  }
  
  /* 轮播图 */
  .el-carousel__item h3 {
    color: #475669;
    font-size: 14px;
    opacity: 0.75;
    line-height: 200px;
    margin: 0;
  }
  
  .el-carousel__item:nth-child(2n) {
    /* background-color: #99a9bf; */
  }
  
  .el-carousel__item:nth-child(2n+1) {
    /* background-color: #d3dce6; */
  }
  .sale-section{ margin-top: 20px; }
  .sale-title{ font-size:16px; font-weight:bold; color:#8e44ad; margin-bottom:12px; }
  .sale-card{ cursor: pointer; border: 1px solid #EDE7F6; }
  .sale-card-name{ font-weight: 600; color: #4A148C; }
  .sale-card-id{ font-size: 12px; color: #6A1B9A; }
</style>
<script>
	
	import axios from 'axios'
	
export default {
	created () {
		// let myChart = this.$echarts.init(document.getElementById('myChart'))
		console.log('---')
		this.searchOlds()
		this.seachPicShow()
		this.fetchSaleProducts()
		console.log('---')
	// this.drawLine()
	},
	methods: {
      handleEdit(index, row) {
				
        console.log(index, row);
				 // this.$router.push({path: '/text'})
				var nametwo = row.title
				var textMain = row.textmain
				console.log('-------------------------------')
				console.log(nametwo+'----'+textMain)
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
		  // Simplified detail view if needed, or remove
	  },
      handleDelete(index, row) {
        console.log(index, row);
      },
		openProduct (p) {
			this.$alert('生产商：' + (p.pname || '未知') + '\n生产日期：' + (p.ptime || '未知'), '商品详情', {
				confirmButtonText: '知道了'
			})
		},
		fetchSaleProducts () {
			var _this = this
			axios.post('restful/trace/findSaleProducts', {}, { headers: { 'content-type': 'application/json' }, withCredentials: true })
				.then(function (response) {
					console.log('findSaleProducts response:', response && response.data)
					var list = response.data.saleProducts || []
					_this.saleProducts = list.map(function (t) { return { traid: t.traid, gname: t.gname, pname: t.pname, ptime: t.ptime, gimage: t.gimage } })
					console.log('saleProducts length:', _this.saleProducts.length)
				}).catch(function (error) { console.log('findSaleProducts error:', error); _this.saleProducts = [] })
		},
	  seachPicShow(){
		  console.log("进入主页")
		  var _this=this
		  
		  axios.post('restful/picshow/select',{},
		  {
		  	headers: {
		  		'content-type': 'application/json'
		  	},
		  	withCredentials: true
		  }).then(function (response) {
			  console.log(response)
			  console.log('获取主页图片')
		  _this.imgList = response.data.picShows || []
		  console.log(_this.imgList)
		  for(var i=0;i<_this.imgList.length;i++){
		  	// _this.imgList[i].url = 'http://47.106.37.197:9110/'+_this.imgList[i].picName
			// _this.imgList[i].url = require("@/assets/img/"+_this.imgList[i].picName)
			_this.imgList[i].url = 'http://localhost:9110/'+_this.imgList[i].picName
		  	console.log('图片地址')
		  	console.log(_this.imgList[i].url)
		  }
		  
		  })
		  .catch(function (error) {
		  	console.log(error)
		  })
	  },
			addtext(){
				this.$router.push('/text')
			},
			searchOlds(){
				var _this=this
				
				var params = {
					'title': _this.searchText
				}
				console.log(params)
				axios.post('restful/text/select',params,
				{
					headers: {
						'content-type': 'application/json'
					},
					withCredentials: true
			}).then(function (response) {
			var texts = (response && response.data && response.data.texts) || []
			console.log(response)
			_this.tableData = texts
			_this.total = texts.length
			})
				.catch(function (error) {
					console.log(error)
				})
			}
			
			
    },
  data() {
    return {
	  tableData: [{
	  	time: '2016-05-02',
	  	title: '公告1',
	  	textmain: '内容1'
	  }, {
	  	time: '2016-05-04',
	  	title: '公告2',
	  	textmain: '内容2'
	  }],
		searchText: '', // 查询内容
		total: 0,
		pageSize: 10,
		currentPage: 1,
		imgList:[],
		saleProducts: []
    };
  }
}
</script>