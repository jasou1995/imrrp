"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_common = require("../../utils/common.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "doctor-appointments",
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
        const res = await utils_api.appointmentApi.getDoctorAppointments({
          status: currentStatus.value === "all" ? "" : currentStatus.value,
          page: currentPage,
          size: 10
        });
        if (res.code === 200 && res.data) {
          const { records, total } = res.data;
          const formattedData = records.map((item) => ({
            id: item.id,
            patientName: item.patientName || "患者",
            appointmentTime: new Date(item.appointmentTime),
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
        common_vendor.index.__f__("error", "at pages/profile/doctor-appointments.vue:136", "加载预约列表失败:", err);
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
    const respondAppointment = (item, accept) => {
      const action = accept ? "接受" : "拒绝";
      common_vendor.index.showModal({
        title: "提示",
        content: `确定要${action}这个预约吗？`,
        editable: true,
        placeholderText: accept ? "请输入回复备注（选填）" : "请输入拒绝原因（选填）",
        success: async (res) => {
          if (res.confirm) {
            try {
              common_vendor.index.showLoading({
                title: `${action}中...`
              });
              const result = await utils_api.appointmentApi.respondAppointment(item.id, {
                accept,
                response: res.content || null
              });
              common_vendor.index.hideLoading();
              if (result.code === 200) {
                common_vendor.index.showToast({
                  title: `${action}成功`,
                  icon: "success"
                });
                loadAppointments(true);
              } else {
                common_vendor.index.showToast({
                  title: result.message || `${action}失败`,
                  icon: "none"
                });
              }
            } catch (err) {
              common_vendor.index.hideLoading();
              common_vendor.index.showToast({
                title: err.message || `${action}失败`,
                icon: "none"
              });
            }
          }
        }
      });
    };
    const viewDetail = (item) => {
      let content = `患者：${item.patientName}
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
            a: common_vendor.t(item.patientName),
            b: common_vendor.t(getStatusText(item.status)),
            c: common_vendor.n(item.status),
            d: common_vendor.t(common_vendor.unref(utils_common.formatDate)(item.appointmentTime, "YYYY-MM-DD HH:mm")),
            e: item.symptomDescription
          }, item.symptomDescription ? {
            f: common_vendor.t(item.symptomDescription)
          } : {}, {
            g: item.remark
          }, item.remark ? {
            h: common_vendor.t(item.remark)
          } : {}, {
            i: item.status === "booked"
          }, item.status === "booked" ? {
            j: common_vendor.o(($event) => respondAppointment(item, true), item.id)
          } : {}, {
            k: item.status === "booked"
          }, item.status === "booked" ? {
            l: common_vendor.o(($event) => respondAppointment(item, false), item.id)
          } : {}, {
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
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-40612ac6"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/profile/doctor-appointments.js.map
