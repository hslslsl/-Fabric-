---
title: 基于Fabric的高端食品安全系统
tags: Fabric
categories: 区块链
description: 开发一个基于Fabric的高端食品安全系统
cover: /img/fabric.png
top_img: /img/top_img.png
copyright_author: 黄思龙
copyright_url: https://hslslsl.github.io
copyright_info: 此文章版權歸作者所有，如有轉載，請註明來自原作者

---

# 基于Fabric的高端食品安全系统

## **项目介绍**

构建一个食品溯源系统

核心目标：实现高端食品在生产、加工、物流、销售各个环节信息的上链与溯源。

具体任务：

(1) 搭建一个包含供应商、加工厂、物流商、零售商的多节点Fabric网络。

(2) 部署食品溯源链码，定义关键数据结构。

(3) 模拟各参与方依次调用链码，更新食品的状态。

(4) 实现一个面向消费者的溯源查询界面，通过扫描商品二维码，即可查看其完整的流转历史。

本项目改自原项目：https://github.com/1123yyr/chainTrace.git

## **环境与工具**

- 操作系统
  - Ubuntu 24.04.1 LTS 用来跑 Fabric 网络、Peer、Orderer、CA
  - Windows 用来做前端开发与日常联调
- 区块链相关
  - Fabric 2.5.14、Fabric-CA 1.5.15
  - Go 1.22.x（链码开发），模块 `fabric-chaincode-go/v2`
- 后端与 SDK
  - OpenJDK 11.0.28
  - Spring Boot 2.1.17.RELEASE（REST 服务）
  - Fabric Java SDK 1.4.6（链上读写）
- 前端
  - Vue 2.5.2、Element-UI 2.5.4、Axios、ECharts
  - Webpack 3 + DevServer，端口 `8087`
  - 代理配置：`/restful -> http://localhost:9999/restful`、`/my -> http://localhost:8081`（见 `oldIot/config/index.js:12–33`）

## **链码解释**

- 设计目标
  - 单条商品记录用一个键保存，键规则如 trace_<traid> ，确保定位简单、更新高效。
  - 相同商品的不同环节信息分次写入链码：生产、运输、销售都调用各自的更新函数；只覆盖传入的非空字段，避免把已有信息抹掉。
  - 查询时返回“规整过”的字段，避免大小写与“null”造成展示脏数据。
- 字段选择
  - 生产段： gname 、 pname 、 paddress 、 ptime 、 pperson
  - 运输段： tname 、 tperson 、 tbeginaddress 、 tarriveaddress
  - 销售段： sname 、 sperson 、 saddress 、 stime
  - 这些字段正好对应前端“差异校验”里对比的集合，见 oldIot/src/views/suyuan.vue:432
- 为什么这样写
  - 用一个结构承载三个环节，更新时只覆盖“有值”的字段：好处是链上只保留真实填写过的信息；坏处是需要前端对空值做规整，我们用统一的 canon() 来归并空值。
  - Key 里带前缀 trace_ ：方便做范围查询（ GetStateByRange("trace_", "trace_z") ）拿所有食品记录。
  - 函数划分为 PutProduce/UpdateTransport/UpdateSale：符合业务流程分段，责权清晰，也便于管控权限（以后可按 Caller 的 MSPID 限制不同函数）。
    链码示例（完整示意，逐句解释写在注释中）

