import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000
})

api.interceptors.response.use(
  response => response.data,
  error => {
    console.error('API Error:', error)
    return Promise.reject(error)
  }
)

export const seatApi = {
  list: () => api.get('/seat/list'),
  getById: (id) => api.get(`/seat/${id}`),
  add: (data) => api.post('/seat', data),
  update: (data) => api.put('/seat', data),
  delete: (id) => api.delete(`/seat/${id}`)
}

export const reservationApi = {
  list: () => api.get('/reservation/list'),
  getById: (id) => api.get(`/reservation/${id}`),
  create: (data) => api.post('/reservation/create', data),
  checkin: (id) => api.put(`/reservation/checkin/${id}`),
  checkout: (id) => api.put(`/reservation/checkout/${id}`),
  cancel: (id) => api.put(`/reservation/cancel/${id}`),
  adminCancel: (id) => api.put(`/reservation/admin/cancel/${id}`)
}

export const userApi = {
  list: () => api.get('/user/list'),
  getById: (id) => api.get(`/user/${id}`),
  add: (data) => api.post('/user', data),
  update: (data) => api.put('/user', data),
  delete: (id) => api.delete(`/user/${id}`),
  resetPassword: (id) => api.put(`/user/reset-password/${id}`)
}
