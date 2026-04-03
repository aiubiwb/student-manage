const api = require('../../utils/api.js');

Page({
  data: {
    activeTab: 'login',
    loginForm: {
      studentNoOrPhone: '',
      password: ''
    },
    registerForm: {
      studentNo: '',
      realName: '',
      phone: '',
      password: ''
    },
    resetForm: {
      phone: '',
      code: '',
      newPassword: ''
    },
    cooldown: 0
  },

  onLoad() {
    this.checkLogin();
  },

  checkLogin() {
    const userInfo = wx.getStorageSync('userInfo');
    if (userInfo) {
      wx.switchTab({
        url: '/pages/index/index'
      });
    }
  },

  switchTab(e) {
    this.setData({
      activeTab: e.currentTarget.dataset.tab
    });
  },

  onLoginPhoneInput(e) {
    this.setData({
      'loginForm.studentNoOrPhone': e.detail.value
    });
  },

  onLoginPasswordInput(e) {
    this.setData({
      'loginForm.password': e.detail.value
    });
  },

  onRegisterStudentNoInput(e) {
    this.setData({
      'registerForm.studentNo': e.detail.value
    });
  },

  onRegisterRealNameInput(e) {
    this.setData({
      'registerForm.realName': e.detail.value
    });
  },

  onRegisterPhoneInput(e) {
    this.setData({
      'registerForm.phone': e.detail.value
    });
  },

  onRegisterPasswordInput(e) {
    this.setData({
      'registerForm.password': e.detail.value
    });
  },

  onResetPhoneInput(e) {
    this.setData({
      'resetForm.phone': e.detail.value
    });
  },

  onResetCodeInput(e) {
    this.setData({
      'resetForm.code': e.detail.value
    });
  },

  onResetPasswordInput(e) {
    this.setData({
      'resetForm.newPassword': e.detail.value
    });
  },

  handleLogin() {
    const { studentNoOrPhone, password } = this.data.loginForm;
    if (!studentNoOrPhone || !password) {
      wx.showToast({ title: '请填写学号/手机号和密码', icon: 'none' });
      return;
    }

    api.student.login(this.data.loginForm).then(res => {
      if (res.success) {
        wx.setStorageSync('userInfo', res.user);
        wx.setStorageSync('token', res.token);
        wx.showToast({ title: '登录成功', icon: 'success' });
        setTimeout(() => {
          wx.switchTab({
            url: '/pages/index/index'
          });
        }, 1000);
      } else {
        wx.showToast({ title: res.message, icon: 'none' });
      }
    }).catch(err => {
      wx.showToast({ title: '登录失败', icon: 'none' });
    });
  },

  handleRegister() {
    const { studentNo, realName, phone, password } = this.data.registerForm;
    if (!studentNo || !realName || !phone || !password) {
      wx.showToast({ title: '请填写完整信息', icon: 'none' });
      return;
    }

    api.student.register(this.data.registerForm).then(res => {
      if (res.success) {
        wx.showToast({ title: '注册成功', icon: 'success' });
        this.setData({
          activeTab: 'login',
          'loginForm.studentNoOrPhone': studentNo
        });
      } else {
        wx.showToast({ title: res.message, icon: 'none' });
      }
    }).catch(err => {
      wx.showToast({ title: '注册失败', icon: 'none' });
    });
  },

  handleSendCode() {
    const { phone } = this.data.resetForm;
    if (!phone) {
      wx.showToast({ title: '请输入手机号', icon: 'none' });
      return;
    }

    api.student.sendCode({ phone }).then(res => {
      if (res.success) {
        wx.showToast({ title: '验证码已发送', icon: 'success' });
        this.startCooldown();
        if (res.code) {
          wx.showModal({
            title: '验证码（模拟）',
            content: res.code,
            showCancel: false
          });
        }
      } else {
        wx.showToast({ title: res.message, icon: 'none' });
      }
    }).catch(err => {
      wx.showToast({ title: '发送失败', icon: 'none' });
    });
  },

  handleResetPassword() {
    const { phone, code, newPassword } = this.data.resetForm;
    if (!phone || !code || !newPassword) {
      wx.showToast({ title: '请填写完整信息', icon: 'none' });
      return;
    }

    api.student.resetPassword(this.data.resetForm).then(res => {
      if (res.success) {
        wx.showToast({ title: '密码重置成功', icon: 'success' });
        this.setData({
          activeTab: 'login',
          'loginForm.password': newPassword
        });
      } else {
        wx.showToast({ title: res.message, icon: 'none' });
      }
    }).catch(err => {
      wx.showToast({ title: '重置失败', icon: 'none' });
    });
  },

  startCooldown() {
    this.setData({ cooldown: 60 });
    const timer = setInterval(() => {
      if (this.data.cooldown > 0) {
        this.setData({ cooldown: this.data.cooldown - 1 });
      } else {
        clearInterval(timer);
      }
    }, 1000);
  }
});