```go
// go: sdk/chaincode/src/basicInfo/
trace.go
package main

import (
  "encoding/json"
  "fmt"
  "strings"

  "github.com/hyperledger/
  fabric-chaincode-go/v2/shim"
  pb "github.com/hyperledger/
  fabric-protos-go-apiv2/peer"
)

// 用一个结构承载全流程字段，方便一次性序
列化和查询展示
type TraceRecord struct {
  Traid          int    
  `json:"traid"`
  Gname          string 
  `json:"gname"`
  Pname          string 
  `json:"pname"`
  Paddress       string 
  `json:"paddress"`
  Ptime          string 
  `json:"ptime"`
  Pperson        string 
  `json:"pperson"`
  Tname          string 
  `json:"tname"`
  Tperson        string 
  `json:"tperson"`
  Tbeginaddress  string 
  `json:"tbeginaddress"`
  Tarriveaddress string 
  `json:"tarriveaddress"`
  Sname          string 
  `json:"sname"`
  Sperson        string 
  `json:"sperson"`
  Saddress       string 
  `json:"saddress"`
  Stime          string 
  `json:"stime"`
}

type TraceCC struct{}

func (t *TraceCC) Init(stub shim.
ChaincodeStubInterface) pb.
Response {
  // Fabric 2.x 推荐无状态 init；如果
  要预置数据可以在这里 PutState
  return shim.Success(nil)
}

func (t *TraceCC) Invoke(stub shim.
ChaincodeStubInterface) pb.
Response {
  fn, args := stub.
  GetFunctionAndParameters()
  switch fn {
  case "PutProduce":
    return t.putProduce(stub, 
    args)       // 首次写入生产段信息
  case "UpdateTransport":
    return t.updateTransport(stub, 
    args)  // 更新运输段信息
  case "UpdateSale":
    return t.updateSale(stub, 
    args)       // 更新销售段信息
  case "QueryById":
    return t.queryById(stub, 
    args)        // 按 ID 查单条
  case "QueryAll":
    return t.queryAll
    (stub)               // 范围查所
    有
  default:
    return shim.Error("unknown 
    function: " + fn)
  }
}

// 统一的空值规整：把 null / 
"null" / "" 都视为没有值，避免覆盖掉已
有信息
func canon(s string) string {
  ss := strings.TrimSpace(strings.
  ToLower(s))
  if ss == "" || ss == "null" {
    return ""
  }
  return s
}

func (t *TraceCC) putProduce(stub 
shim.ChaincodeStubInterface, args 
[]string) pb.Response {
  // args: [traid, gname, pname, 
  paddress, ptime, pperson]
  if len(args) < 6 {
    return shim.Error("invalid 
    args: need 6")
  }
  // key 规则 trace_<id>：简单好用，
  后续 queryAll 可做前缀/范围查询
  key := fmt.Sprintf("trace_%s", 
  args[0])

  // 如果已经有记录，保留已有字段（例如
  之前写过运输段），只覆盖生产段
  old, _ := stub.GetState(key)
  rec := TraceRecord{}
  if len(old) > 0 {
    json.Unmarshal(old, &rec)
  }
  rec.Gname = canon(args[1])
  rec.Pname = canon(args[2])
  rec.Paddress = canon(args[3])
  rec.Ptime = canon(args[4])
  rec.Pperson = canon(args[5])

  b, _ := json.Marshal(rec)
  if err := stub.PutState(key, b); 
  err != nil {
    return shim.Error(err.Error())
  }
  return shim.Success(nil)
}

func (t *TraceCC) updateTransport
(stub shim.ChaincodeStubInterface, 
args []string) pb.Response {
  // args: [traid, tname, tperson, 
  tbeginaddress, tarriveaddress]
  if len(args) < 5 {
    return shim.Error("invalid 
    args: need 5")
  }
  key := fmt.Sprintf("trace_%s", 
  args[0])

  old, _ := stub.GetState(key)
  rec := TraceRecord{}
  if len(old) > 0 {
    json.Unmarshal(old, &rec)
  }
  rec.Tname = canon(args[1])
  rec.Tperson = canon(args[2])
  rec.Tbeginaddress = canon(args
  [3])
  rec.Tarriveaddress = canon(args
  [4])

  b, _ := json.Marshal(rec)
  if err := stub.PutState(key, b); 
  err != nil {
    return shim.Error(err.Error())
  }
  return shim.Success(nil)
}

func (t *TraceCC) updateSale(stub 
shim.ChaincodeStubInterface, args 
[]string) pb.Response {
  // args: [traid, sname, sperson, 
  saddress, stime]
  if len(args) < 5 {
    return shim.Error("invalid 
    args: need 5")
  }
  key := fmt.Sprintf("trace_%s", 
  args[0])

  old, _ := stub.GetState(key)
  rec := TraceRecord{}
  if len(old) > 0 {
    json.Unmarshal(old, &rec)
  }
  rec.Sname = canon(args[1])
  rec.Sperson = canon(args[2])
  rec.Saddress = canon(args[3])
  rec.Stime = canon(args[4])

  b, _ := json.Marshal(rec)
  if err := stub.PutState(key, b); 
  err != nil {
    return shim.Error(err.Error())
  }
  return shim.Success(nil)
}

func (t *TraceCC) queryById(stub 
shim.ChaincodeStubInterface, args 
[]string) pb.Response {
  if len(args) < 1 {
    return shim.Error("need traid")
  }
  key := fmt.Sprintf("trace_%s", 
  args[0])
  b, err := stub.GetState(key)
  if err != nil {
    return shim.Error(err.Error())
  }
  if len(b) == 0 {
    return shim.Error("not found")
  }
  return shim.Success(b)
}

func (t *TraceCC) queryAll(stub 
shim.ChaincodeStubInterface) pb.
Response {
  // 简化：按前缀范围查询；生产环境建议
  用 rich query（CouchDB）+ 索引
  it, err := stub.GetStateByRange
  ("trace_", "trace_\uffff")
  if err != nil {
    return shim.Error(err.Error())
  }
  defer it.Close()

  list := []TraceRecord{}
  for it.HasNext() {
    kv, _ := it.Next()
    rec := TraceRecord{}
    json.Unmarshal(kv.Value, &rec)
    list = append(list, rec)
  }
  b, _ := json.Marshal(list)
  return shim.Success(b)
}

func main() { shim.Start(new
(TraceCC)) }
```

