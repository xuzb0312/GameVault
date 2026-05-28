<template>
  <div class="dashboard">
    <h2>📊 控制台</h2>
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon">📝</div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalArticles }}</div>
          <div class="stat-label">文章总数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">✅</div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.publishedArticles }}</div>
          <div class="stat-label">已发布</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">📁</div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.categories }}</div>
          <div class="stat-label">分类</div>
        </div>
      </div>
    </div>

    <div class="quick-actions">
      <h3>快捷操作</h3>
      <div class="action-buttons">
        <button @click="$router.push('/admin/article/new')">+ 新建文章</button>
        <button @click="$router.push('/admin/articles')">📝 文章管理</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/assets/js/api'

const stats = ref({
  totalArticles: 0,
  publishedArticles: 0,
  categories: 6
})

onMounted(() => {
  api.getArticles({ size: 1 }).then(res => {
    stats.value.totalArticles = res.data.data.totalElements || 0
  }).catch(err => {
    console.error('加载统计数据失败:', err)
  })
  
  api.getArticles({ size: 1, published: true }).then(res => {
    stats.value.publishedArticles = res.data.data.totalElements || 0
  }).catch(err => {
    console.error('加载已发布文章数失败:', err)
  })
})
</script>

<style lang="scss" scoped>
.dashboard {
  h2 {
    font-size: 20px;
    margin-bottom: 20px;
  }

  .stats-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 20px;
    margin-bottom: 30px;
  }

  .stat-card {
    background: white;
    border-radius: 8px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 15px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.08);

    .stat-icon {
      font-size: 32px;
    }

    .stat-info {
      .stat-value {
        font-size: 28px;
        font-weight: bold;
        color: #1a1a2e;
      }
      .stat-label {
        font-size: 14px;
        color: #666;
      }
    }
  }

  .quick-actions {
    background: white;
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.08);

    h3 {
      font-size: 16px;
      margin-bottom: 15px;
      color: #333;
    }

    .action-buttons {
      display: flex;
      gap: 10px;

      button {
        padding: 10px 20px;
        background: #ff6b35;
        color: white;
        border: none;
        border-radius: 6px;
        cursor: pointer;
        font-size: 14px;

        &:hover {
          background: #ff5722;
        }
      }
    }
  }
}
</style>