<template>
  <div class="article-edit">
    <div class="page-header">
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
            <button @click="openImagePicker('content')" title="插入图片">📷</button>
            <button @click="togglePreview" :class="{ active: showPreview }" title="预览">👁</button>
            <span class="toolbar-tip">支持 Markdown 格式</span>
          </div>
          <div class="editor-container" :class="{ 'with-preview': showPreview }">
            <textarea 
              ref="editorRef"
              v-model="article.content" 
              placeholder="输入文章内容，支持 Markdown 格式..."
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
          <label>封面图片</label>
          <div class="cover-image-picker">
            <div v-if="article.coverImage" class="cover-preview">
              <img :src="getFullUrl(article.coverImage)" alt="封面预览" />
              <button @click="article.coverImage = ''" class="remove-cover">×</button>
            </div>
            <button v-else @click="openImagePicker('cover')" class="pick-cover-btn">
              📷 选择封面图片
            </button>
          </div>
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

    <!-- 图片选择弹窗 -->
    <div v-if="showPicker" class="image-picker-modal" @click.self="closePicker">
      <div class="image-picker-content">
        <div class="picker-header">
          <h3>{{ pickerMode === 'cover' ? '选择封面图片' : '插入图片到正文' }}</h3>
          <button @click="closePicker" class="close-btn">×</button>
        </div>
        
        <div class="upload-area">
          <input type="file" ref="fileInput" @change="handleFileSelect" accept="image/*" style="display:none" />
          <button @click="$refs.fileInput.click()" class="upload-btn" :disabled="uploading">
            📤 {{ uploading ? '上传中...' : '上传新图片' }}
          </button>
        </div>

        <div v-if="images.length > 0" class="image-list">
          <h4>已上传的图片</h4>
          <div class="image-grid">
            <div 
              v-for="img in images" 
              :key="img.filename"
              class="image-item"
              :class="{ selected: selectedFilename === img.filename }"
              @click="selectImage(img)"
            >
              <img :src="getFullUrl(img.url)" :alt="img.originalName" />
              <button @click.stop="deleteImage(img.filename)" class="delete-btn">×</button>
            </div>
          </div>
        </div>
        
        <div v-else class="empty-state">
          还没有上传过图片，请上传第一张图片
        </div>

        <div v-if="selectedFilename" class="selected-actions">
          <button @click="confirmSelection" class="confirm-btn">
            {{ pickerMode === 'cover' ? '设为封面' : '插入到正文' }}
          </button>
        </div>
      </div>
    </div>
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
const fileInput = ref(null)
const showPreview = ref(false)
const showPicker = ref(false)
const pickerMode = ref('content') // 'content' or 'cover'
const uploading = ref(false)
const images = ref([])
const selectedFilename = ref('')
const selectedUrl = ref('')

onMounted(() => {
  loadUploadedImages()
  if (isEdit.value) {
    loadArticle()
  }
})

function getFullUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  // 兼容完整URL格式（http://localhost:8080/api/uploads/xxx.png）
  if (path.includes('://') && path.includes('/uploads/')) {
    return path
  }
  // /api/uploads/xxx.png -> http://localhost:8080/api/uploads/xxx.png
  if (path.startsWith('/api/uploads/')) {
    return `http://localhost:8080${path}`
  }
  return `http://localhost:8080/api${path}`
}

function loadUploadedImages() {
  api.getUploadedImages().then(res => {
    images.value = res.data.data || []
  }).catch(err => {
    console.error('加载图片列表失败:', err)
  })
}

function loadArticle() {
  api.getArticle(route.params.id).then(res => {
    article.value = res.data.data
  }).catch(err => {
    alert('加载文章失败')
    router.push('/admin/articles')
  })
}

function openImagePicker(mode) {
  pickerMode.value = mode
  selectedFilename.value = ''
  selectedUrl.value = ''
  showPicker.value = true
}

function closePicker() {
  showPicker.value = false
  selectedFilename.value = ''
  selectedUrl.value = ''
}

function handleFileSelect(e) {
  const file = e.target.files[0]
  if (!file) return
  
  uploading.value = true
  api.uploadImage(file).then(res => {
    const data = res.data.data
    images.value.unshift(data)
    selectedFilename.value = data.filename
    selectedUrl.value = data.url
  }).catch(err => {
    alert('上传失败: ' + (err.response?.data?.message || err.message))
  }).finally(() => {
    uploading.value = false
    e.target.value = ''
  })
}