- PutProduce/UpdateTransport/UpdateSale：把对应环节字段用 canon() 清洗后写入；如果记录已存在，先反序列化旧值再覆盖新字段，避免丢失其它环节数据。
- QueryById：返回该商品的完整记录，用于前端“数据库 vs 链上”的对比展示。
- QueryAll：拿所有记录，前端可用来做列表或统计。

## **核心代码**

- 链上校验与差异对比（数据库 vs 链上）功能
  - 功能概述：同时请求数据库与链上数据，做字段规整与聚合，然后逐字段对比，得出差异项列表，弹窗展示交易元信息和对比结果。
  - 代码位置： oldIot/src/views/suyuan.vue:423–465

```js
// js: oldIot/src/views/suyuan.
vue:423–465
verifyOnChain (row) {
  var _this = this
  var traid = row.traid
  axios.all([
    axios.post('restful/trace/
    findById', { 'traid': traid }, 
    { headers: { 'content-type': 
    'application/json' }, 
    withCredentials: true }),
    axios.post('my/sdk/queryAll', 
    { 'familyName': String
    (traid) }, { headers: { 
    'content-type': 'application/
    json' }, withCredentials: 
    true })
  ]).then(axios.spread(function 
  (dbResp, chainResp) {
    var dbTrace = dbResp.data.
    trace || {}
    var traces = chainResp.data.
    traces || []
    var keys = ['gname','pname',
    'paddress','ptime','pperson',
    'tperson','tbeginaddress',
    'tarriveaddress','tname',
    'sperson','stime','saddress',
    'sname']
    var canon = function (v) {
      if (v === null || v === 
      undefined) return ''
      var s = String(v)
      return s.toLowerCase() === 
      'null' ? '' : s
    }
    // 聚合链上数据：从最早到最近，非空
    值覆盖，得到“最新有效值集”
    var aggregate = {}
    for (var i = 0; i < traces.
    length; i++) {
      var t = traces[i] || {}
      for (var k = 0; k < keys.
      length; k++) {
        var key = keys[k]
        var val = canon(t[key])
        if (val !== '') { aggregate
        [key] = val }
      }
    }
    // 提取交易元信息：从后往前找最近一
    次包含 TID/TTime 的记录
    var latestIdx = -1
    for (var r = traces.length - 
    1; r >= 0; r--) {
      var cand = traces[r] || {}
      if (canon(cand.TID) !== 
      '' || canon(cand.TTime) !== 
      '') { latestIdx = r; break }
    }
    var latest = latestIdx >= 0 ? 
    traces[latestIdx] : {}
    _this.chainMeta = {
      TID: canon(latest.TID || 
      latest.tid || latest.txId || 
      latest.txid),
      TTime: canon(latest.TTime || 
      latest.ttime || latest.
      txTime || latest.time),
      IsDelete: canon(latest.
      IsDelete || latest.
      isDelete || latest.deleted)
    }
    // 逐字段对比：只要有不一致，记录到 
    diffs，最后用表格展示
    var diffs = []
    for (var j = 0; j < keys.
    length; j++) {
      var f = keys[j]
      var dbVal = canon(dbTrace[f])
      var chainVal = canon
      (aggregate[f])
      if (dbVal != chainVal) { 
      diffs.push({ field: f, db: 
      dbVal, chain: chainVal }) }
    }
    _this.verifyDiffs = diffs
    _this.verifyPassed = diffs.
    length = 0
    _this.verifyDialogVisible = 
    true
  })).catch(function (error) { 
  console.log(error) })
}
```

