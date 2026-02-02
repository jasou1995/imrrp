"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_common = require("../../utils/common.js");
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const store = common_vendor.useStore();
    const userInfo = common_vendor.computed(() => store.state.userInfo || {});
    const isDoctor = common_vendor.computed(() => store.getters.isDoctor);
    const defaultAvatar = common_vendor.computed(() => {
      const userType = userInfo.value.userType || userInfo.value.role || "patient";
      return utils_common.getDefaultAvatar(userType);
    });
    const changeAvatar = async () => {
    };
    const navigateToHealthRecord = () => {
      common_vendor.index.navigateTo({
        url: "/pages/profile/health-record"
      });
    };
    const navigateToAppointments = () => {
      const url = isDoctor.value ? "/pages/profile/doctor-appointments" : "/pages/profile/my-appointments";
      common_vendor.index.navigateTo({
        url
      });
    };
    const navigateToSettings = () => {
      common_vendor.index.showToast({
        title: "功能开发中",
        icon: "none"
      });
    };
    const handleLogout = () => {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定要退出登录吗？",
        success: (res) => {
          if (res.confirm) {
            store.dispatch("logout");
            common_vendor.index.reLaunch({
              url: "/pages/home/index"
            });
          }
        }
      });
    };
    common_vendor.onMounted(() => {
      if (!store.getters.isLoggedIn) {
        common_vendor.index.reLaunch({ url: "/pages/login/index" });
      }
    });
    return (_ctx, _cache) => {
      return {
        a: userInfo.value.avatar || defaultAvatar.value,
        b: common_vendor.o(changeAvatar),
        c: common_vendor.t(userInfo.value.nickname || "未登录"),
        d: common_vendor.t((userInfo.value.userType || userInfo.value.role) === "doctor" ? "医生" : "普通用户"),
        e: common_vendor.n((userInfo.value.userType || userInfo.value.role) === "doctor" ? "doctor" : "patient"),
        f: common_vendor.o(navigateToHealthRecord),
        g: common_vendor.o(navigateToAppointments),
        h: common_vendor.o(navigateToSettings),
        i: common_vendor.o(handleLogout)
      };
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-201c0da5"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/profile/index.js.map
