"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_common = require("../../utils/common.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "my-appointments",
  setup(__props) {
    const currentStatus = common_vendor.ref("all");
    const statusOptions = [
      { label: "全部", value: "all" },
      { label: "已预约", value: "booked" },
      { label: "待就诊", value: "pending" },
      { label: "已完成", value: "completed" },
      { label: "已取消", value: "cancelled" }
    ];
    const appointments = common_vendor.ref([]);
    const loading = common_vendor.ref(false);
    const page = common_vendor.ref(1);
    const hasMore = common_vendor.ref(true);
    const switchStatus = (status) => {
      currentStatus.value = status;
      loadAppointments(true);
    };
    const loadAppointments = async (reset = false) => {
      if (loading.value || !hasMore.value && !reset)
        return;
      loading.value = true;
      try {
        const currentPage = reset ? 1 : page.value;
        const res = await utils_api.appointmentApi.getPatientAppointments({
          status: currentStatus.value === "all" ? "" : currentStatus.value,
          page: currentPage,
          size: 10
        });
        if (res.code === 200 && res.data) {
          const { records, total } = res.data;
          const formattedData = records.map((item) => ({
            id: item.id,
            doctorId: item.doctorId,
            doctorName: item.doctorName || "医生",
            appointmentTime: new Date(item.appointmentTime),
            patientName: item.patientName || "患者",
            status: item.status,
            symptomDescription: item.symptomDescription,
            remark: item.remark,
            doctorResponse: item.doctorResponse
          }));
          if (reset) {
            appointments.value = formattedData;
            page.value = 1;
          } else {
            appointments.value = [...appointments.value, ...formattedData];
            page.value++;
          }
          hasMore.value = appointments.value.length < total;
        } else {
          common_vendor.index.showToast({
            title: res.message || "加载失败",
            icon: "none"
          });
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/profile/my-appointments.vue:139", "加载预约列表失败:", err);
        common_vendor.index.showToast({
          title: "加载失败，请重试",
          icon: "none"
        });
      } finally {
        loading.value = false;
        common_vendor.index.stopPullDownRefresh();
      }
    };
    const getStatusText = (status) => {
      const statusMap = {
        booked: "已预约",
        pending: "待就诊",
        completed: "已完成",
        cancelled: "已取消"
      };
      return statusMap[status] || "未知";
    };
    const cancelAppointment = (item) => {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定要取消这个预约吗？",
        success: async (res) => {
          if (res.confirm) {
            try {
              common_vendor.index.showLoading({
                title: "取消中..."
              });
              const result = await utils_api.appointmentApi.cancelAppointment(item.id);
              common_vendor.index.hideLoading();
              if (result.code === 200) {
                common_vendor.index.showToast({
                  title: "取消成功",
                  icon: "success"
                });
                loadAppointments(true);
              } else {
                common_vendor.index.showToast({
                  title: result.message || "取消失败",
                  icon: "none"
                });
              }
            } catch (err) {
              common_vendor.index.hideLoading();
              common_vendor.index.showToast({
                title: err.message || "取消失败",
                icon: "none"
              });
            }
          }
        }
      });
    };
    const completeAppointment = (item) => {
      common_vendor.index.showModal({
        title: "提示",
        content: "确认已完成就诊吗？",
        success: async (res) => {
          if (res.confirm) {
            try {
              common_vendor.index.showLoading({
                title: "确认中..."
              });
              const result = await utils_api.appointmentApi.completeAppointment(item.id);
              common_vendor.index.hideLoading();
              if (result.code === 200) {
                common_vendor.index.showToast({
                  title: "确认成功",
                  icon: "success"
                });
                loadAppointments(true);
              } else {
                common_vendor.index.showToast({
                  title: result.message || "确认失败",
                  icon: "none"
                });
              }
            } catch (err) {
              common_vendor.index.hideLoading();
              common_vendor.index.showToast({
                title: err.message || "确认失败",
                icon: "none"
              });
            }
          }
        }
      });
    };
    const viewDetail = (item) => {
      let content = `医生：${item.doctorName}
预约时间：${utils_common.formatDate(item.appointmentTime, "YYYY-MM-DD HH:mm")}
状态：${getStatusText(item.status)}`;
      if (item.symptomDescription) {
        content += `
病情描述：${item.symptomDescription}`;
      }
      if (item.remark) {
        content += `
备注：${item.remark}`;
      }
      if (item.doctorResponse) {
        content += `
医生回复：${item.doctorResponse}`;
      }
      common_vendor.index.showModal({
        title: "预约详情",
        content,
        showCancel: false
      });
    };
    const navigateToChatWithSession = (session) => {
      const params = [
        `sessionId=${session.sessionId}`,
        `targetName=${encodeURIComponent(session.targetName || "医生")}`,
        `targetRole=${session.targetRole}`,
        `doctorId=${session.doctorId}`,
        `patientId=${session.patientId}`
      ];
      common_vendor.index.navigateTo({
        url: `/pages/message/chat?${params.join("&")}`
      });
    };
    const contactDoctor = async (item) => {
      if (!item.doctorId) {
        common_vendor.index.showToast({
          title: "无法找到医生信息",
          icon: "none"
        });
        return;
      }
      try {
        const res = await utils_api.messageApi.createSession({ doctorId: item.doctorId });
        if (res.code === 200 && res.data) {
          navigateToChatWithSession(res.data);
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/profile/my-appointments.vue:291", "联系医生失败", err);
        common_vendor.index.showToast({
          title: err.message || "建立会话失败",
          icon: "none"
        });
      }
    };
    common_vendor.onPullDownRefresh(() => {
      hasMore.value = true;
      loadAppointments(true);
    });
    common_vendor.onReachBottom(() => {
      loadAppointments();
    });
    common_vendor.onMounted(() => {
      loadAppointments(true);
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.f(statusOptions, (status, k0, i0) => {
          return {
            a: common_vendor.t(status.label),
            b: status.value,
            c: currentStatus.value === status.value ? 1 : "",
            d: common_vendor.o(($event) => switchStatus(status.value), status.value)
          };
        }),
        b: loading.value
      }, loading.value ? {} : appointments.value.length === 0 ? {} : {
        d: common_vendor.f(appointments.value, (item, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(item.doctorName),
            b: common_vendor.t(getStatusText(item.status)),
            c: common_vendor.n(item.status),
            d: common_vendor.t(item.doctorName),
            e: common_vendor.t(common_vendor.unref(utils_common.formatDate)(item.appointmentTime, "YYYY-MM-DD HH:mm")),
            f: item.symptomDescription
          }, item.symptomDescription ? {
            g: common_vendor.t(item.symptomDescription)
          } : {}, {
            h: item.status === "booked" || item.status === "pending"
          }, item.status === "booked" || item.status === "pending" ? {
            i: common_vendor.o(($event) => cancelAppointment(item), item.id)
          } : {}, {
            j: item.status === "pending"
          }, item.status === "pending" ? {
            k: common_vendor.o(($event) => completeAppointment(item), item.id)
          } : {}, {
            l: common_vendor.o(($event) => contactDoctor(item), item.id),
            m: common_vendor.o(($event) => viewDetail(item), item.id),
            n: item.id
          });
        })
      }, {
        c: appointments.value.length === 0
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-f84f7d08"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/profile/my-appointments.js.map