- 为什么这么写

  - 两路拉取：数据库保证查询速度与历史；链上保证不可篡改，两者对比更有说服力。
  - 逐字段聚合：链上写入通常是分批次的（先生产、再运输、最后销售），用“覆盖非空值”的方式把最新有效值集聚起来。
  - 交易元信息：为消费者提供“这是链上记录、这是交易时间”，增强可信感。
- 溯源查询“数据库/区块链”数据源切换与查询逻辑

  - 功能概述：根据用户选择的数据源（数据库或区块链），使用不同接口（ restful/... 或 my/sdk/... ）拉取对应数据；当没有输入 traid 时，拉取“全部”，当有 traid 时，拉取“单条并合并链上版本”。
  - 代码位置： oldIot/src/views/suyuan.vue:360–420

```js
// js: oldIot/src/views/suyuan.
vue:360–420（片段，核心分支逻辑）
if (traid) {
  // 选择“区块链”数据源：查链上所有记录
  并规范化元信息
  axios.post('my/sdk/queryAll',
    { 'familyName': String
    (traid) },
    { headers: { 'content-type': 
    'application/json' }, 
    withCredentials: true }
  ).then(function (response) {
    var traces = response.data.
    traces || []
    var normalized = traces.map
    (function (t) {
      return Object.assign({}, t, {
        TID: t.TID || t.tid || t.
        txId || t.txid || '',
        TTime: t.TTime || t.
        ttime || t.txTime || t.
        time || '',
        IsDelete: t.IsDelete || t.
        isDelete || t.deleted || ''
      })
    })
    _this.familyList = normalized
    _this.total = _this.familyList.
    length
  })
} else {
  // 数据库数据源，无 traid：拉取全部
  axios.post('restful/trace/
  findAll', {}, { headers: { 
  'content-type': 'application/
  json' }, withCredentials: true })
    .then(function (response) {
      _this.familyList = response.
      data.findAll
      _this.total = _this.
      familyList.length
    })
}
```

- 核心点
  - 统一了链上返回结构，避免前端处理多种字段名（ tid/txId/txid ， ttime/txTime 等）。
  - 当没有 traid 时，采用数据库的“全部”查询提升速度；当有 traid 时，走链上详细记录做可信展示。

## **部署步骤**

- 拉取示例与二进制

  - `git clone https://github.com/hyperledger/fabric-samples`
  - `cd fabric-samples`
  - 安装脚本（可选）：`curl -sSL https://bit.ly/2ysbiFN | bash -s -- 2.5.14 1.5.15`

- 启动测试网络（带 CA）

  - `cd test-network`
  - 启动：`./network.sh up createChannel -c mychannel -ca`
  - 生成通道并加入 Peer 完毕后，确认 `mychannel` 存在：`docker exec cli peer channel list`

- 准备链码（Go）

  - 把你的链码目录放到服务器（例如 `sdk/chaincode/src/basicInfo`）

  - 打包：

    ```bash
    peer lifecycle chaincode package trace.tar.gz \
      --path sdk/chaincode/src/basicInfo \
      --lang golang \
      --label trace_1
    ```

- 安装到 Org1

  - 切换环境（示例，按 test-network 的 CLI 变量来）：

    ```bash
    export CORE_PEER_LOCALMSPID=Org1MSP
    export CORE_PEER_MSPCONFIGPATH=/organizations/peerOrganizations/org1.example.com/users/Admin@org1.example.com/msp
    export CORE_PEER_ADDRESS=localhost:7051
    export CORE_PEER_TLS_ROOTCERT_FILE=/organizations/peerOrganizations/org1.example.com/peers/peer0.org1.example.com/tls/ca.crt
    export CORE_PEER_TLS_ENABLED=true
    ```

  - 安装链码：

    ```bash
    peer lifecycle chaincode install trace.tar.gz
    ```

  - 获取 PackageID：

    ```bash
    peer lifecycle chaincode queryinstalled | grep trace_1
    # 记下类似：PACKAGE_ID=trace_1:abcd1234...
    ```

