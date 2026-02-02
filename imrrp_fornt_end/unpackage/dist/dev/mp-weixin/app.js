"use strict";
Object.defineProperty(exports, Symbol.toStringTag, { value: "Module" });
const common_vendor = require("./common/vendor.js");
const utils_routerGuard = require("./utils/router-guard.js");
const utils_messageSocket = require("./utils/message-socket.js");
const store_index = require("./store/index.js");
if (!Math) {
  "./pages/login/index.js";
  "./pages/home/index.js";
  "./pages/home/article-detail.js";
  "./pages/appointment/index.js";
  "./pages/appointment/resource-detail.js";
  "./pages/appointment/appointment-form.js";
  "./pages/message/index.js";
  "./pages/message/chat.js";
  "./pages/profile/index.js";
  "./pages/profile/health-record.js";
  "./pages/profile/my-appointments.js";
  "./pages/profile/doctor-appointments.js";
  "./pages/ai-consult/index.js";
  "./pages/register/index.js";
}
const _sfc_main = {
  __name: "App",
  setup(__props) {
    const store = common_vendor.useStore();
    const logAppEvent = (event, detail = "") => common_vendor.index.__f__("log", "at App.vue:8", `【${event}】${detail}`);
    common_vendor.onLaunch(() => {
      logAppEvent("应用启动", "载入缓存中的用户与会话信息");
      const userInfo = common_vendor.index.getStorageSync("userInfo");
      if (userInfo) {
        store.commit("setUserInfo", userInfo);
      }
      const storedRoleSource = (userInfo == null ? void 0 : userInfo.userType) || common_vendor.index.getStorageSync("userRole");
      if (storedRoleSource) {
        store.commit("setUserRole", storedRoleSource);
      }
      const token = common_vendor.index.getStorageSync("token");
      if (token) {
        store.commit("setToken", token);
        logAppEvent("WebSocket预连接", "检测到本地 token，自动建立聊天连接");
        utils_messageSocket.messageSocket.connect();
      }
      utils_routerGuard.setupRouterGuard(store);
    });
    common_vendor.onShow(() => {
      logAppEvent("应用前台", "刷新当前页面的登录态校验");
      const pages = getCurrentPages();
      if (pages && pages.length > 0) {
        const currentPage = pages[pages.length - 1];
        const currentPath = "/" + currentPage.route;
        utils_routerGuard.checkAuthAndRedirect(store, currentPath);
      }
    });
    common_vendor.onHide(() => {
      logAppEvent("应用后台", "记录当前 App 状态切换");
    });
    return () => {
    };
  }
};
function createApp() {
  const app = common_vendor.createSSRApp(_sfc_main);
  app.use(store_index.store);
  return {
    app
  };
}
createApp().app.mount("#app");
exports.createApp = createApp;
//# sourceMappingURL=../.sourcemap/mp-weixin/app.js.map
