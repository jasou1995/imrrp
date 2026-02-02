"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const utils_common = require("../../utils/common.js");
const _sfc_main = {
  __name: "appointment-form",
  setup(__props) {
    const doctorId = common_vendor.ref("");
    const doctorName = common_vendor.ref("");
    const symptomDescription = common_vendor.ref("");
    const appointmentTime = common_vendor.ref(null);
    const formData = common_vendor.ref({
      appointmentTime: null,
      symptomDescription: "",
      remark: ""
    });
    const timePickerValue = common_vendor.ref([0, 0, 0, 0, 0]);
    const timePickerRange = common_vendor.ref([[], [], [], [], []]);
    const initTimePicker = () => {
      const now = /* @__PURE__ */ new Date();
      const years = [];
      const months = [];
      const days = [];
      const hours = [];
      const minutes = [];
      for (let i = 0; i < 30; i++) {
        const date = new Date(now);
        date.setDate(now.getDate() + i);
        years.push(date.getFullYear());
        months.push(date.getMonth() + 1);
        days.push(date.getDate());
      }
      for (let i = 8; i <= 18; i++) {
        hours.push(i);
      }
      minutes.push(0, 30);
      timePickerRange.value = [years, months, days, hours, minutes];
    };
    const handleTimePickerChange = (e) => {
      const values = e.detail.value;
      const year = timePickerRange.value[0][values[0]];
      const month = timePickerRange.value[1][values[1]];
      const day = timePickerRange.value[2][values[2]];
      const hour = timePickerRange.value[3][values[3]];
      const minute = timePickerRange.value[4][values[4]];
      const date = new Date(year, month - 1, day, hour, minute);
      appointmentTime.value = date;
      formData.value.appointmentTime = date;
    };
    common_vendor.onLoad((options) => {
      doctorId.value = options.doctorId || "";
      doctorName.value = options.doctorName ? decodeURIComponent(options.doctorName) : "";
      symptomDescription.value = options.symptomDescription ? decodeURIComponent(options.symptomDescription) : "";
      initTimePicker();
      if (options.appointmentTime) {
        appointmentTime.value = new Date(options.appointmentTime);
        formData.value.appointmentTime = appointmentTime.value;
      }
      if (symptomDescription.value) {
        formData.value.symptomDescription = symptomDescription.value;
      }
    });
    const handleSubmit = async () => {
      if (!doctorId.value) {
        common_vendor.index.showToast({
          title: "医生信息缺失",
          icon: "none"
        });
        return;
      }
      if (!formData.value.appointmentTime) {
        common_vendor.index.showToast({
          title: "请选择预约时间",
          icon: "none"
        });
        return;
      }
      if (formData.value.appointmentTime < /* @__PURE__ */ new Date()) {
        common_vendor.index.showToast({
          title: "预约时间不能是过去的时间",
          icon: "none"
        });
        return;
      }
      try {
        common_vendor.index.showLoading({
          title: "提交中..."
        });
        const res = await utils_api.appointmentApi.createAppointment({
          doctorId: parseInt(doctorId.value),
          appointmentTime: formData.value.appointmentTime.toISOString(),
          symptomDescription: formData.value.symptomDescription || null,
          remark: formData.value.remark || null
        });
        common_vendor.index.hideLoading();
        if (res.code === 200) {
          common_vendor.index.showModal({
            title: "预约成功",
            content: "您的预约已提交，请等待医生确认",
            showCancel: false,
            success: () => {
              common_vendor.index.navigateBack();
            }
          });
        } else {
          common_vendor.index.showToast({
            title: res.message || "预约失败，请重试",
            icon: "none"
          });
        }
      } catch (err) {
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({
          title: err.message || "预约失败，请重试",
          icon: "none"
        });
      }
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: doctorName.value
      }, doctorName.value ? {
        b: common_vendor.t(doctorName.value)
      } : {}, {
        c: common_vendor.t(appointmentTime.value ? common_vendor.unref(utils_common.formatDate)(appointmentTime.value, "YYYY-MM-DD HH:mm") : "请选择预约时间"),
        d: common_vendor.n(!appointmentTime.value ? "placeholder" : ""),
        e: timePickerValue.value,
        f: timePickerRange.value,
        g: common_vendor.o(handleTimePickerChange),
        h: symptomDescription.value
      }, symptomDescription.value ? {
        i: common_vendor.t(symptomDescription.value)
      } : {
        j: formData.value.symptomDescription,
        k: common_vendor.o(($event) => formData.value.symptomDescription = $event.detail.value)
      }, {
        l: formData.value.remark,
        m: common_vendor.o(($event) => formData.value.remark = $event.detail.value),
        n: common_vendor.o(handleSubmit)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-03685136"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/appointment/appointment-form.js.map
