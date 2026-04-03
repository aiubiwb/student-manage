const api = require('../../utils/api.js');

Page({
  data: {
    userInfo: null
  },

  onShow() {
    this.loadUserInfo();
  },

  async loadUserInfo() {
    const userInfo = wx.getStorageSync('userInfo');
    if (!userInfo) {
      wx.redirectTo({
        url: '/pages/login/login'
      });
      return;
    }

    try {
      const res = await api.student.getInfoById(userInfo.id);
      if (res && res.user) {
        wx.setStorageSync('userInfo', res.user);
        this.setData({ userInfo: res.user });
      } else {
        this.setData({ userInfo });
      }
    } catch (err) {
      console.error('获取用户信息失败', err);
      this.setData({ userInfo });
    }
  },

  getCreditClass(score) {
    if (score >= 90) return 'high';
    if (score >= 70) return 'medium';
    if (score >= 50) return 'low';
    return 'danger';
  },

  handleLogout() {
    wx.showModal({
      title: '确认退出',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.clearStorageSync();
          wx.redirectTo({
            url: '/pages/login/login'
          });
        }
      }
    });
  }
});
