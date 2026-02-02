"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_api = require("../../utils/api.js");
const utils_common = require("../../utils/common.js");
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const store = common_vendor.useStore();
    const isDoctor = common_vendor.computed(() => store.getters.isDoctor);
    const currentTab = common_vendor.ref("ai");
    const symptomDescription = common_vendor.ref("");
    const recommendations = common_vendor.ref([]);
    const loading = common_vendor.ref(false);
    const noRecommendations = common_vendor.ref(false);
    const searchKeyword = common_vendor.ref("");
    const scopeOptions = common_vendor.ref([
      { label: "同区县", value: "district" },
      { label: "同城市", value: "city" },
      { label: "同省份", value: "province" },
      { label: "全部", value: "all" }
    ]);
    const selectedScopeIndex = common_vendor.ref(0);
    const doctors = common_vendor.ref([]);
    const page = common_vendor.ref(1);
    const pageSize = common_vendor.ref(10);
    const total = common_vendor.ref(0);
    const hasMore = common_vendor.ref(true);
    const switchTab = (tab) => {
      currentTab.value = tab;
      if (tab === "manual" && doctors.value.length === 0) {
        loadDoctors(true);
      }
    };
    const getRecommendations = async () => {
      if (!symptomDescription.value.trim()) {
        common_vendor.index.showToast({
          title: "请描述您的症状或需求",
          icon: "none"
        });
        return;
      }
      loading.value = true;
      recommendations.value = [];
      noRecommendations.value = false;
      try {
        const res = await utils_api.aiAppointmentApi.recommendDoctors(symptomDescription.value.trim());
        if (res.code === 200 && res.data) {
          const doctors2 = res.data.doctors || [];
          if (doctors2.length > 0) {
            recommendations.value = doctors2;
            noRecommendations.value = false;
          } else {
            recommendations.value = [];
            noRecommendations.value = true;
          }
        } else {
          recommendations.value = [];
          noRecommendations.value = true;
          common_vendor.index.showToast({
            title: res.message || "未找到匹配的医生",
            icon: "none",
            duration: 2e3
          });
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/appointment/index.vue:265", "获取推荐失败:", err);
        recommendations.value = [];
        noRecommendations.value = true;
        common_vendor.index.showToast({
          title: err.message || "AI分析失败，请稍后再试",
          icon: "none",
          duration: 2e3
        });
      } finally {
        loading.value = false;
      }
    };
    const goToManualAppointment = () => {
      currentTab.value = "manual";
      if (doctors.value.length === 0) {
        loadDoctors(true);
      }
    };
    const loadDoctors = async (reset = false) => {
      if (loading.value || !hasMore.value && !reset)
        return;
      loading.value = true;
      try {
        const currentPage = reset ? 1 : page.value;
        const scope = scopeOptions.value[selectedScopeIndex.value].value;
        const params = {
          scope,
          page: currentPage,
          size: pageSize.value
        };
        const trimmedKeyword = searchKeyword.value.trim();
        if (trimmedKeyword) {
          params.keyword = trimmedKeyword;
        }
        const res = await utils_api.doctorApi.searchDoctors(params);
        if (res.code === 200 && res.data) {
          const { list, total: totalCount } = res.data;
          if (reset) {
            doctors.value = list || [];
            page.value = 1;
          } else {
            doctors.value = [...doctors.value, ...list || []];
            page.value++;
          }
          total.value = totalCount || 0;
          hasMore.value = doctors.value.length < total.value;
        } else {
          common_vendor.index.showToast({
            title: res.message || "加载失败",
            icon: "none"
          });
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/appointment/index.vue:328", "加载医生列表失败:", err);
        common_vendor.index.showToast({
          title: "加载失败，请重试",
          icon: "none"
        });
      } finally {
        loading.value = false;
      }
    };
    const handleScopeChange = (e) => {
      selectedScopeIndex.value = e.detail.value;
      loadDoctors(true);
    };
    const handleSearchInput = () => {
    };
    const handleSearch = () => {
      loadDoctors(true);
    };
    const handleAppointment = (doctor) => {
      const params = {
        doctorId: doctor.id,
        doctorName: encodeURIComponent(doctor.nickname || "医生")
      };
      if (currentTab.value === "ai" && symptomDescription.value) {
        params.symptomDescription = encodeURIComponent(symptomDescription.value);
      }
      const queryString = Object.keys(params).map((key) => `${key}=${params[key]}`).join("&");
      common_vendor.index.navigateTo({
        url: `/pages/appointment/appointment-form?${queryString}`
      });
    };
    const navigateToDoctorDetail = (doctorId) => {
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
    const contactDoctor = async (doctor) => {
      if (!(doctor == null ? void 0 : doctor.id)) {
        common_vendor.index.showToast({
          title: "医生信息不完整",
          icon: "none"
        });
        return;
      }
      try {
        const res = await utils_api.messageApi.createSession({ doctorId: doctor.id });
        if (res.code === 200 && res.data) {
          navigateToChatWithSession(res.data);
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/appointment/index.vue:406", "联系医生失败:", err);
        common_vendor.index.showToast({
          title: err.message || "建立会话失败",
          icon: "none"
        });
      }
    };
    common_vendor.onReachBottom(() => {
      if (currentTab.value === "manual") {
        loadDoctors();
      }
    });
    common_vendor.onLoad(() => {
      common_vendor.nextTick$1(() => {
        if (isDoctor.value) {
          common_vendor.index.redirectTo({
            url: "/pages/profile/doctor-appointments"
          });
        }
      });
    });
    common_vendor.onMounted(() => {
      if (currentTab.value === "manual" && !isDoctor.value) {
        loadDoctors(true);
      }
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: currentTab.value === "ai" ? 1 : "",
        b: common_vendor.o(($event) => switchTab("ai")),
        c: currentTab.value === "manual" ? 1 : "",
        d: common_vendor.o(($event) => switchTab("manual")),
        e: currentTab.value === "ai"
      }, currentTab.value === "ai" ? common_vendor.e({
        f: symptomDescription.value,
        g: common_vendor.o(($event) => symptomDescription.value = $event.detail.value),
        h: common_vendor.t(symptomDescription.value.length),
        i: common_vendor.o(getRecommendations),
        j: recommendations.value.length > 0
      }, recommendations.value.length > 0 ? {
        k: common_vendor.t(recommendations.value.length),
        l: common_vendor.f(recommendations.value, (doctor, index, i0) => {
          return common_vendor.e({
            a: index === 0
          }, index === 0 ? {} : {}, {
            b: doctor.avatar || common_vendor.unref(utils_common.getDefaultAvatar)("doctor"),
            c: doctor.certificateStatus === 2
          }, doctor.certificateStatus === 2 ? {} : {}, {
            d: common_vendor.t(doctor.nickname || "医生"),
            e: doctor.certificateStatus === 2
          }, doctor.certificateStatus === 2 ? {} : {}, {
            f: common_vendor.t(doctor.region || "未知地区"),
            g: doctor.specialtyKeywords && doctor.specialtyKeywords.length > 0
          }, doctor.specialtyKeywords && doctor.specialtyKeywords.length > 0 ? {
            h: common_vendor.f(doctor.specialtyKeywords, (keyword, idx, i1) => {
              return {
                a: common_vendor.t(keyword),
                b: idx
              };
            })
          } : {}, {
            i: common_vendor.o(($event) => navigateToDoctorDetail(doctor.id), doctor.id),
            j: common_vendor.o(($event) => handleAppointment(doctor), doctor.id),
            k: common_vendor.o(($event) => contactDoctor(doctor), doctor.id),
            l: doctor.id,
            m: index === 0 ? 1 : ""
          });
        })
      } : {}, {
        m: noRecommendations.value && !loading.value
      }, noRecommendations.value && !loading.value ? {
        n: common_vendor.o(goToManualAppointment)
      } : {}, {
        o: loading.value
      }, loading.value ? {} : {}) : common_vendor.e({
        p: common_vendor.o(handleSearch),
        q: common_vendor.o([($event) => searchKeyword.value = $event.detail.value, handleSearchInput]),
        r: searchKeyword.value,
        s: common_vendor.o(handleSearch),
        t: common_vendor.t(scopeOptions.value[selectedScopeIndex.value].label),
        v: scopeOptions.value,
        w: selectedScopeIndex.value,
        x: common_vendor.o(handleScopeChange),
        y: loading.value
      }, loading.value ? {} : doctors.value.length === 0 ? {} : {
        A: common_vendor.f(doctors.value, (doctor, k0, i0) => {
          return common_vendor.e({
            a: doctor.avatar || common_vendor.unref(utils_common.getDefaultAvatar)("doctor"),
            b: common_vendor.t(doctor.nickname || "医生"),
            c: common_vendor.t(doctor.region || "未知地区"),
            d: doctor.certificateStatus === 2
          }, doctor.certificateStatus === 2 ? {} : {}, {
            e: doctor.specialtyKeywords && doctor.specialtyKeywords.length > 0
          }, doctor.specialtyKeywords && doctor.specialtyKeywords.length > 0 ? {
            f: common_vendor.f(doctor.specialtyKeywords, (keyword, index, i1) => {
              return {
                a: common_vendor.t(keyword),
                b: index
              };
            })
          } : {}, {
            g: common_vendor.o(($event) => handleAppointment(doctor), doctor.id),
            h: common_vendor.o(($event) => contactDoctor(doctor), doctor.id),
            i: doctor.id,
            j: common_vendor.o(($event) => navigateToDoctorDetail(doctor.id), doctor.id)
          });
        })
      }, {
        z: doctors.value.length === 0
      }));
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-3746ec96"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/appointment/index.js.map
