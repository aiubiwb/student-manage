const api = require('../../utils/api.js');

Page({
  data: {
    userInfo: null,
    seats: [],
    selectedDate: '',
    selectedFloorIndex: 0,
    floors: ['全部楼层', '1楼', '2楼', '3楼', '4楼'],
    showBookingModal: false,
    selectedSeat: null,
    startTime: '08:00',
    endTime: '23:59'
  },

  onLoad() {
    this.checkLogin();
    this.setDefaultDate();
  },

  onShow() {
    this.checkLogin();
    this.loadUserInfo();
    this.loadSeats();
  },

  checkLogin() {
    const userInfo = wx.getStorageSync('userInfo');
    if (!userInfo) {
      wx.redirectTo({
        url: '/pages/login/login'
      });
      return;
    }
    this.setData({ userInfo });
  },

  setDefaultDate() {
    const today = new Date();
    const date = today.toISOString().split('T')[0];
    this.setData({ selectedDate: date });
  },

  async loadUserInfo() {
    const userInfo = wx.getStorageSync('userInfo');
    if (userInfo) {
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
    }
  },

  loadSeats() {
    api.seat.list().then(res => {
      if (Array.isArray(res)) {
        this.setData({ seats: res });
      } else {
        this.setData({ seats: [] });
      }
    }).catch(err => {
      console.error('加载座位失败', err);
    });
  },

  getCreditClass(score) {
    if (score >= 90) return 'high';
    if (score >= 70) return 'medium';
    if (score >= 50) return 'low';
    return 'danger';
  },

  getDefaultStartTime() {
    const now = new Date();
    const hours = now.getHours();
    const minutes = now.getMinutes();
    if (minutes > 0) {
      return String(hours + 1).padStart(2, '0') + ':00';
    }
    return String(hours).padStart(2, '0') + ':00';
  },

  onDateChange(e) {
    this.setData({
      selectedDate: e.detail.value
    });
  },

  onFloorChange(e) {
    this.setData({
      selectedFloorIndex: e.detail.value
    });
  },

  onSeatTap(e) {
    const seat = e.currentTarget.dataset.seat;
    if (seat.status !== 0) {
      let msg = '该座位不可预约';
      if (seat.status === 1) msg = '该座位已被占用';
      else if (seat.status === 2) msg = '该座位维护中';
      else if (seat.status === 3) msg = '该座位已禁用';
      wx.showToast({ title: msg, icon: 'none' });
      return;
    }

    const today = new Date().toISOString().split('T')[0];
    const isToday = this.data.selectedDate === today;

    this.setData({
      showBookingModal: true,
      selectedSeat: seat,
      startTime: isToday ? this.getDefaultStartTime() : '08:00',
      endTime: '23:59'
    });
  },

  closeModal() {
    this.setData({
      showBookingModal: false,
      selectedSeat: null
    });
  },

  onStartTimeChange(e) {
    this.setData({
      startTime: e.detail.value
    });
  },

  onEndTimeChange(e) {
    this.setData({
      endTime: e.detail.value
    });
  },

  confirmBooking() {
    const { selectedSeat, selectedDate, startTime, endTime, userInfo } = this.data;

    if (!selectedSeat) {
      wx.showToast({ title: '请选择座位', icon: 'none' });
      return;
    }

    if (startTime >= endTime) {
      wx.showToast({ title: '结束时间必须晚于开始时间', icon: 'none' });
      return;
    }

    api.reservation.create({
      userId: userInfo.id,
      seatId: selectedSeat.id,
      reservationDate: selectedDate,
      startTime: startTime,
      endTime: endTime
    }).then(res => {
      if (res.success) {
        wx.showToast({ title: res.message, icon: 'success' });
        this.closeModal();
        this.loadSeats();
      } else {
        wx.showToast({ title: res.message, icon: 'none' });
      }
    }).catch(err => {
      wx.showToast({ title: '预约失败', icon: 'none' });
    });
  }
});
