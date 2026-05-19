<template>
  <div class="article-edit">
    <div class="header">
      <h2>{{ isEdit ? '📝 编辑文章' : '➕ 新建文章' }}</h2>
      <div class="header-actions">
        <button @click="$router.back()">取消</button>
        <button @click="saveArticle(false)" class="draft-btn">保存草稿</button>
        <button @click="saveArticle(true)" class="publish-btn">发布</button>
      </div>
    </div>

    <div class="form-container">
      <div class="form-main">
        <div class="form-group">
          <label>标题 *</label>
          <input v-model="article.title" type="text" placeholder="输入文章标题" class="title-input" />
        </div>

        <div class="form-group">
          <label>摘要</label>
          <textarea v-model="article.summary" placeholder="输入文章摘要（可选）" rows="2"></textarea>
        </div>

        <div class="form-group">
          <label>正文内容 * (支持 Markdown)</label>
          <div class="editor-toolbar">
            <button @click="insertMd('**', '**')" title="加粗">B</button>
            <button @click="insertMd('*', '*')" title="斜体">I</button>
            <button @click="insertMd('\n## ', '')" title="标题">H</button>
            <button @click="insertMd('\n- ', '')" title="列表">•</button>
            <button @click="insertMd('\n```\n\n```', '')" title="代码块">```</button>
            <button @click="insertMd('\n> ', '')" title="引用">&gt;</button>
            <span class="toolbar-sep">|</span>
            <button @click="triggerImageUpload" title="上传图片">📷</button>
            <button @click="togglePreview" :class="{ active: showPreview }" title="预览">👁</button>
            <span class="toolbar-tip">支持 Markdown 格式，支持拖拽图片到编辑器上传</span>
          </div>
          <div class="editor-container" :class="{ 'with-preview': showPreview }">
            <textarea 
              ref="editorRef"
              v-model="article.content" 
              placeholder="输入文章内容，支持 Markdown 格式..."
              @paste="handlePaste"
              @drop="handleDrop"
            ></textarea>
            <div v-if="showPreview" class="preview-pane" v-html="renderedContent"></div>
          </div>
        </div>

        <div class="form-group">
          <label>下载链接</label>
          <input v-model="article.downloadLink" type="text" placeholder="输入下载链接（选填）" />
        </div>
      </div>

      <div class="form-sidebar">
        <div class="form-group">
          <label>分类 *</label>
          <select v-model="article.category">
            <option value="">选择分类</option>
            <option value="PC">PC游戏</option>
            <option value="Switch">Switch</option>
            <option value="PS">PS游戏</option>
            <option value="Xbox">Xbox</option>
            <option value="修改器">修改器</option>
            <option value="虚拟机">虚拟机</option>
          </select>
        </div>

        <div class="form-group">
          <label>标签</label>
          <input v-model="article.tags" type="text" placeholder="多个标签用逗号分隔" />
        </div>

        <div class="form-group">
          <label>封面图片URL</label>
          <input v-model="article.coverImage" type="text" placeholder="输入封面图片URL" />
        </div>

        <div class="form-group">
          <label>作者</label>
          <input v-model="article.author" type="text" placeholder="输入作者名称" />
        </div>

        <div class="form-group">
          <label>
            <input type="checkbox" v-model="article.requireVIP" />
            VIP专享（需开通会员才能查看下载链接）
          </label>
        </div>

        <div class="form-group" v-if="isEdit">
          <label>状态</label>
          <span :class="['status', article.published ? 'published' : 'draft']">
            {{ article.published ? '已发布' : '草稿' }}
          </span>
        </div>
      </div>
    </div>

    <!-- 隐藏的文件上传 input -->
    <input type="file" ref="imageInput" @change="handleImageUpload" accept="image/*" style="display:none" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '@/assets/js/api'

const router = useRouter()
const route = useRoute()
const isEdit = computed(() => !!route.params.id)

const article = ref({
  title: '',
  summary: '',
  content: '',
  coverImage: '',
  category: '',
  tags: '',
  author: '',
  downloadLink: '',
  requireVIP: false,
  published: false
})

const editorRef = ref(null)
const imageInput = ref(null)
const showPreview = ref(false)

onMounted(() => {
  if (isEdit.value) {
    loadArticle()
  }
})

function loadArticle() {
  api.getArticle(route.params.id).then(res => {
    article.value = res.data.data
  })
}

function togglePreview() {
  showPreview.value = !showPreview.value
}

function insertMd(before, after) {
  const textarea = editorRef.value
  if (!textarea) return
  
  const start = textarea.selectionStart
  const end = textarea.selectionEnd
  const text = article.value.content
  const selectedText = text.substring(start, end)
  
  article.value.content = text.substring(0, start) + before + selectedText + after + text.substring(end)
  
  setTimeout(() => {
    textarea.focus()
    textarea.setSelectionRange(start + before.length, start + before.length + selectedText.length)
  }, 0)
}

function triggerImageUpload() {
  imageInput.value.click()
}

function handleImageUpload(e) {
  const file = e.target.files[0]
  if (!file) return
  
  const formData = new FormData()
  formData.append('image', file)
  
  // 简单处理：直接转为 base64 嵌入（实际项目应上传到图床）
  const reader = new FileReader()
  reader.onload = (evt) => {
    const base64 = evt.target.result
    insertMd(`\n![${file.name}](${base64})\n`, '')
  }
  reader.readAsDataURL(file)
}

function handlePaste(e) {
  const items = e.clipboardData?.items
  if (!items) return
  
  for (let item of items) {
    if (item.type.startsWith('image/')) {
      e.preventDefault()
      const file = item.getAsFile()
      const formData = new FormData()
      formData.append('image', file)
      
      const reader = new FileReader()
      reader.onload = (evt) => {
        const base64 = evt.target.result
        insertMd(`\n![image](${base64})\n`, '')
      }
      reader.readAsDataURL(file)
      break
    }
  }
}

function handleDrop(e) {
  e.preventDefault()
  const files = e.dataTransfer?.files
  if (!files?.length) return
  
  for (let file of files) {
    if (file.type.startsWith('image/')) {
      const reader = new FileReader()
      reader.onload = (evt) => {
        const base64 = evt.target.result
        insertMd(`\n![${file.name}](${base64})\n`, '')
      }
      reader.readAsDataURL(file)
    }
  }
}

const renderedContent = computed(() => {
  // 简单 Markdown 渲染（实际项目可用 marked.js）
  let content = article.value.content || ''
  content = content.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
  content = content.replace(/\*(.*?)\*/g, '<em>$1</em>')
  content = content.replace(/^## (.*)/gm, '<h2>$1</h2>')
  content = content.replace(/^# (.*)/gm, '<h1>$1</h1>')
  content = content.replace(/^- (.*)/gm, '<li>$1</li>')
  content = content.replace(/\n/g, '<br>')
  return content
})

function saveArticle(publish = false) {
  if (!article.value.title) {
    alert('请输入文章标题')
    return
  }
  if (!article.value.content) {
    alert('请输入文章内容')
    return
  }
  if (!article.value.category) {
    alert('请选择分类')
    return
  }

  article.value.published = publish
  article.value.author = article.value.author || localStorage.getItem('username') || 'admin'

  const request = isEdit.value
    ? api.updateArticle(route.params.id, article.value)
    : api.createArticle(article.value)

  request.then(() => {
    alert(publish ? '发布成功' : '保存成功')
    router.push('/admin/articles')
  }).catch(err => {
    alert(err.response?.data?.message || '保存失败')
  })
}
</script>

<style lang="scss" scoped>
.article-edit {
  .header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h2 { font-size: 20px; }

    .header-actions {
      display: flex;
      gap: 10px;

      button {
        padding: 10px 20px;
        border: 1px solid #ddd;
        border-radius: 6px;
        background: white;
        cursor: pointer;
        font-size: 14px;

        &:hover { background: #f0f2f5; }

        &.draft-btn { border-color: #ff9800; color: #ff9800; }
        &.publish-btn { background: #4caf50; color: white; border-color: #4caf50; }
      }
    }
  }

  .form-container {
    display: flex;
    gap: 20px;
  }

  .form-main {
    flex: 1;
    background: white;
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  }

  .form-sidebar {
    width: 300px;
    background: white;
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.08);
    height: fit-content;
  }

  .form-group {
    margin-bottom: 20px;

    label {
      display: block;
      margin-bottom: 8px;
      font-size: 14px;
      font-weight: 500;
      color: #333;

      input[type="checkbox"] {
        margin-right: 8px;
      }
    }

    input[type="text"], select, textarea {
      width: 100%;
      padding: 10px 12px;
      border: 1px solid #ddd;
      border-radius: 6px;
      font-size: 14px;
      outline: none;

      &:focus { border-color: #ff6b35; }
    }

    textarea { resize: vertical; }

    .title-input { font-size: 16px; font-weight: 500; }
  }

  .editor-toolbar {
    display: flex;
    align-items: center;
    gap: 5px;
    padding: 10px;
    background: #f8f9fa;
    border: 1px solid #ddd;
    border-bottom: none;
    border-radius: 6px 6px 0 0;

    button {
      width: 32px;
      height: 32px;
      border: 1px solid #ddd;
      border-radius: 4px;
      background: white;
      cursor: pointer;
      font-weight: bold;
      font-size: 13px;

      &:hover { background: #f0f2f5; }
      &.active { background: #ff6b35; color: white; border-color: #ff6b35; }
    }

    .toolbar-sep { color: #ccc; margin: 0 5px; }
    .toolbar-tip { margin-left: 10px; font-size: 12px; color: #999; }
  }

  .editor-container {
    display: flex;
    border: 1px solid #ddd;
    border-radius: 0 0 6px 6px;
    overflow: hidden;

    &.with-preview {
      textarea { border-radius: 0; }
    }

    textarea {
      flex: 1;
      min-height: 400px;
      padding: 15px;
      border: none;
      resize: vertical;
      font-family: 'Consolas', monospace;
      font-size: 14px;
      line-height: 1.6;

      &:focus { outline: none; }
    }

    .preview-pane {
      flex: 1;
      padding: 15px;
      background: #fafafa;
      border-left: 1px solid #ddd;
      overflow-y: auto;
      line-height: 1.8;
      font-size: 14px;

      :deep(h1), :deep(h2) { margin: 15px 0 10px; }
      :deep(strong) { font-weight: bold; }
      :deep(img) { max-width: 100%; }
    }
  }

  .status {
    padding: 5px 12px;
    border-radius: 4px;
    font-size: 13px;

    &.published { background: #e8f5e9; color: #4caf50; }
    &.draft { background: #fff3e0; color: #ff9800; }
  }
}
</style>