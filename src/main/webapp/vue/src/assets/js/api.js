import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export default {
  // Auth
  login(data) {
    return api.post('/auth/login', data)
  },
  register(data) {
    return api.post('/auth/register', data)
  },
  getUser(username) {
    return api.get(`/auth/user/${username}`)
  },
  
  // Articles
  getArticles(params) {
    return api.get('/articles', { params })
  },
  getArticle(id) {
    return api.get(`/articles/${id}`)
  },
  getLatestArticles() {
    return api.get('/articles/latest')
  },
  
  // Admin
  createArticle(data) {
    return api.post('/articles', data)
  },
  updateArticle(id, data) {
    return api.put(`/articles/${id}`, data)
  },
  deleteArticle(id) {
    return api.delete(`/articles/${id}`)
  },
  
  // File upload
  uploadImage(file) {
    const formData = new FormData()
    formData.append('image', file)
    return api.post('/upload/image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  getUploadedImages() {
    return api.get('/upload/images')
  },
  getUsedImages() {
    return api.get('/upload/images/used')
  },
  deleteImage(filename) {
    return api.delete(`/upload/images/${filename}`)
  }
}