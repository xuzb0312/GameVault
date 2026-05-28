<template>
  <div class="images-management">
    <div class="page-header">
      <h2>🖼️ 图片管理</h2>
      <div class="header-actions">
        <button @click="loadData" class="refresh-btn" :disabled="loading">
          🔄 {{ loading ? '加载中...' : '刷新' }}
        </button>
        <label class="upload-btn">
          📤 上传新图片
          <input type="file" ref="fileInput" @change="handleUpload" accept="image/*" style="display:none" />
        </label>
      </div>
    </div>

    <div class="stats-bar">
      <div class="stat-item">
        <span class="stat-label">总图片数</span>
        <span class="stat-value">{{ allImages.length }}</span>
      </div>
      <div class="stat-item used">
        <span class="stat-label">使用中</span>
        <span class="stat-value">{{ usedImages.length }}</span>
      </div>
      <div class="stat-item unused">
        <span class="stat-label">未使用</span>
        <span class="stat-value">{{ unusedImages.length }}</span>
      </div>
    </div>

    <div class="tabs">
      <button 
        class="tab" 
        :class="{ active: activeTab === 'unused' }"
        @click="activeTab = 'unused'"
      >
        未使用 ({{ unusedImages.length }})
      </button>
      <button 
        class="tab" 
        :class="{ active: activeTab === 'used' }"
        @click="activeTab = 'used'"
      >
        使用中 ({{ usedImages.length }})
      </button>
      <button 
        class="tab" 
        :class="{ active: activeTab === 'all' }"
        @click="activeTab = 'all'"
      >
        全部 ({{ allImages.length }})
      </button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    
    <div v-else-if="currentImages.length === 0" class="empty-state">
      <p v-if="activeTab === 'unused'">🎉 所有图片都已被使用，没有需要清理的图片</p>
      <p v-else-if="activeTab === 'used'">暂无使用中的图片</p>
      <p v-else>还没有上传过任何图片</p>
    </div>

    <div v-else class="image-grid">
      <div 
        v-for="img in currentImages" 
        :key="img.filename"
        class="image-card"
        :class="{ unused: isUnused(img.filename) }"
      >
        <div class="image-preview">
          <img :src="getFullUrl(img.url)" :alt="img.originalName" />
          <span v-if="isUnused(img.filename)" class="unused-badge">未使用</span>
        </div>
        <div class="image-info">
          <p class="filename" :title="img.originalName">{{ img.originalName }}</p>
          <p class="size">{{ formatSize(img.size) }}</p>
          <p class="date">{{ formatDate(img.uploadedAt) }}</p>
        </div>
        <div class="image-actions">
          <button @click="copyUrl(img)" class="copy-btn" title="复制链接">🔗 复制</button>
          <button @click="deleteImage(img)" class="delete-btn" title="删除">🗑️ 删除</button>
        </div>
      </div>
    </div>

    <div v-if="activeTab === 'unused' && unusedImages.length > 0" class="batch-actions">
      <button @click="deleteAllUnused" class="batch-delete-btn">
        🗑️ 清理所有未使用图片 ({{ unusedImages.length }}张)
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/assets/js/api'

const fileInput = ref(null)
const loading = ref(false)
const allImages = ref([])
const usedFilenames = ref(new Set())
const activeTab = ref('unused')
const uploading = ref(false)

onMounted(() => {
  loadData()
})

function loadData() {
  loading.value = true
  Promise.all([
    api.getUploadedImages(),
    api.getUsedImages()
  ]).then(([imagesRes, usedRes]) => {
    allImages.value = imagesRes.data.data || []
    usedFilenames.value = new Set(usedRes.data.data || [])
  }).catch(err => {
    console.error('加载图片失败:', err)
    alert('加载图片列表失败')
  }).finally(() => {
    loading.value = false
  })
}

function isUnused(filename) {
  return !usedFilenames.value.has(filename)
}

const usedImages = computed(() => allImages.value.filter(img => usedFilenames.value.has(img.filename)))
const unusedImages = computed(() => allImages.value.filter(img => !usedFilenames.value.has(img.filename)))

const currentImages = computed(() => {
  if (activeTab.value === 'used') return usedImages.value
  if (activeTab.value === 'unused') return unusedImages.value
  return allImages.value
})

function getFullUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  if (path.includes('://') && path.includes('/uploads/')) {
    return path
  }
  if (path.startsWith('/api/uploads/')) {
    return `http://localhost:8080${path}`
  }
  return `http://localhost:8080/api${path}`
}

function formatSize(bytes) {
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
}

function formatDate(timestamp) {
  return new Date(timestamp).toLocaleDateString('zh-CN')
}

