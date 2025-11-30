<template>
  <div class="roles premium-food-safety">
    <div class="sys-research">
      <el-row class="row-search">
        <el-col :span="10">
          <el-input
            placeholder="请输入产品ID"
            v-model="searchTraId"
            class="input-with-select">
            <el-button
              slot="append"
              icon="el-icon-search"
              @click="queryTrace"></el-button>
          </el-input>
        </el-col>
      </el-row>
    </div>

    <el-card class="trace-card" shadow="hover" v-if="trace">
      <div class="trace-header">
        <div class="trace-title">{{ trace.gname || '未命名商品' }}</div>
        <div>
          <el-button type="primary" size="mini" @click="showQr(trace)">显示二维码</el-button>
          <el-button type="success" size="mini" style="margin-left:8px;" @click="verifyOnChain(trace)">链上校验</el-button>
        </div>
      </div>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-descriptions title="生产信息" :column="1" border>
            <el-descriptions-item label="生产商">{{ trace.pname }}</el-descriptions-item>
            <el-descriptions-item label="生产地址">{{ trace.paddress }}</el-descriptions-item>
            <el-descriptions-item label="生产时间">{{ trace.ptime }}</el-descriptions-item>
            <el-descriptions-item label="负责人">{{ trace.pperson }}</el-descriptions-item>
          </el-descriptions>
        </el-col>
        <el-col :span="8">
          <el-descriptions title="运输信息" :column="1" border>
            <el-descriptions-item label="运输商">{{ trace.tname }}</el-descriptions-item>
            <el-descriptions-item label="出发地">{{ trace.tbeginaddress }}</el-descriptions-item>
            <el-descriptions-item label="目的地">{{ trace.tarriveaddress }}</el-descriptions-item>
            <el-descriptions-item label="负责人">{{ trace.tperson }}</el-descriptions-item>
          </el-descriptions>
        </el-col>
        <el-col :span="8">
          <el-descriptions title="销售信息" :column="1" border>
            <el-descriptions-item label="销售商">{{ trace.sname }}</el-descriptions-item>
            <el-descriptions-item label="销售点">{{ trace.saddress }}</el-descriptions-item>
            <el-descriptions-item label="销售时间">{{ trace.stime }}</el-descriptions-item>
            <el-descriptions-item label="销售人">{{ trace.sperson }}</el-descriptions-item>
          </el-descriptions>
        </el-col>
      </el-row>
    </el-card>

    <el-empty v-else description="请输入产品ID进行查询"></el-empty>

    <el-dialog title="商品二维码" :visible.sync="qrDialogVisible" width="320px">
      <div style="text-align:center">
        <img :src="qrSrc" alt="二维码" style="width:240px;height:240px"/>
        <div style="margin-top:8px;font-size:12px;color:#666">{{ currentQrText }}</div>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="qrDialogVisible=false">关闭</el-button>
      </span>
    </el-dialog>

    <el-dialog title="链上校验结果" :visible.sync="verifyDialogVisible" width="520px">
      <div>
        <div style="margin-bottom:8px;">校验结果：
          <span :style="{color: verifyPassed? '#8e44ad':'#F56C6C'}">{{ verifyPassed? '一致' : '不一致' }}</span>
        </div>
        <div v-if="chainMeta.TID">
          <div>交易ID：{{ chainMeta.TID }}</div>
          <div>交易时间：{{ chainMeta.TTime }}</div>
          <div>是否删除：{{ chainMeta.IsDelete }}</div>
        </div>
        <div v-if="!verifyPassed" style="margin-top:12px;">
          <div style="margin-bottom:6px;">差异项：</div>
          <el-table :data="verifyDiffs" size="mini" border>
            <el-table-column prop="field" label="字段" width="140"></el-table-column>
            <el-table-column prop="db" label="数据库"></el-table-column>
            <el-table-column prop="chain" label="区块链"></el-table-column>
          </el-table>
        </div>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="verifyDialogVisible=false">关闭</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import axios from 'axios'