- 安装到 Org2（切换到 Org2 环境再执行同样的 `install`）

  ```bash
  export CORE_PEER_LOCALMSPID=Org2MSP
  export CORE_PEER_MSPCONFIGPATH=/organizations/peerOrganizations/org2.example.com/users/Admin@org2.example.com/msp
  export CORE_PEER_ADDRESS=localhost:9051
  export CORE_PEER_TLS_ROOTCERT_FILE=/organizations/peerOrganizations/org2.example.com/peers/peer0.org2.example.com/tls/ca.crt
  export CORE_PEER_TLS_ENABLED=true
  
  peer lifecycle chaincode install trace.tar.gz
  peer lifecycle chaincode queryinstalled
  ```

- Org1/Org2 分别批准链码定义（关键：OR 背书策略）

  ```bash
  # Org1 执行
  peer lifecycle chaincode approveformyorg \
    -o localhost:7050 --ordererTLSHostnameOverride orderer.example.com \
    --channelID mychannel \
    --name trace \
    --version 1 \
    --package-id $PACKAGE_ID \
    --sequence 1 \
    --signature-policy "OR('Org1MSP.peer','Org2MSP.peer')" \
    --tls --cafile ./organizations/ordererOrganizations/example.com/orderers/orderer.example.com/msp/tlscacerts/tlsca.example.com-cert.pem
  
  # Org2 执行（切到 Org2 环境后同样的 approveformyorg）
  ```

- 检查可提交性（两边都批准后，显示 ready）

  ```bash
  peer lifecycle chaincode checkcommitreadiness \
    --channelID mychannel \
    --name trace \
    --version 1 \
    --sequence 1 \
    --signature-policy "OR('Org1MSP.peer','Org2MSP.peer')" \
    --output json
  ```

- 提交链码定义（commit）

  ```bash
  peer lifecycle chaincode commit \
    -o localhost:7050 --ordererTLSHostnameOverride orderer.example.com \
    --channelID mychannel \
    --name trace \
    --version 1 \
    --sequence 1 \
    --signature-policy "OR('Org1MSP.peer','Org2MSP.peer')" \
    --tls --cafile ./organizations/ordererOrganizations/example.com/orderers/orderer.example.com/msp/tlscacerts/tlsca.example.com-cert.pem \
    --peerAddresses localhost:7051 \
      --tlsRootCertFiles ./organizations/peerOrganizations/org1.example.com/peers/peer0.org1.example.com/tls/ca.crt \
    --peerAddresses localhost:9051 \
      --tlsRootCertFiles ./organizations/peerOrganizations/org2.example.com/peers/peer0.org2.example.com/tls/ca.crt
  ```

- 初始化或首次调用（如果需要 init，可以执行一次）

  ```bash
  peer chaincode invoke \
    -o localhost:7050 --ordererTLSHostnameOverride orderer.example.com \
    --channelID mychannel -n trace \
    --tls --cafile ./organizations/ordererOrganizations/example.com/orderers/orderer.example.com/msp/tlscacerts/tlsca.example.com-cert.pem \
    --peerAddresses localhost:7051 \
      --tlsRootCertFiles ./organizations/peerOrganizations/org1.example.com/peers/peer0.org1.example.com/tls/ca.crt \
    --peerAddresses localhost:9051 \
      --tlsRootCertFiles ./organizations/peerOrganizations/org2.example.com/peers/peer0.org2.example.com/tls/ca.crt \
    -c '{"Args":["PutProduce","10001","牛奶","蒙牛","内蒙古工厂","2024-11-01","张三"]}'
  ```

- 查询验证

  ```bash
  peer chaincode query -C mychannel -n trace -c '{"Args":["QueryById","10001"]}'
  ```

### **背书与“OR模式”的坑**

- 典型错误：“Failed to collect enough endorsements” 或 `ENDORSEMENT_POLICY_FAILURE`
  - 原因：链码没有安装在所有需要背书的 Peer；或背书策略过严（AND），但只提供了一个组织的背书
  - 解法：
    - 安装链码到所有需要背书的 Peer（Org1、Org2）
    - 批准、提交时用 OR 模式：`--signature-policy "OR('Org1MSP.peer','Org2MSP.peer')"`
    - 调用时同时带上两个 `--peerAddresses` 与对应 `--tlsRootCertFiles`
