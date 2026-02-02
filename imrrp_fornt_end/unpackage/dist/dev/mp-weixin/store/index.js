"use strict";
const common_vendor = require("../common/vendor.js");
const utils_api = require("../utils/api.js");
const utils_messageSocket = require("../utils/message-socket.js");
const TAB_BAR_INDEX = 2;
const logStoreEvent = (event, detail = "") => common_vendor.index.__f__("log", "at store/index.js:6", `【${event}】${detail}`);
const invokeTabBarSafely = (action) => {
  if (typeof common_vendor.index === "undefined" || typeof action !== "function")
    return;
  try {
    const result = action();
    if (result && typeof result.then === "function") {
      result.catch((err) => {
        common_vendor.index.__f__("warn", "at store/index.js:14", "更新 TabBar 角标失败:", (err == null ? void 0 : err.errMsg) || err);
      });
    }
  } catch (error) {
    common_vendor.index.__f__("warn", "at store/index.js:18", "更新 TabBar 角标失败:", (error == null ? void 0 : error.errMsg) || error);
  }
};
const applyUnreadBadge = (count) => {
  if (count > 0) {
    invokeTabBarSafely(() => common_vendor.index.setTabBarBadge({
      index: TAB_BAR_INDEX,
      text: count > 99 ? "99+" : count.toString(),
      fail: (err) => common_vendor.index.__f__("warn", "at store/index.js:27", "设置 TabBar 角标失败:", (err == null ? void 0 : err.errMsg) || err)
    }));
  } else {
    invokeTabBarSafely(() => common_vendor.index.removeTabBarBadge({
      index: TAB_BAR_INDEX,
      fail: (err) => common_vendor.index.__f__("warn", "at store/index.js:32", "移除 TabBar 角标失败:", (err == null ? void 0 : err.errMsg) || err)
    }));
  }
};
const normalizeUserRole = (role) => {
  const value = typeof role === "string" ? role.toLowerCase() : "";
  return value === "doctor" ? "doctor" : "patient";
};
const store = common_vendor.createStore({
  state: {
    // 用户信息
    userInfo: null,
    // 登录token
    token: "",
    // 未读消息数
    unreadCount: 0,
    // 用户角色：patient-患者，doctor-医生
    userRole: "patient",
    // 各会话未读计数
    sessionUnreadMap: {},
    // 系统通知未读数量
    notificationUnreadCount: 0
  },
  mutations: {
    // 设置用户信息
    setUserInfo(state, userInfo) {
      state.userInfo = userInfo;
      common_vendor.index.setStorageSync("userInfo", userInfo);
    },
    // 设置token
    setToken(state, token) {
      state.token = token;
      common_vendor.index.setStorageSync("token", token);
    },
    // 设置未读消息数（总数）
    setUnreadCount(state, count) {
      state.unreadCount = count;
      applyUnreadBadge(count);
    },
    // 批量替换会话未读
    replaceSessionUnread(state, sessions = []) {
      const map = {};
      sessions.forEach((item) => {
        if (item && item.sessionId) {
          map[item.sessionId] = item.unreadCount || 0;
        }
      });
      state.sessionUnreadMap = map;
      const sessionTotal = Object.values(map).reduce((sum, val) => sum + (val || 0), 0);
      const total = sessionTotal + (state.notificationUnreadCount || 0);
      state.unreadCount = total;
      applyUnreadBadge(total);
    },
    // 更新单个会话未读
    updateSessionUnread(state, payload) {
      if (!payload || !payload.sessionId)
        return;
      state.sessionUnreadMap = {
        ...state.sessionUnreadMap,
        [payload.sessionId]: payload.unreadCount || 0
      };
      const sessionTotal = Object.values(state.sessionUnreadMap).reduce((sum, val) => sum + (val || 0), 0);
      const total = sessionTotal + (state.notificationUnreadCount || 0);
      state.unreadCount = total;
      applyUnreadBadge(total);
    },
    // 设置系统通知未读数量
    setNotificationUnreadCount(state, count) {
      state.notificationUnreadCount = count || 0;
      const sessionTotal = Object.values(state.sessionUnreadMap).reduce((sum, val) => sum + (val || 0), 0);
      const total = sessionTotal + state.notificationUnreadCount;
      state.unreadCount = total;
      applyUnreadBadge(total);
    },
    // 设置用户角色
    setUserRole(state, role) {
      const normalizedRole = normalizeUserRole(role);
      state.userRole = normalizedRole;
      common_vendor.index.setStorageSync("userRole", normalizedRole);
    },
    // 清除用户信息（退出登录）
    clearUserInfo(state) {
      state.userInfo = null;
      state.token = "";
      state.unreadCount = 0;
      state.sessionUnreadMap = {};
      state.notificationUnreadCount = 0;
      common_vendor.index.removeStorageSync("userInfo");
      common_vendor.index.removeStorageSync("token");
      common_vendor.index.removeStorageSync("userRole");
      applyUnreadBadge(0);
      utils_messageSocket.messageSocket.close(true);
      logStoreEvent("账号退出登录", "清理本地缓存并断开 WebSocket");
    }
  },
  actions: {
    // 登录
    async login({ commit }, { username, password }) {
      try {
        const res = await utils_api.authApi.login({ username, password });
        if (res.code === 200 && res.data) {
          const { token, userInfo } = res.data;
          commit("setToken", token);
          commit("setUserInfo", userInfo);
          commit("setUserRole", userInfo.userType || "patient");
          utils_messageSocket.messageSocket.connect(true);
          logStoreEvent("账号登录成功", "强制重连 WebSocket，准备接收聊天消息");
          return { success: true, data: userInfo };
        } else {
          throw new Error(res.message || "登录失败");
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at store/index.js:150", "登录失败:", error);
        throw error;
      }
    },
    // 注册
    async register({ commit }, registerData) {
      try {
        const registerParams = {
          username: registerData.username,
          nickname: registerData.nickname ? registerData.nickname.trim() : "",
          password: registerData.password,
          confirmPassword: registerData.confirmPassword || registerData.password,
          contact: registerData.contact,
          userType: registerData.userType || "patient",
          province: registerData.province || "",
          cityName: registerData.cityName || registerData.city || "",
          district: registerData.district || "",
          region: registerData.region || "",
          certificateImage: registerData.certificateImage || "",
          specialtyKeywords: registerData.specialtyKeywords || []
        };
        const res = await utils_api.authApi.register(registerParams);
        if (res.code === 200 && res.data) {
          const userInfo = res.data;
          return {
            success: true,
            data: userInfo,
            message: res.message || "注册成功，请登录"
          };
        } else {
          throw new Error(res.message || "注册失败");
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at store/index.js:189", "注册失败:", error);
        throw error;
      }
    },
    // 退出登录
    async logout({ commit }) {
      try {
        await utils_api.authApi.logout();
      } catch (error) {
        common_vendor.index.__f__("error", "at store/index.js:198", "登出失败:", error);
      } finally {
        commit("clearUserInfo");
      }
    }
  },
  getters: {
    // 是否已登录
    isLoggedIn: (state) => !!state.token,
    // 是否为医生
    isDoctor: (state) => state.userRole === "doctor"
  }
});
utils_messageSocket.messageSocket.on("SESSION_UPDATED", (session) => {
  if (session && session.sessionId) {
    store.commit("updateSessionUnread", {
      sessionId: session.sessionId,
      unreadCount: session.unreadCount || 0
    });
    logStoreEvent("全局会话未读同步", `sessionId=${session.sessionId}`);
  }
});
exports.store = store;
//# sourceMappingURL=../../.sourcemap/mp-weixin/store/index.js.map