export default {
  data () {
    return {
      searchTraId: '',
      trace: null,
      qrDialogVisible: false,
      currentQrText: '',
      qrSrc: '',
      verifyDialogVisible: false,
      verifyPassed: false,
      verifyDiffs: [],
      chainMeta: { TID: '', TTime: '', IsDelete: '' }
    }
  },
  methods: {
    queryTrace () {
      var _this = this
      if (!_this.searchTraId) {
        _this.trace = null
        return
      }
      axios.post('restful/trace/findById',
        { 'traid': parseInt(_this.searchTraId) },
        {
          headers: {
            'content-type': 'application/json'
          },
          withCredentials: true
        }).then(function (response) {
        _this.trace = response.data.trace || null
      }).catch(function () {
        _this.trace = null
      })
    },
    showQr (row) {
      var payload = {
        traid: row.traid,
        gname: row.gname,
        pname: row.pname,
        paddress: row.paddress,
        ptime: row.ptime,
        pperson: row.pperson,
        tperson: row.tperson,
        tbeginaddress: row.tbeginaddress,
        tarriveaddress: row.tarriveaddress,
        tname: row.tname,
        sperson: row.sperson,
        stime: row.stime,
        saddress: row.saddress,
        sname: row.sname,
        qrtext: row.qrtext
      }
      var text = JSON.stringify(payload)
      this.currentQrText = text
      this.qrSrc = 'https://api.qrserver.com/v1/create-qr-code/?size=240x240&data=' + encodeURIComponent(text)
      this.qrDialogVisible = true
    },
    verifyOnChain (row) {
      var _this = this
      axios.all([
        axios.post('restful/trace/findById', { 'traid': row.traid }, { headers: { 'content-type': 'application/json' }, withCredentials: true }),
        axios.post('my/sdk/queryAll', { 'familyName': String(row.traid) }, { headers: { 'content-type': 'application/json' }, withCredentials: true })
      ]).then(axios.spread(function (dbResp, chainResp) {
        var dbTrace = dbResp.data.trace || {}
        var traces = chainResp.data.traces || []
        var keys = ['gname','pname','paddress','ptime','pperson','tperson','tbeginaddress','tarriveaddress','tname','sperson','stime','saddress','sname']
        var canon = function (v) {
          if (v === null || v === undefined) return ''
          var s = String(v)
          return s.toLowerCase() === 'null' ? '' : s
        }
        var aggregate = {}
        for (var i = 0; i < traces.length; i++) {
          var t = traces[i] || {}
          for (var k = 0; k < keys.length; k++) {
            var key = keys[k]
            var val = canon(t[key])
            if (val !== '') { aggregate[key] = val }
          }
        }
        var latestIdx = -1
        for (var r = traces.length - 1; r >= 0; r--) {
          var cand = traces[r] || {}
          if (canon(cand.TID) !== '' || canon(cand.TTime) !== '') { latestIdx = r; break }
        }
        var latest = latestIdx >= 0 ? traces[latestIdx] : {}
        _this.chainMeta = { TID: canon(latest.TID), TTime: canon(latest.TTime), IsDelete: canon(latest.IsDelete) }
        var diffs = []
        for (var j = 0; j < keys.length; j++) {
          var f = keys[j]
          var dbVal = canon(dbTrace[f])
          var chainVal = canon(aggregate[f])
          if (dbVal !== chainVal) {
            diffs.push({ field: f, db: dbVal, chain: chainVal })
          }
        }
        _this.verifyDiffs = diffs
        _this.verifyPassed = diffs.length === 0
        _this.verifyDialogVisible = true
      })).catch(function () { _this.verifyDialogVisible = true })
    }
  }
}
</script>

<style scoped>
.premium-food-safety {
  padding: 20px;
}
.trace-card {
  margin-top: 20px;
}
.trace-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}
.trace-title {
  font-size: 18px;
  font-weight: bold;
}
</style>