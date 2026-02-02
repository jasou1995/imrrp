"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_common = require("../../utils/common.js");
const _sfc_main = {
  __name: "resource-detail",
  setup(__props) {
    const resourceId = common_vendor.ref("");
    const resource = common_vendor.ref(null);
    const loading = common_vendor.ref(false);
    const isCollected = common_vendor.ref(false);
    const reviews = common_vendor.ref([]);
    const availableSlots = common_vendor.ref([]);
    const selectedSlot = common_vendor.ref(null);
    common_vendor.onLoad((options) => {
      resourceId.value = options.id;
      loadResourceDetail();
    });
    const loadResourceDetail = async () => {
      loading.value = true;
      try {
        resource.value = {
          id: resourceId.value,
          name: "张医生",
          department: "内科",
          avatar: "/static/doctor1.jpg",
          online: true,
          rating: 4.8,
          introduction: "从事内科临床工作20年，擅长心血管疾病、高血压、糖尿病等常见疾病的诊治。",
          specialties: ["心血管疾病", "高血压", "糖尿病", "冠心病"]
        };
        reviews.value = [
          {
            id: 1,
            userName: "患者A",
            rating: 5,
            content: "医生很专业，态度也很好，非常满意！",
            time: new Date(Date.now() - 2 * 24 * 60 * 60 * 1e3)
          },
          {
            id: 2,
            userName: "患者B",
            rating: 4,
            content: "治疗效果不错，就是等待时间有点长。",
            time: new Date(Date.now() - 5 * 24 * 60 * 60 * 1e3)
          }
        ];
        generateAvailableSlots();
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/appointment/resource-detail.vue:139", "加载详情失败:", err);
      } finally {
        loading.value = false;
      }
    };
    const generateAvailableSlots = () => {
      const slots = [];
      const today = /* @__PURE__ */ new Date();
      for (let i = 0; i < 7; i++) {
        const date = new Date(today);
        date.setDate(today.getDate() + i);
        const dateStr = utils_common.formatDate(date, "MM-DD");
        const weekDay = ["周日", "周一", "周二", "周三", "周四", "周五", "周六"][date.getDay()];
        const timeRanges = ["09:00-11:00", "14:00-16:00", "16:00-18:00"];
        timeRanges.forEach((time, index) => {
          slots.push({
            id: `${i}-${index}`,
            date: `${dateStr} ${weekDay}`,
            time,
            available: Math.random() > 0.3
            // 模拟可用性
          });
        });
      }
      availableSlots.value = slots;
    };
    const selectSlot = (slot) => {
      if (!slot.available)
        return;
      selectedSlot.value = slot.id;
    };
    const handleCollect = async () => {
      try {
        isCollected.value = !isCollected.value;
        common_vendor.index.showToast({
          title: isCollected.value ? "收藏成功" : "取消收藏",
          icon: "success"
        });
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/appointment/resource-detail.vue:184", "收藏失败:", err);
      }
    };
    const navigateToForm = () => {
      if (!selectedSlot.value) {
        common_vendor.index.showToast({
          title: "请选择预约时段",
          icon: "none"
        });
        return;
      }
      common_vendor.index.navigateTo({
        url: `/pages/appointment/appointment-form?resourceId=${resourceId.value}&slotId=${selectedSlot.value}`
      });
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: loading.value
      }, loading.value ? {} : resource.value ? common_vendor.e({
        c: resource.value.avatar || common_vendor.unref(utils_common.getDefaultAvatar)("doctor"),
        d: common_vendor.t(resource.value.name),
        e: common_vendor.t(resource.value.online ? "在线" : "离线"),
        f: resource.value.online ? 1 : "",
        g: common_vendor.t(resource.value.department),
        h: common_vendor.t(resource.value.rating),
        i: common_vendor.t(isCollected.value ? "❤️" : "🤍"),
        j: common_vendor.o(handleCollect),
        k: common_vendor.t(resource.value.introduction || "暂无简介"),
        l: common_vendor.f(resource.value.specialties, (item, index, i0) => {
          return {
            a: common_vendor.t(item),
            b: index
          };
        }),
        m: reviews.value.length === 0
      }, reviews.value.length === 0 ? {} : {
        n: common_vendor.f(reviews.value, (review, k0, i0) => {
          return {
            a: common_vendor.t(review.userName),
            b: common_vendor.f(5, (i, k1, i1) => {
              return {
                a: i,
                b: i <= review.rating ? 1 : ""
              };
            }),
            c: common_vendor.t(review.content),
            d: common_vendor.t(common_vendor.unref(utils_common.formatDate)(review.time)),
            e: review.id
          };
        })
      }, {
        o: common_vendor.f(availableSlots.value, (slot, k0, i0) => {
          return {
            a: common_vendor.t(slot.date),
            b: common_vendor.t(slot.time),
            c: slot.id,
            d: selectedSlot.value === slot.id ? 1 : "",
            e: !slot.available ? 1 : "",
            f: common_vendor.o(($event) => selectSlot(slot), slot.id)
          };
        }),
        p: common_vendor.o(navigateToForm)
      }) : {}, {
        b: resource.value
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-39698736"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/appointment/resource-detail.js.map