- 另一类错误：`chaincode definition exists, but chaincode is not installed on peer`
  - 解法：到该 Peer 上执行 `peer lifecycle chaincode install trace.tar.gz`

### **证书/TLS 的坑**

- 如果出现 `TLS handshake` 相关错误：
  - 确认 `CORE_PEER_TLS_ENABLED=true`
  - 确认 `--cafile` 指向 orderer TLS CA，`--tlsRootCertFiles` 指向各 Peer 的 `tls/ca.crt`
  - 看日志：`docker logs peer0.org1.example.com`、`docker logs orderer.example.com`

## **前端后端启动步骤**

- 后端（Java SDK 服务）

  - `cd sdk/sdkdemo`
  - `mvn clean package`
  - `java -jar target/sdk-0.0.1-SNAPSHOT.jar`
  - 检查接口：
    - 链上查询：`http://localhost:8081/my/sdk/queryAll`
    - 数据库查询：`http://localhost:9999/restful/trace/findAll`（你的 DB 服务需监听 `9999` 并提供 `/restful/*`）

- 前端（Vue）

  - `cd oldIot`

  - 推荐 Node 14 LTS（Webpack 3 更稳），Windows 下可用 `nvm` 切到 Node 14

  - 安装依赖：

    ```bash
    npm install
    # 老项目如果安装冲突，可用：
    npm install --legacy-peer-deps
    ```

  - 启动：

    ```bash
    npm run dev
    # 访问 http://localhost:8087/
    ```

  - 代理设置确保联通：`oldIot/config/index.js:12–33`

  - 网页标题位置：`oldIot/index.html:6`，已改为“高端食品安全系统”

### **二维码与差异校验**

- 溯源页把数据库与链上数据拉齐并对比：
  - 关键字段数组：`oldIot/src/views/suyuan.vue:432`
  - 交易元信息聚合：`oldIot/src/views/suyuan.vue:452–454`
  - 差异项列表构建：`oldIot/src/views/suyuan.vue:455–463`

## **一键脚本替代方案（图省事）**

- 用 `test-network` 内置脚本部署：

  ```bash
  cd fabric-samples/test-network
  ./network.sh up createChannel -c mychannel -ca
  ./network.sh deployCC -c mychannel -ccn trace -ccp ../../sdk/chaincode/src/basicInfo -ccl go
  ```

- 想切背书策略（OR）：

  - 改 `deployCC` 里定义为 `--signature-policy "OR('Org1MSP.peer','Org2MSP.peer')"` 后再执行 deploy

## **故障排查速查表**

- 背书失败 → 复查：已安装到所有 Peer、OR 模式、调用时带上两个 `--peerAddresses`
- 包 ID 不匹配 → 重新 `queryinstalled` 拿最新 `PACKAGE_ID` 并重新 approve
- 链码升级（改代码）→ 提高 `--sequence`（比如 2、3），重新 approve/commit
- TLS 报错 → 校对 `--cafile` 与 `--tlsRootCertFiles` 路径
- 前端白屏 → 控制台看报错；确保代理指向的服务已启动；对所有接口返回做空容错
- 端口冲突 → 改 `oldIot/config/index.js` 中 devserver 端口或停掉占用端口进程

## **建议与后续完善**

- 给链码增加事件，前端订阅实时更新
- 增加图谱视图（生产→运输→销售）更直观
- 把“数据库 vs 链上”的差异提示做成可导出报告
- 加入性能压测与批量写入脚本（模拟大规模上链）

## **收尾**

这套系统本质是“把关键字段写链+把链上数据漂亮地展示出来”。背书策略定清楚（OR 还是 AND），证书路径别写错，前端别对空对象 `.length`，基本就一路顺畅了。遇到 “Failed to collect enough endorsements”，不要慌，先把两个 Peer 的地址和证书带齐，再看策略是不是 OR。前端跑不起来，十有八九是 Node 版本和老 webpack 的八字不合，切到 Node 14，代理配好，马上就能看见“高端食品安全系统”的首页了。

