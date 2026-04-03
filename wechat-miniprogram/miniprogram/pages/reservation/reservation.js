const api = require('../../utils/api.js');

Page({
  data: {
    activeTab: 'pending',
    reservations: [],
    filteredReservations: [],
    statusMap: {
      0: '待签到',
      1: '进行中',
      2: '已完成',
      3: '已取消',
      4: '违约'
    }
  },

  onShow() {
    this.checkLogin();
    this.loadReservations();
  },

  checkLogin() {
    const userInfo = wx.getStorageSync('userInfo');
    if (!userInfo) {
      wx.redirectTo({
        url: '/pages/login/login'
      });
      return;
    }
  },

  loadReservations() {
    api.reservation.list().then(res => {
      if (Array.isArray(res)) {
        const userInfo = wx.getStorageSync('userInfo');
        const userReservations = res.filter(item => item.userId === userInfo.id);
        this.setData({ reservations: userReservations });
        this.filterReservations();
      } else {
        this.setData({ reservations: [], filteredReservations: [] });
      }
    }).catch(err => {
      console.error('加载预约记录失败', err);
      this.setData({ reservations: [], filteredReservations: [] });
    });
  },

  switchTab(e) {
    this.setData({
      activeTab: e.currentTarget.dataset.tab
    });
    this.filterReservations();
  },

  filterReservations() {
    const statusMap = {
      'pending': 0,
      'active': 1,
      'completed': 2,
      'cancelled': 3
    };
    const status = statusMap[this.data.activeTab];
    const filtered = this.data.reservations.filter(item => item.status === status);
    this.setData({ filteredReservations: filtered });
  },

  getStatusText(status) {
    return this.data.statusMap[status] || '未知';
  },

  formatTime(time) {
    if (!time) return '--:--';
    if (typeof time === 'string') {
      return time.substring(0, 5);
    }
    return time;
  },

  handleCheckin(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '确认签到',
      content: '确定要签到吗？',
      success: (res) => {
        if (res.confirm) {
          api.reservation.checkin(id).then(res => {
            if (res.success) {
              wx.showToast({ title: res.message, icon: 'success' });
              this.loadReservations();
            } else {
              wx.showToast({ title: res.message, icon: 'none' });
            }
          }).catch(err => {
            wx.showToast({ title: '签到失败', icon: 'none' });
          });
        }
      }
    });
  },

  handleCheckout(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '确认签退',
      content: '确定要签退吗？',
      success: (res) => {
        if (res.confirm) {
          api.reservation.checkout(id).then(res => {
            if (res.success) {
              wx.showToast({ title: res.message, icon: 'success' });
              this.loadReservations();
            } else {
              wx.showToast({ title: res.message, icon: 'none' });
            }
          }).catch(err => {
            wx.showToast({ title: '签退失败', icon: 'none' });
          });
        }
      }
    });
  },

  handleCancel(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '确认取消',
      content: '取消预约将扣除10信用分，确定要取消吗？',
      success: (res) => {
        if (res.confirm) {
          api.reservation.cancel(id).then(res => {
            if (res.success) {
              wx.showToast({ title: res.message, icon: 'success' });
              this.loadReservations();
            } else {
              wx.showToast({ title: res.message, icon: 'none' });
            }
          }).catch(err => {
            wx.showToast({ title: '取消失败', icon: 'none' });
          });
        }
      }
    });
  }
});
