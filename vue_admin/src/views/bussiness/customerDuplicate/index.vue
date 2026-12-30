<template>
  <div class="customer-duplicate app-container">
    <div class="duplicate-card">
      <div class="card-content">
        <div class="eyebrow">QUERY DESK</div>
        <h1>客户查重</h1>
        <p class="subtitle">选择要校对的信息，查询仅返回是否重复。</p>

        <el-tabs v-model="query.type" class="query-tabs">
          <el-tab-pane name="phone">
            <span slot="label"><i class="el-icon-mobile-phone" /> 手机号</span>
          </el-tab-pane>
          <el-tab-pane name="address">
            <span slot="label"><i class="el-icon-wallet" /> 收款地址</span>
          </el-tab-pane>
        </el-tabs>

        <el-input
          ref="queryInput"
          v-model.trim="query.value"
           :placeholder="query.type === 'phone' ? '请输入手机号' : '请输入收款地址'"
          clearable
          @keyup.enter.native="handleCheck"
        />
        <div class="input-tip">
           <span v-if="query.type === 'phone'">请输入完整手机号，示例：+1 864 318 1888，正确输入 18643181888</span>
          <span v-else>地址按完整内容查询</span>
          <span>按 Enter 查询</span>
        </div>
        <el-button class="check-button" type="primary" :loading="checking" @click="handleCheck">
          <i class="el-icon-search" /> 开始查重
        </el-button>

        <div v-if="result !== null" class="result" :class="result.duplicate ? 'is-duplicate' : 'is-clear'">
          <i :class="result.duplicate ? 'el-icon-warning' : 'el-icon-success'" />
          {{ result.duplicate ? '已发现重复记录' : '未发现重复记录' }}
        </div>
      </div>
      <div class="visual-panel">
        <div class="scan-circle"><i class="el-icon-full-screen" /></div>
        <div class="scan-status"><i /> {{ checking ? '正在查重' : '等待查重' }}</div>
      </div>
    </div>

    <div class="toolbar">
      <span>当前资料库总数量：<strong>{{ total }}</strong></span>
      <div>
        <el-button v-hasPermi="['bussiness:customerDuplicate:import']" icon="el-icon-upload2" @click="openImport">导入资料</el-button>
        <el-button v-hasPermi="['bussiness:customerDuplicate:export']" type="primary" icon="el-icon-download" @click="handleExport">导出资料</el-button>
      </div>
    </div>

    <el-dialog title="导入客户查重资料" :visible.sync="importOpen" width="430px" append-to-body>
      <el-upload
        ref="upload"
        drag
        :limit="1"
        accept=".xlsx,.xls"
        :headers="uploadHeaders"
        :action="uploadUrl"
        :auto-upload="false"
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
      >
        <i class="el-icon-upload" />
        <div class="el-upload__text">将 xlsx 文件拖到此处，或<em>点击上传</em></div>
        <div slot="tip" class="el-upload__tip">表头需要包含“手机号”和“收款地址”，已有数据会自动去重。</div>
      </el-upload>
      <div slot="footer">
        <el-button @click="importOpen = false">取消</el-button>
        <el-button type="primary" @click="submitImport">开始导入</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getCustomerDuplicateCount, checkCustomerDuplicate } from '@/api/bussiness/customerDuplicate'
import { getToken } from '@/utils/auth'

export default {
  name: 'CustomerDuplicate',
  data() {
    return {
      query: { type: 'phone', value: '' },
      checking: false,
      result: null,
      total: 0,
      importOpen: false,
      uploadUrl: ((window.__config && window.__config._BASE_API) || '') + '/bussiness/customerDuplicate/importData',
      uploadHeaders: { Authorization: 'Bearer ' + getToken() }
    }
  },
  mounted() {
    this.loadCount()
  },
  methods: {
    loadCount() {
      getCustomerDuplicateCount().then(res => { this.total = Number(res.data || 0) })
    },
    handleCheck() {
      if (!this.query.value) {
        this.$modal.msgWarning('请输入要查询的内容')
        return
      }
      this.checking = true
      this.result = null
      checkCustomerDuplicate(this.query).then(res => {
        this.result = res.data
      }).finally(() => { this.checking = false })
    },
    openImport() {
      this.importOpen = true
    },
    submitImport() {
      this.$refs.upload.submit()
    },
    handleUploadSuccess(res) {
      this.importOpen = false
      this.$refs.upload.clearFiles()
      if (res.code === 200) {
        const data = res.data || {}
        this.$modal.msgSuccess(`导入完成：成功 ${data.imported || 0} 条，重复 ${data.duplicated || 0} 条，无效 ${data.invalid || 0} 条`)
        this.loadCount()
      } else {
        this.$modal.msgError(res.msg || '导入失败')
      }
    },
    handleUploadError() {
      this.$modal.msgError('导入失败，请检查文件格式后重试')
    },
    handleExport() {
      this.download('bussiness/customerDuplicate/export', {}, `customer_duplicate_${Date.now()}.xlsx`)
    }
  }
}
</script>

<style lang="scss" scoped>
.customer-duplicate { background: #f5f7fa; min-height: calc(100vh - 84px); }
.duplicate-card { display: flex; min-height: 430px; overflow: hidden; color: #f4f8ff; border-radius: 18px; background: #071729; box-shadow: 0 12px 30px rgba(12, 38, 66, .14); }
.card-content { width: 54%; padding: 58px 8%; }
.eyebrow { color: #36c9ee; font-size: 12px; letter-spacing: 2px; }
h1 { margin: 22px 0 8px; font-size: 38px; }
.subtitle { color: #a9b9cc; margin-bottom: 28px; }
.query-tabs { margin-bottom: 18px; }
.query-tabs ::v-deep .el-tabs__item { color: #a9b9cc; }
.query-tabs ::v-deep .el-tabs__item.is-active { color: #45d3f1; }
.query-tabs ::v-deep .el-tabs__active-bar { background-color: #45d3f1; }
.card-content ::v-deep .el-input__inner { height: 48px; color: #fff; background: #081522; border-color: #31516d; }
.input-tip { display: flex; justify-content: space-between; margin: 10px 0 24px; color: #92a8bc; font-size: 12px; }
.check-button { width: 100%; height: 48px; border: 0; color: #06213a; background: linear-gradient(90deg, #59e0d0, #40bdf5); }
.visual-panel { position: relative; display: flex; flex: 1; align-items: center; justify-content: center; flex-direction: column; background: radial-gradient(circle, #123b58 0, #071729 62%); }
.scan-circle { display: flex; align-items: center; justify-content: center; width: 230px; height: 230px; color: #45d3f1; font-size: 54px; border: 2px solid rgba(69, 211, 241, .45); border-radius: 50%; box-shadow: 0 0 0 35px rgba(69, 211, 241, .05), 0 0 0 70px rgba(69, 211, 241, .04); }
.scan-status { margin-top: 38px; color: #45d3f1; }
.scan-status i { display: inline-block; width: 7px; height: 7px; margin-right: 8px; border-radius: 50%; background: #45d3f1; }
.result { margin-top: 18px; font-size: 14px; }
.is-duplicate { color: #f4b35f; }
.is-clear { color: #62dfb6; }
.toolbar { display: flex; align-items: center; justify-content: space-between; margin-top: 18px; padding: 18px 22px; background: #fff; border-radius: 8px; }
.toolbar strong { color: #1989fa; font-size: 20px; }
@media (max-width: 900px) { .visual-panel { display: none; } .card-content { width: 100%; } }
</style>