function handleUpload(e) {
  const file = e.target.files[0]
  if (!file) return
  
  uploading.value = true
  api.uploadImage(file).then(res => {
    const data = res.data.data
    allImages.value.unshift(data)
    usedFilenames.value.add(data.filename) // 新上传的暂时标记为使用中，等用户用到文章里才算真正使用
    alert('上传成功')
  }).catch(err => {
    alert('上传失败: ' + (err.response?.data?.message || err.message))
  }).finally(() => {
    uploading.value = false
    e.target.value = ''
  })
}

function copyUrl(img) {
  const url = getFullUrl(img.url)
  navigator.clipboard.writeText(url).then(() => {
    alert('链接已复制')
  }).catch(() => {
    prompt('请复制图片链接:', url)
  })
}

function deleteImage(img) {
  const msg = isUnused(img.filename) 
    ? `确定删除图片 "${img.originalName}"？` 
    : `警告：此图片正在被文章使用，确定删除？`
  
  if (!confirm(msg)) return
  
  api.deleteImage(img.filename).then(() => {
    allImages.value = allImages.value.filter(i => i.filename !== img.filename)
    usedFilenames.value.delete(img.filename)
  }).catch(err => {
    alert('删除失败: ' + (err.response?.data?.message || err.message))
  })
}

function deleteAllUnused() {
  if (!confirm(`确定删除所有 ${unusedImages.value.length} 张未使用的图片？此操作不可恢复！`)) return
  
  const deletePromises = unusedImages.value.map(img => 
    api.deleteImage(img.filename).catch(err => {
      console.error(`删除 ${img.filename} 失败:`, err)
      return null
    })
  )
  
  Promise.all(deletePromises).then(results => {
    const deletedCount = results.filter(r => r !== null).length
    alert(`已删除 ${deletedCount} 张图片`)
    loadData()
  })
}
</script>

<style lang="scss" scoped>
.images-management {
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

    button, .upload-btn {
      padding: 10px 20px;
      border: 1px solid #ddd;
      border-radius: 6px;
      background: white;
      cursor: pointer;
      font-size: 14px;

      &:hover { background: #f0f2f5; }
      &:disabled { opacity: 0.6; cursor: not-allowed; }
    }

    .upload-btn {
      background: #4caf50;
      color: white;
      border-color: #4caf50;

      &:hover { background: #45a049; }
    }

    .refresh-btn:hover { background: #f0f2f5; }
  }
}

.stats-bar {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  padding: 15px 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);

  .stat-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 0 20px;
    border-right: 1px solid #eee;

    &:last-child { border-right: none; }

    .stat-label {
      font-size: 12px;
      color: #999;
      margin-bottom: 5px;
    }

    .stat-value {
      font-size: 24px;
      font-weight: bold;
      color: #333;
    }

    &.used .stat-value { color: #4caf50; }
    &.unused .stat-value { color: #ff9800; }
  }
}

.tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;

  .tab {
    padding: 10px 20px;
    border: 1px solid #ddd;
    border-radius: 6px;
    background: white;
    cursor: pointer;
    font-size: 14px;

    &:hover { background: #f0f2f5; }
    &.active {
      background: #ff6b35;
      color: white;
      border-color: #ff6b35;
    }
  }
}

.loading, .empty-state {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 8px;
  color: #666;
  font-size: 16px;
}

.image-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 15px;
}

.image-card {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  transition: transform 0.2s, box-shadow 0.2s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0,0,0,0.12);
  }

  &.unused {
    border: 2px solid #ff9800;
  }

  .image-preview {
    position: relative;
    height: 150px;
    background: #f0f0f0;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .unused-badge {
      position: absolute;
      top: 8px;
      right: 8px;
      padding: 4px 8px;
      background: #ff9800;
      color: white;
      font-size: 11px;
      border-radius: 4px;
    }
  }

  .image-info {
    padding: 12px;

    .filename {
      font-size: 13px;
      font-weight: 500;
      color: #333;
      margin-bottom: 5px;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .size, .date {
      font-size: 12px;
      color: #999;
      margin: 2px 0;
    }
  }

  .image-actions {
    display: flex;
    border-top: 1px solid #eee;

    button {
      flex: 1;
      padding: 10px;
      border: none;
      background: none;
      cursor: pointer;
      font-size: 13px;
      transition: background 0.2s;

      &:hover { background: #f5f5f5; }

      &.delete-btn {
        color: #f44336;
        border-left: 1px solid #eee;
        &:hover { background: #ffebee; }
      }
    }
  }
}

.batch-actions {
  margin-top: 20px;
  padding: 20px;
  background: #fff3e0;
  border-radius: 8px;
  text-align: center;

  .batch-delete-btn {
    padding: 12px 30px;
    background: #ff9800;
    color: white;
    border: none;
    border-radius: 6px;
    cursor: pointer;
    font-size: 14px;

    &:hover { background: #fb8c00; }
  }
}
</style>