"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_common = require("../../utils/common.js");
const utils_api = require("../../utils/api.js");
const utils_messageSocket = require("../../utils/message-socket.js");
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const store = common_vendor.useStore();
    const logChatEvent = (event, detail = "") => common_vendor.index.__f__("log", "at pages/message/index.vue:87", `【${event}】${detail}`);
    const currentTab = common_vendor.ref("chat");
    const loading = common_vendor.ref(false);
    const chatList = common_vendor.ref([]);
    const notices = common_vendor.ref([]);
    const socketListeners = [];
    const notificationUnreadCount = common_vendor.computed(() => {
      return store.state.notificationUnreadCount || 0;
    });
    const switchTab = (tab) => {
      currentTab.value = tab;
      logChatEvent("消息页签切换", `切换至 ${tab === "chat" ? "聊天列表" : "系统通知"}`);
      if (tab === "chat") {
        loadChatList();
      } else {
        loadNotices();
      }
    };
    const loadChatList = async () => {
      loading.value = true;
      logChatEvent("聊天列表加载", "开始请求最新会话");
      try {
        const res = await utils_api.messageApi.getSessions({ page: 1, size: 100 });
        if (res.code === 200 && res.data) {
          chatList.value = res.data.records || [];
          store.commit("replaceSessionUnread", chatList.value);
          logChatEvent("聊天列表加载成功", `共 ${chatList.value.length} 条`);
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/message/index.vue:124", "【聊天列表加载失败】", err);
      } finally {
        loading.value = false;
      }
    };
    const loadNotices = async () => {
      loading.value = true;
      logChatEvent("系统通知加载", "开始请求通知列表");
      try {
        const res = await utils_api.notificationApi.getList({ page: 1, size: 50 });
        if (res.code === 200 && res.data) {
          const list = res.data.records || [];
          notices.value = list;
          const unread = list.filter((item) => !item.readFlag).length;
          store.commit("setNotificationUnreadCount", unread);
          logChatEvent("系统通知加载成功", `共 ${list.length} 条，未读 ${unread} 条`);
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/message/index.vue:143", "【系统通知加载失败】", err);
      } finally {
        loading.value = false;
      }
    };
    const navigateToChat = (session) => {
      const params = [
        `sessionId=${session.sessionId}`,
        `targetName=${encodeURIComponent(session.targetName || "医生")}`,
        `targetRole=${session.targetRole}`,
        `doctorId=${session.doctorId}`,
        `patientId=${session.patientId}`
      ];
      logChatEvent("进入聊天页", `sessionId=${session.sessionId}`);
      common_vendor.index.navigateTo({
        url: `/pages/message/chat?${params.join("&")}`
      });
    };
    const viewNotice = async (notice) => {
      const details = buildNoticeDetail(notice);
      common_vendor.index.showModal({
        title: notice.title,
        content: details,
        showCancel: false
      });
      if (!notice.readFlag) {
        try {
          await utils_api.notificationApi.markRead(notice.id);
          notice.readFlag = 1;
          const current = store.state.notificationUnreadCount || 0;
          const next = current > 0 ? current - 1 : 0;
          store.commit("setNotificationUnreadCount", next);
        } catch (err) {
          common_vendor.index.__f__("error", "at pages/message/index.vue:178", "标记通知已读失败", err);
        }
      }
    };
    const renderLastMessage = (session) => {
      if (!session.lastMessagePreview) {
        return "暂无消息";
      }
      if (session.lastMessageType === "SYSTEM") {
        return `[系统] ${session.lastMessagePreview}`;
      }
      return session.lastMessagePreview;
    };
    const buildNoticeDetail = (notice) => {
      let content = notice.content || "";
      const payload = notice.payload || {};
      if (payload.appointmentTime) {
        content += `
预约时间：${formatAppointmentTime(payload.appointmentTime)}`;
      }
      if (payload.patientName) {
        content += `
患者：${payload.patientName} (${payload.patientContact || "无"})`;
      }
      if (payload.doctorName) {
        content += `
医生：${payload.doctorName}`;
      }
      if (payload.status) {
        content += `
状态：${mapStatusLabel(payload.status)}`;
      }
      return content;
    };
    const formatAppointmentTime = (value) => {
      if (!value)
        return "";
      return utils_common.formatDate(value, "YYYY-MM-DD HH:mm");
    };
    const mapStatusLabel = (status) => {
      if (!status)
        return "";
      const key = String(status).toLowerCase();
      const map = {
        booked: "已预约",
        pending: "待就诊",
        completed: "已完成",
        cancelled: "已取消",
        canceled: "已取消",
        rejected: "已拒绝",
        accepted: "已接受"
      };
      return map[key] || status;
    };
    const handleSessionUpdated = (session) => {
      if (!session || !session.sessionId)
        return;
      const idx = chatList.value.findIndex((item) => item.sessionId === session.sessionId);
      if (idx > -1) {
        chatList.value.splice(idx, 1);
      }
      chatList.value.unshift(session);
      logChatEvent("会话实时更新", `sessionId=${session.sessionId}`);
    };
    const handleRealtimeNotification = (notification) => {
      if (!notification)
        return;
      notices.value = [notification, ...notices.value];
      if (!notification.readFlag) {
        const current = store.state.notificationUnreadCount || 0;
        store.commit("setNotificationUnreadCount", current + 1);
      }
      logChatEvent("收到系统通知推送", `通知ID=${notification.id || "-"}`);
    };
    const registerSocketListeners = () => {
      const sessionHandler = (session) => handleSessionUpdated(session);
      const noticeHandler = (notification) => handleRealtimeNotification(notification);
      utils_messageSocket.messageSocket.on("SESSION_UPDATED", sessionHandler);
      utils_messageSocket.messageSocket.on("NOTIFICATION", noticeHandler);
      socketListeners.push(["SESSION_UPDATED", sessionHandler], ["NOTIFICATION", noticeHandler]);
      logChatEvent("Socket监听注册", "已监听 SESSION_UPDATED & NOTIFICATION");
    };
    const cleanupSocketListeners = () => {
      socketListeners.forEach(([type, handler]) => {
        utils_messageSocket.messageSocket.off(type, handler);
      });
      socketListeners.length = 0;
      logChatEvent("Socket监听清理", "消息页销毁，移除全部监听器");
    };
    common_vendor.onMounted(() => {
      loadChatList();
      registerSocketListeners();
    });
    common_vendor.onUnmounted(() => {
      cleanupSocketListeners();
    });
    common_vendor.onShow(() => {
      if (currentTab.value === "chat") {
        loadChatList();
      } else {
        loadNotices();
      }
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: currentTab.value === "chat" ? 1 : "",
        b: common_vendor.o(($event) => switchTab("chat")),
        c: notificationUnreadCount.value > 0
      }, notificationUnreadCount.value > 0 ? {} : {}, {
        d: currentTab.value === "notice" ? 1 : "",
        e: common_vendor.o(($event) => switchTab("notice")),
        f: currentTab.value === "chat"
      }, currentTab.value === "chat" ? common_vendor.e({
        g: loading.value
      }, loading.value ? {} : chatList.value.length === 0 ? {} : {
        i: common_vendor.f(chatList.value, (item, k0, i0) => {
          return common_vendor.e({
            a: item.targetAvatar || common_vendor.unref(utils_common.getDefaultAvatar)(item.targetRole || "patient"),
            b: common_vendor.t(item.targetName),
            c: common_vendor.t(common_vendor.unref(utils_common.formatRelativeTime)(item.lastMessageTime)),
            d: common_vendor.t(renderLastMessage(item)),
            e: item.unreadCount > 0
          }, item.unreadCount > 0 ? {
            f: common_vendor.t(item.unreadCount > 99 ? "99+" : item.unreadCount)
          } : {}, {
            g: item.sessionId,
            h: common_vendor.o(($event) => navigateToChat(item), item.sessionId)
          });
        })
      }, {
        h: chatList.value.length === 0
      }) : common_vendor.e({
        j: loading.value
      }, loading.value ? {} : notices.value.length === 0 ? {} : {
        l: common_vendor.f(notices.value, (item, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(item.title),
            b: !item.readFlag ? 1 : "",
            c: !item.readFlag
          }, !item.readFlag ? {} : {}, {
            d: common_vendor.t(common_vendor.unref(utils_common.formatRelativeTime)(item.createdAt)),
            e: common_vendor.t(item.content),
            f: item.payload
          }, item.payload ? common_vendor.e({
            g: item.payload.patientName
          }, item.payload.patientName ? {
            h: common_vendor.t(item.payload.patientName),
            i: common_vendor.t(item.payload.patientContact ? "(" + item.payload.patientContact + ")" : "")
          } : {}, {
            j: item.payload.doctorName
          }, item.payload.doctorName ? {
            k: common_vendor.t(item.payload.doctorName)
          } : {}, {
            l: item.payload.appointmentTime
          }, item.payload.appointmentTime ? {
            m: common_vendor.t(formatAppointmentTime(item.payload.appointmentTime))
          } : {}, {
            n: item.payload.status
          }, item.payload.status ? {
            o: common_vendor.t(mapStatusLabel(item.payload.status))
          } : {}) : {}, {
            p: item.id,
            q: common_vendor.o(($event) => viewNotice(item), item.id)
          });
        })
      }, {
        k: notices.value.length === 0
      }));
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-780fc0ad"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/message/index.js.map