function selectImage(img) {
  if (selectedFilename.value === img.filename) {
    selectedFilename.value = ''
    selectedUrl.value = ''
  } else {
    selectedFilename.value = img.filename
    selectedUrl.value = img.url
  }
}

function deleteImage(filename) {
  if (!confirm('确定删除这张图片？')) return
  
  api.deleteImage(filename).then(() => {
    images.value = images.value.filter(img => img.filename !== filename)
    if (selectedFilename.value === filename) {
      selectedFilename.value = ''
      selectedUrl.value = ''
    }
  }).catch(err => {
    alert('删除失败: ' + (err.response?.data?.message || err.message))
  })
}

function confirmSelection() {
  if (!selectedUrl.value) return
  
  if (pickerMode.value === 'cover') {
    article.value.coverImage = selectedUrl.value
  } else {
    insertMd(`\n![${selectedFilename.value}](${selectedUrl.value})\n`, '')
  }
  closePicker()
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

const renderedContent = computed(() => {
  let content = article.value.content || ''
  content = content.replace(/\!\[(.*?)\]\((.*?)\)/g, '<img src="$2" alt="$1" style="max-width:100%" />')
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
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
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

.cover-image-picker {
  .cover-preview {
    position: relative;
    width: 100%;
    height: 150px;
    border-radius: 6px;
    overflow: hidden;
    border: 1px solid #ddd;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .remove-cover {
      position: absolute;
      top: 5px;
      right: 5px;
      width: 24px;
      height: 24px;
      border-radius: 50%;
      background: rgba(0,0,0,0.6);
      color: white;
      border: none;
      cursor: pointer;
      font-size: 16px;
      line-height: 1;
    }
  }

  .pick-cover-btn {
    width: 100%;
    padding: 30px;
    border: 2px dashed #ddd;
    border-radius: 6px;
    background: #fafafa;
    cursor: pointer;
    font-size: 14px;
    color: #666;

    &:hover {
      border-color: #ff6b35;
      color: #ff6b35;
    }
  }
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

// 图片选择弹窗
.image-picker-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.image-picker-content {
  background: white;
  border-radius: 12px;
  width: 650px;
  max-height: 80vh;
  overflow-y: auto;
  padding: 20px;
}

.picker-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  h3 { font-size: 18px; }

  .close-btn {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    border: none;
    background: #f0f0f0;
    cursor: pointer;
    font-size: 20px;
    line-height: 1;

    &:hover { background: #e0e0e0; }
  }
}

.upload-area {
  margin-bottom: 20px;

  .upload-btn {
    padding: 12px 24px;
    background: #ff6b35;
    color: white;
    border: none;
    border-radius: 6px;
    cursor: pointer;
    font-size: 14px;

    &:hover:not(:disabled) { background: #ff5722; }
    &:disabled { opacity: 0.6; cursor: not-allowed; }
  }
}

.image-list {
  h4 {
    font-size: 14px;
    color: #666;
    margin-bottom: 10px;
  }
}

.image-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;

  .image-item {
    position: relative;
    aspect-ratio: 1;
    border: 2px solid transparent;
    border-radius: 6px;
    overflow: hidden;
    cursor: pointer;

    &:hover { border-color: #ddd; }
    &.selected { border-color: #ff6b35; }

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .delete-btn {
      position: absolute;
      top: 4px;
      right: 4px;
      width: 20px;
      height: 20px;
      border-radius: 50%;
      background: rgba(0,0,0,0.6);
      color: white;
      border: none;
      cursor: pointer;
      font-size: 14px;
      line-height: 1;
      opacity: 0;
      transition: opacity 0.2s;

      .image-item:hover & { opacity: 1; }
    }
  }
}

.empty-state {
  text-align: center;
  padding: 30px;
  color: #999;
  font-size: 14px;
}

.selected-actions {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: flex-end;

  .confirm-btn {
    padding: 10px 24px;
    background: #4caf50;
    color: white;
    border: none;
    border-radius: 6px;
    cursor: pointer;
    font-size: 14px;

    &:hover { background: #45a049; }
  }
}
</style>