"use strict";
const common_vendor = require("../../common/vendor.js");
const data_regionData = require("../../data/region-data.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const store = common_vendor.useStore();
    const loading = common_vendor.ref(false);
    const uploading = common_vendor.ref(false);
    const aiLoading = common_vendor.ref(false);
    const userType = common_vendor.ref("patient");
    const specialtyKeywords = common_vendor.ref([]);
    const keywordInput = common_vendor.ref("");
    const certificateTempPath = common_vendor.ref("");
    const regionData = common_vendor.computed(() => {
      var _a, _b, _c;
      const provinces = data_regionData.regionData.map((item) => item.name);
      const cities = ((_a = data_regionData.regionData[regionIndex.value[0]]) == null ? void 0 : _a.cities.map((item) => item.name)) || [];
      const districts = ((_c = (_b = data_regionData.regionData[regionIndex.value[0]]) == null ? void 0 : _b.cities[regionIndex.value[1]]) == null ? void 0 : _c.districts) || [];
      return [provinces, cities, districts];
    });
    const regionIndex = common_vendor.ref([0, 0, 0]);
    const formData = common_vendor.ref({
      username: "",
      nickname: "",
      password: "",
      confirmPassword: "",
      contact: "",
      city: "",
      region: "",
      // 省市区完整地址
      province: "",
      // 省份
      cityName: "",
      // 城市
      district: "",
      // 区县
      certificateImage: ""
      // 医生资质证书图片
    });
    const handleRegionColumnChange = (e) => {
      const column = e.detail.column;
      const row = e.detail.value;
      const newIndex = [...regionIndex.value];
      newIndex[column] = row;
      if (column === 0) {
        newIndex[1] = 0;
        newIndex[2] = 0;
      } else if (column === 1) {
        newIndex[2] = 0;
      }
      regionIndex.value = newIndex;
    };
    const handleRegionChange = (e) => {
      const values = e.detail.value;
      regionIndex.value = values;
      const provinceIndex = values[0];
      const cityIndex = values[1];
      const districtIndex = values[2];
      const province = data_regionData.regionData[provinceIndex].name;
      const city = data_regionData.regionData[provinceIndex].cities[cityIndex].name;
      const district = data_regionData.regionData[provinceIndex].cities[cityIndex].districts[districtIndex];
      formData.value.province = province;
      formData.value.cityName = city;
      formData.value.district = district;
      formData.value.region = `${province} ${city} ${district}`;
      formData.value.city = city;
    };
    const uploadCertificate = () => {
      common_vendor.index.chooseImage({
        count: 1,
        sizeType: ["compressed"],
        sourceType: ["album", "camera"],
        success: async (res) => {
          const tempFilePath = res.tempFilePaths[0];
          certificateTempPath.value = tempFilePath;
          uploading.value = true;
          try {
            const result = await utils_api.uploadApi.uploadImage(tempFilePath, "certificate");
            if (result.code === 200 && result.data) {
              formData.value.certificateImage = result.data;
              common_vendor.index.showToast({
                title: "上传成功",
                icon: "success"
              });
              await aiGenerateKeywords();
            } else {
              common_vendor.index.showToast({
                title: result.message || "上传失败",
                icon: "none"
              });
            }
          } catch (error) {
            common_vendor.index.__f__("error", "at pages/register/index.vue:296", "上传失败:", error);
            common_vendor.index.showToast({
              title: error.message || "上传失败，请稍后重试",
              icon: "none"
            });
          } finally {
            uploading.value = false;
          }
        },
        fail: (err) => {
          common_vendor.index.__f__("error", "at pages/register/index.vue:306", "选择图片失败:", err);
          common_vendor.index.showToast({
            title: "选择图片失败",
            icon: "none"
          });
        }
      });
    };
    const addKeyword = () => {
      const v = keywordInput.value.trim();
      if (!v)
        return;
      if (!specialtyKeywords.value.includes(v)) {
        specialtyKeywords.value.push(v);
      }
      keywordInput.value = "";
    };
    const removeKeyword = (idx) => {
      specialtyKeywords.value.splice(idx, 1);
    };
    const aiGenerateKeywords = async () => {
      if (!certificateTempPath.value) {
        common_vendor.index.showToast({ title: "请先上传资质证书", icon: "none" });
        return;
      }
      aiLoading.value = true;
      try {
        const res = await utils_api.aiApi.generateDoctorKeywords(certificateTempPath.value);
        if (res.code === 200 && Array.isArray(res.data)) {
          const set = /* @__PURE__ */ new Set([...specialtyKeywords.value, ...res.data]);
          specialtyKeywords.value = Array.from(set);
          common_vendor.index.showToast({ title: "关键字已生成", icon: "success" });
        } else {
          common_vendor.index.showToast({ title: res.message || "生成失败", icon: "none" });
        }
      } catch (e) {
        common_vendor.index.__f__("error", "at pages/register/index.vue:346", e);
        common_vendor.index.showToast({ title: e.message || "生成失败，请稍后再试", icon: "none" });
      } finally {
        aiLoading.value = false;
      }
    };
    const validateForm = () => {
      if (!formData.value.username.trim()) {
        common_vendor.index.showToast({
          title: "请输入用户名",
          icon: "none"
        });
        return false;
      }
      if (formData.value.username.length < 4 || formData.value.username.length > 20) {
        common_vendor.index.showToast({
          title: "用户名长度为4-20个字符",
          icon: "none"
        });
        return false;
      }
      if (!formData.value.nickname.trim()) {
        common_vendor.index.showToast({
          title: userType.value === "doctor" ? "请输入真实姓名" : "请输入昵称",
          icon: "none"
        });
        return false;
      }
      if (!formData.value.password.trim()) {
        common_vendor.index.showToast({
          title: "请输入密码",
          icon: "none"
        });
        return false;
      }
      if (formData.value.password.length < 6) {
        common_vendor.index.showToast({
          title: "密码长度不能少于6位",
          icon: "none"
        });
        return false;
      }
      if (formData.value.password !== formData.value.confirmPassword) {
        common_vendor.index.__f__("log", "at pages/register/index.vue:396", formData.value);
        common_vendor.index.showToast({
          title: "两次输入的密码不一致",
          icon: "none"
        });
        return false;
      }
      if (!formData.value.contact.trim()) {
        common_vendor.index.showToast({
          title: "请输入联系方式",
          icon: "none"
        });
        return false;
      }
      const phoneRegex = /^1[3-9]\d{9}$/;
      if (!phoneRegex.test(formData.value.contact)) {
        common_vendor.index.showToast({
          title: "请输入正确的手机号码",
          icon: "none"
        });
        return false;
      }
      if (!formData.value.region) {
        common_vendor.index.showToast({
          title: "请选择所在地区",
          icon: "none"
        });
        return false;
      }
      if (userType.value === "doctor" && !formData.value.certificateImage) {
        common_vendor.index.showToast({
          title: "请上传医生资质证书",
          icon: "none"
        });
        return false;
      }
      return true;
    };
    const handleRegister = async () => {
      if (!validateForm()) {
        return;
      }
      loading.value = true;
      try {
        const trimmedNickname = formData.value.nickname.trim();
        formData.value.nickname = trimmedNickname;
        const result = await store.dispatch("register", {
          username: formData.value.username,
          nickname: formData.value.nickname,
          password: formData.value.password,
          confirmPassword: formData.value.confirmPassword,
          contact: formData.value.contact,
          city: formData.value.city,
          region: formData.value.region,
          province: formData.value.province,
          cityName: formData.value.cityName,
          district: formData.value.district,
          userType: userType.value,
          certificateImage: formData.value.certificateImage,
          specialtyKeywords: specialtyKeywords.value
        });
        if (result.success) {
          common_vendor.index.showToast({
            title: "注册成功",
            icon: "success"
          });
          setTimeout(() => {
            common_vendor.index.navigateBack();
          }, 1500);
        }
      } catch (error) {
        common_vendor.index.__f__("error", "at pages/register/index.vue:482", "注册失败:", error);
        common_vendor.index.showToast({
          title: error.message || "注册失败，请稍后重试",
          icon: "none"
        });
      } finally {
        loading.value = false;
      }
    };
    const navigateToLogin = () => {
      common_vendor.index.navigateBack();
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: userType.value === "patient" ? 1 : "",
        b: common_vendor.o(($event) => userType.value = "patient"),
        c: userType.value === "doctor" ? 1 : "",
        d: common_vendor.o(($event) => userType.value = "doctor"),
        e: formData.value.username,
        f: common_vendor.o(($event) => formData.value.username = $event.detail.value),
        g: common_vendor.t(userType.value === "doctor" ? "真实姓名" : "昵称"),
        h: userType.value === "doctor" ? "请输入真实姓名" : "请输入昵称",
        i: formData.value.nickname,
        j: common_vendor.o(($event) => formData.value.nickname = $event.detail.value),
        k: formData.value.password,
        l: common_vendor.o(($event) => formData.value.password = $event.detail.value),
        m: formData.value.confirmPassword,
        n: common_vendor.o(($event) => formData.value.confirmPassword = $event.detail.value),
        o: formData.value.contact,
        p: common_vendor.o(($event) => formData.value.contact = $event.detail.value),
        q: common_vendor.t(formData.value.region || "请选择省/市/区"),
        r: common_vendor.n(!formData.value.region ? "placeholder" : ""),
        s: regionData.value,
        t: regionIndex.value,
        v: common_vendor.o(handleRegionChange),
        w: common_vendor.o(handleRegionColumnChange),
        x: userType.value === "doctor"
      }, userType.value === "doctor" ? common_vendor.e({
        y: formData.value.certificateImage
      }, formData.value.certificateImage ? {
        z: formData.value.certificateImage,
        A: common_vendor.o(($event) => formData.value.certificateImage = "")
      } : common_vendor.e({
        B: uploading.value
      }, uploading.value ? {} : {}, {
        C: common_vendor.o(uploadCertificate),
        D: uploading.value ? 1 : ""
      }), {
        E: common_vendor.f(specialtyKeywords.value, (kw, idx, i0) => {
          return {
            a: common_vendor.t(kw),
            b: common_vendor.o(($event) => removeKeyword(idx), idx),
            c: idx
          };
        }),
        F: common_vendor.o(addKeyword),
        G: keywordInput.value,
        H: common_vendor.o(($event) => keywordInput.value = $event.detail.value)
      }) : {}, {
        I: common_vendor.t(loading.value ? "注册中..." : "立即注册"),
        J: loading.value ? 1 : "",
        K: loading.value,
        L: common_vendor.o(handleRegister),
        M: common_vendor.o(navigateToLogin)
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-46a64346"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/register/index.js.map
