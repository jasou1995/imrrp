"use strict";
const common_vendor = require("../common/vendor.js");
const publicPages = [
  "/pages/login/index",
  "/pages/register/index"
];
function requiresAuth(path) {
  if (publicPages.includes(path)) {
    return false;
  }
  return true;
}
function isLoggedIn(store) {
  return store.getters.isLoggedIn || !!store.state.token;
}
function setupRouterGuard(store) {
  common_vendor.index.addInterceptor("navigateTo", {
    invoke(args) {
      const path = args.url.split("?")[0];
      if (requiresAuth(path) && !isLoggedIn(store)) {
        common_vendor.index.showToast({
          title: "请先登录",
          icon: "none"
        });
        common_vendor.index.reLaunch({
          url: "/pages/login/index"
        });
        return false;
      }
      return true;
    }
  });
  common_vendor.index.addInterceptor("switchTab", {
    invoke(args) {
      const path = args.url.split("?")[0];
      if (requiresAuth(path) && !isLoggedIn(store)) {
        common_vendor.index.showToast({
          title: "请先登录",
          icon: "none"
        });
        common_vendor.index.reLaunch({
          url: "/pages/login/index"
        });
        return false;
      }
      return true;
    }
  });
  common_vendor.index.addInterceptor("redirectTo", {
    invoke(args) {
      const path = args.url.split("?")[0];
      if (requiresAuth(path) && !isLoggedIn(store)) {
        common_vendor.index.showToast({
          title: "请先登录",
          icon: "none"
        });
        common_vendor.index.reLaunch({
          url: "/pages/login/index"
        });
        return false;
      }
      return true;
    }
  });
  common_vendor.index.addInterceptor("reLaunch", {
    invoke(args) {
      const path = args.url.split("?")[0];
      if (requiresAuth(path) && !isLoggedIn(store)) {
        common_vendor.index.showToast({
          title: "请先登录",
          icon: "none"
        });
        common_vendor.index.reLaunch({
          url: "/pages/login/index"
        });
        return false;
      }
      return true;
    }
  });
}
function checkAuthAndRedirect(store, currentPath) {
  if (isLoggedIn(store)) {
    if (currentPath === "/pages/login/index" || currentPath === "/pages/register/index") {
      common_vendor.index.switchTab({
        url: "/pages/home/index"
      });
      return;
    }
  }
  if (requiresAuth(currentPath) && !isLoggedIn(store)) {
    if (currentPath !== "/pages/login/index") {
      common_vendor.index.reLaunch({
        url: "/pages/login/index"
      });
    }
  }
}
exports.checkAuthAndRedirect = checkAuthAndRedirect;
exports.setupRouterGuard = setupRouterGuard;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/router-guard.js.map
