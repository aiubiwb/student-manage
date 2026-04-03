const BASE_URL = 'http://localhost:8080/api';

function request(url, method, data) {
  return new Promise((resolve, reject) => {
    wx.request({
      url: BASE_URL + url,
      method: method,
      data: data,
      header: {
        'Content-Type': 'application/json',
        'Authorization': wx.getStorageSync('token') || ''
      },
      success(res) {
        if (res.statusCode === 200) {
          resolve(res.data);
        } else {
          reject(res);
        }
      },
      fail(err) {
        reject(err);
      }
    });
  });
}

module.exports = {
  BASE_URL,

  student: {
    login: (data) => request('/student/login', 'POST', data),
    register: (data) => request('/student/register', 'POST', data),
    sendCode: (data) => request('/student/send-code', 'POST', data),
    resetPassword: (data) => request('/student/reset-password', 'POST', data),
    getInfo: () => request('/student/info', 'GET'),
    getInfoById: (id) => request('/student/info/' + id, 'GET'),
  },

  seat: {
    list: () => request('/seat/list', 'GET'),
    getById: (id) => request('/seat/' + id, 'GET'),
  },

  reservation: {
    create: (data) => request('/reservation/create', 'POST', data),
    list: () => request('/reservation/list', 'GET'),
    checkin: (id) => request('/reservation/checkin/' + id, 'PUT'),
    checkout: (id) => request('/reservation/checkout/' + id, 'PUT'),
    cancel: (id) => request('/reservation/cancel/' + id, 'PUT'),
  }
};
