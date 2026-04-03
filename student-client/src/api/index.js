import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000
})

export const seatApi = {
  list: () => api.get('/seat/list'),
  getAvailable: () => api.get('/seat/list').then(res => res.data.filter(s => s.status === 0)),
  getById: (id) => api.get(`/seat/${id}`)
}

export const reservationApi = {
  list: () => api.get('/reservation/list'),
  myList: (userId) => api.get('/reservation/list').then(res => res.data.filter(r => r.userId === userId)),
  create: (data) => api.post('/reservation/create', data),
  checkin: (id) => api.put(`/reservation/checkin/${id}`),
  checkout: (id) => api.put(`/reservation/checkout/${id}`),
  cancel: (id) => api.put(`/reservation/cancel/${id}`)
}

export const userApi = {
  getById: (id) => api.get(`/user/${id}`),
  update: (data) => api.put('/user', data)
}

export const authApi = {
  login: (data) => api.post('/auth/login', data)
}
