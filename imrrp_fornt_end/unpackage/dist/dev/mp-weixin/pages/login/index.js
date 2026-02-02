"use strict";
const common_vendor = require("../../common/vendor.js");
const common_assets = require("../../common/assets.js");
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const store = common_vendor.useStore();
    const loading = common_vendor.ref(false);
    const formData = common_vendor.ref({
      username: "",
      password: ""
    });
    const redirectIfLoggedIn = () => {
      const hasToken = store.getters.isLoggedIn || !!common_vendor.index.getStorageSync("token");
      if (hasToken) {
        common_vendor.index.switchTab({
          url: "/pages/home/index"
        });
      }
    };
    common_vendor.onShow(() => {
      redirectIfLoggedIn();
    });
    const handleLogin = async () => {
      if (!formData.value.username.trim()) {
        common_vendor.index.showToast({
          title: "请输入用户名",
          icon: "none"
        });
        return;
      }
      if (!formData.value.password.trim()) {
        common_vendor.index.showToast({
          title: "请输入密码",
          icon: "none"
        });
        return;
      }
      if (formData.value.password.length < 6) {
        common_vendor.index.showToast({
          title: "密码长度不能少于6位",
          icon: "none"
        });
        return;
      }
      loading.value = true;
      try {
        const result = await store.dispatch("login", {
          username: formData.value.username,
          password: formData.value.password
        });
        if (result.success) {
          common_vendor.index.showToast({
            title: "登录成功",
            icon: "success"
          });
          setTimeout(() => {
            common_vendor.index.switchTab({
              url: "/pages/home/index"
            });
          }, 1500);
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/login/index.vue:124", "登录失败:", error);
        common_vendor.index.showToast({
          title: error.message || "登录失败，请稍后重试",
          icon: "none"
        });
      } finally {
        loading.value = false;
      }
    };
    const navigateToRegister = () => {
      common_vendor.index.navigateTo({
        url: "/pages/register/index"
      });
    };
    return (_ctx, _cache) => {
      return {
        a: common_assets._imports_0,
        b: formData.value.username,
        c: common_vendor.o(($event) => formData.value.username = $event.detail.value),
        d: formData.value.password,
        e: common_vendor.o(($event) => formData.value.password = $event.detail.value),
        f: common_vendor.t(loading.value ? "登录中..." : "登录"),
        g: loading.value ? 1 : "",
        h: loading.value,
        i: common_vendor.o(handleLogin),
        j: common_vendor.o(navigateToRegister)
      };
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-d08ef7d4"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/login/index.js.map
