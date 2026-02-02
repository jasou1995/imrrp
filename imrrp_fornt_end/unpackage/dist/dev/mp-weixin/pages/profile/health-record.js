"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_common = require("../../utils/common.js");
const utils_api = require("../../utils/api.js");
const data_allergyData = require("../../data/allergy-data.js");
const data_medicineData = require("../../data/medicine-data.js");
if (!Math) {
  FormInput();
}
const FormInput = () => "../../components/form-input/form-input.js";
const _sfc_main = {
  __name: "health-record",
  setup(__props) {
    const currentCategory = common_vendor.ref("report");
    const categories = [
      { label: "检查报告", value: "report" },
      { label: "病历", value: "medical" },
      { label: "过敏史", value: "allergy" },
      { label: "用药记录", value: "medicine" }
    ];
    const records = common_vendor.ref([]);
    const loading = common_vendor.ref(false);
    const showImageModal = common_vendor.ref(false);
    const imagePreview = common_vendor.ref("");
    const imageFilePath = common_vendor.ref("");
    const recognizing = common_vendor.ref(false);
    const recognitionResult = common_vendor.ref(null);
    const additionalKeywords = common_vendor.ref("");
    const showAllergyModal = common_vendor.ref(false);
    const showMedicineModal = common_vendor.ref(false);
    const editingRecord = common_vendor.ref(null);
    const formData = common_vendor.ref({
      allergyName: "",
      customAllergy: "",
      medicineName: "",
      customMedicine: "",
      medicineTime: "",
      medicineDate: "",
      medicineTimeOnly: ""
    });
    const canSubmitImage = common_vendor.computed(() => {
      if (!imagePreview.value || !recognitionResult.value)
        return false;
      if (currentCategory.value === "report") {
        return recognitionResult.value.name;
      } else {
        return recognitionResult.value.keywords && recognitionResult.value.keywords.length > 0;
      }
    });
    const switchCategory = (category) => {
      currentCategory.value = category;
      loadRecords();
    };
    const loadRecords = async () => {
      loading.value = true;
      try {
        const res = await utils_api.healthApi.getRecords(currentCategory.value);
        records.value = res.data || [];
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/profile/health-record.vue:338", "加载记录失败:", err);
        records.value = [];
      } finally {
        loading.value = false;
      }
    };
    const getRecordDisplayName = (record) => {
      if (currentCategory.value === "allergy") {
        return record.allergyName || record.name;
      } else if (currentCategory.value === "medicine") {
        return record.medicineName || record.name;
      }
      return record.name;
    };
    const handleAdd = () => {
      editingRecord.value = null;
      if (currentCategory.value === "report" || currentCategory.value === "medical") {
        showImageModal.value = true;
        imagePreview.value = "";
        imageFilePath.value = "";
        recognitionResult.value = null;
        additionalKeywords.value = "";
      } else if (currentCategory.value === "allergy") {
        showAllergyModal.value = true;
        formData.value = {
          allergyName: "",
          customAllergy: ""
        };
      } else if (currentCategory.value === "medicine") {
        showMedicineModal.value = true;
        formData.value = {
          medicineName: "",
          customMedicine: "",
          medicineTime: "",
          medicineDate: "",
          medicineTimeOnly: ""
        };
      }
    };
    const chooseImageFile = async () => {
      try {
        const images = await utils_common.chooseImage(1, true);
        if (images && images.length > 0) {
          imagePreview.value = images[0];
          imageFilePath.value = images[0];
          recognitionResult.value = null;
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/profile/health-record.vue:395", "选择图片失败:", err);
      }
    };
    const recognizeImage = async () => {
      if (!imageFilePath.value) {
        common_vendor.index.showToast({
          title: "请先上传图片",
          icon: "none"
        });
        return;
      }
      recognizing.value = true;
      try {
        if (currentCategory.value === "report") {
          const res = await utils_api.healthApi.recognizeReport(imageFilePath.value);
          recognitionResult.value = {
            name: res.data.name || "",
            checkTime: res.data.checkTime || "",
            imageUrl: res.data.imageUrl || ""
          };
        } else {
          const res = await utils_api.healthApi.recognizeMedicalRecord(imageFilePath.value);
          recognitionResult.value = {
            keywords: res.data.keywords || [],
            time: res.data.time || "",
            imageUrl: res.data.imageUrl || ""
          };
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/profile/health-record.vue:429", "识别失败:", err);
        common_vendor.index.showToast({
          title: err.message || "识别失败，请稍后再试",
          icon: "none"
        });
      } finally {
        recognizing.value = false;
      }
    };
    const onCheckTimeChange = (e) => {
      if (recognitionResult.value) {
        recognitionResult.value.checkTime = e.detail.value;
      }
    };
    const onMedicalTimeChange = (e) => {
      if (recognitionResult.value) {
        recognitionResult.value.time = e.detail.value;
      }
    };
    const submitImageRecord = async () => {
      if (!canSubmitImage.value) {
        return;
      }
      if (currentCategory.value === "report") {
        if (!recognitionResult.value.checkTime) {
          common_vendor.index.showToast({
            title: "请选择检查时间",
            icon: "none"
          });
          return;
        }
      } else {
        if (!recognitionResult.value.time) {
          common_vendor.index.showToast({
            title: "请选择病历时间",
            icon: "none"
          });
          return;
        }
      }
      try {
        common_vendor.index.showLoading({ title: "提交中..." });
        let submitData = {};
        if (currentCategory.value === "report") {
          submitData = {
            category: "report",
            name: recognitionResult.value.name,
            checkTime: recognitionResult.value.checkTime,
            imageUrl: recognitionResult.value.imageUrl
          };
        } else {
          let keywords = [...recognitionResult.value.keywords || []];
          if (additionalKeywords.value.trim()) {
            const additional = additionalKeywords.value.split(/[,，]/).map((k) => k.trim()).filter((k) => k);
            keywords = [...keywords, ...additional];
          }
          submitData = {
            category: "medical",
            name: "病历记录",
            keywords,
            checkTime: recognitionResult.value.time || "",
            imageUrl: recognitionResult.value.imageUrl
          };
        }
        if (editingRecord.value) {
          await utils_api.healthApi.updateRecord(editingRecord.value.id, submitData);
        } else {
          await utils_api.healthApi.createRecord(submitData);
        }
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({
          title: "提交成功",
          icon: "success"
        });
        closeImageModal();
        loadRecords();
      } catch (err) {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/profile/health-record.vue:520", "提交失败:", err);
      }
    };
    const closeImageModal = () => {
      showImageModal.value = false;
      imagePreview.value = "";
      imageFilePath.value = "";
      recognitionResult.value = null;
      additionalKeywords.value = "";
      editingRecord.value = null;
    };
    const selectAllergy = (item) => {
      formData.value.allergyName = item;
    };
    const submitAllergyRecord = async () => {
      if (!formData.value.allergyName) {
        common_vendor.index.showToast({
          title: "请选择过敏源",
          icon: "none"
        });
        return;
      }
      if (formData.value.allergyName === "其他（请说明）" && !formData.value.customAllergy.trim()) {
        common_vendor.index.showToast({
          title: "请输入其他过敏源",
          icon: "none"
        });
        return;
      }
      try {
        common_vendor.index.showLoading({ title: "提交中..." });
        const submitData = {
          category: "allergy",
          allergyName: formData.value.allergyName === "其他（请说明）" ? formData.value.customAllergy.trim() : formData.value.allergyName
        };
        if (editingRecord.value) {
          await utils_api.healthApi.updateRecord(editingRecord.value.id, submitData);
        } else {
          await utils_api.healthApi.createRecord(submitData);
        }
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({
          title: "提交成功",
          icon: "success"
        });
        closeAllergyModal();
        loadRecords();
      } catch (err) {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/profile/health-record.vue:582", "提交失败:", err);
      }
    };
    const closeAllergyModal = () => {
      showAllergyModal.value = false;
      formData.value = {
        allergyName: "",
        customAllergy: ""
      };
      editingRecord.value = null;
    };
    const selectMedicine = (item) => {
      formData.value.medicineName = item.name;
    };
    const onMedicineDateChange = (e) => {
      formData.value.medicineDate = e.detail.value;
      updateMedicineTime();
    };
    const onMedicineTimeOnlyChange = (e) => {
      formData.value.medicineTimeOnly = e.detail.value;
      updateMedicineTime();
    };
    const updateMedicineTime = () => {
      if (formData.value.medicineDate && formData.value.medicineTimeOnly) {
        let timeStr = formData.value.medicineTimeOnly;
        if (timeStr.split(":").length === 2) {
          timeStr = timeStr + ":00";
        }
        formData.value.medicineTime = `${formData.value.medicineDate}T${timeStr}`;
      } else {
        formData.value.medicineTime = "";
      }
    };
    const submitMedicineRecord = async () => {
      if (!formData.value.medicineName) {
        common_vendor.index.showToast({
          title: "请选择药品",
          icon: "none"
        });
        return;
      }
      if (!formData.value.medicineDate || !formData.value.medicineTimeOnly) {
        common_vendor.index.showToast({
          title: "请选择完整的用药时间（日期和时间）",
          icon: "none"
        });
        return;
      }
      if (formData.value.medicineName === "其他（请说明）" && !formData.value.customMedicine.trim()) {
        common_vendor.index.showToast({
          title: "请输入其他药品名称",
          icon: "none"
        });
        return;
      }
      try {
        common_vendor.index.showLoading({ title: "提交中..." });
        const submitData = {
          category: "medicine",
          medicineName: formData.value.medicineName === "其他（请说明）" ? formData.value.customMedicine.trim() : formData.value.medicineName,
          medicineTime: formData.value.medicineTime
        };
        if (editingRecord.value) {
          await utils_api.healthApi.updateRecord(editingRecord.value.id, submitData);
        } else {
          await utils_api.healthApi.createRecord(submitData);
        }
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({
          title: "提交成功",
          icon: "success"
        });
        closeMedicineModal();
        loadRecords();
      } catch (err) {
        common_vendor.index.hideLoading();
        common_vendor.index.__f__("error", "at pages/profile/health-record.vue:680", "提交失败:", err);
      }
    };
    const closeMedicineModal = () => {
      showMedicineModal.value = false;
      formData.value = {
        medicineName: "",
        customMedicine: "",
        medicineTime: "",
        medicineDate: "",
        medicineTimeOnly: ""
      };
      editingRecord.value = null;
    };
    const viewRecord = (record) => {
      if (record.imageUrl) {
        common_vendor.index.previewImage({
          urls: [record.imageUrl],
          current: record.imageUrl
        });
      }
    };
    const editRecord = (record) => {
      editingRecord.value = record;
      if (currentCategory.value === "report" || currentCategory.value === "medical") {
        showImageModal.value = true;
        imagePreview.value = record.imageUrl || "";
        imageFilePath.value = "";
        if (currentCategory.value === "report") {
          recognitionResult.value = {
            name: record.name || "",
            checkTime: record.checkTime || "",
            imageUrl: record.imageUrl || ""
          };
        } else {
          recognitionResult.value = {
            keywords: record.keywords || [],
            imageUrl: record.imageUrl || ""
          };
        }
      } else if (currentCategory.value === "allergy") {
        showAllergyModal.value = true;
        formData.value = {
          allergyName: record.allergyName || record.name || "",
          customAllergy: ""
        };
      } else if (currentCategory.value === "medicine") {
        showMedicineModal.value = true;
        const medicineTime = record.medicineTime || "";
        let medicineDate = "";
        let medicineTimeOnly = "";
        if (medicineTime) {
          if (medicineTime.includes("T")) {
            const parts = medicineTime.split("T");
            if (parts.length >= 2) {
              medicineDate = parts[0];
              let timePart = parts[1];
              if (timePart.split(":").length === 3) {
                timePart = timePart.substring(0, 5);
              }
              medicineTimeOnly = timePart;
            } else {
              medicineDate = parts[0];
            }
          } else {
            const parts = medicineTime.split(" ");
            if (parts.length >= 2) {
              medicineDate = parts[0];
              medicineTimeOnly = parts[1].substring(0, 5);
            } else if (parts.length === 1) {
              medicineDate = parts[0];
            }
          }
        }
        formData.value = {
          medicineName: record.medicineName || record.name || "",
          customMedicine: "",
          medicineTime,
          medicineDate,
          medicineTimeOnly
        };
      }
    };
    const deleteRecord = (record) => {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定要删除这条记录吗？",
        success: async (res) => {
          if (res.confirm) {
            try {
              await utils_api.healthApi.deleteRecord(record.id);
              common_vendor.index.showToast({
                title: "删除成功",
                icon: "success"
              });
              loadRecords();
            } catch (err) {
              common_vendor.index.__f__("error", "at pages/profile/health-record.vue:786", "删除失败:", err);
            }
          }
        }
      });
    };
    common_vendor.onMounted(() => {
      loadRecords();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.o(handleAdd),
        b: common_vendor.f(categories, (category, k0, i0) => {
          return {
            a: common_vendor.t(category.label),
            b: category.value,
            c: currentCategory.value === category.value ? 1 : "",
            d: common_vendor.o(($event) => switchCategory(category.value), category.value)
          };
        }),
        c: loading.value
      }, loading.value ? {} : records.value.length === 0 ? {} : {
        e: common_vendor.f(records.value, (record, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(getRecordDisplayName(record)),
            b: common_vendor.t(common_vendor.unref(utils_common.formatDate)(record.createTime || record.uploadTime)),
            c: record.checkTime
          }, record.checkTime ? {
            d: common_vendor.t(common_vendor.unref(utils_common.formatDate)(record.checkTime, "YYYY-MM-DD"))
          } : {}, {
            e: record.keywords && record.keywords.length > 0
          }, record.keywords && record.keywords.length > 0 ? {
            f: common_vendor.t(record.keywords.join("、"))
          } : {}, {
            g: record.medicineTime
          }, record.medicineTime ? {
            h: common_vendor.t(common_vendor.unref(utils_common.formatDate)(record.medicineTime, "YYYY-MM-DD HH:mm"))
          } : {}, {
            i: record.imageUrl
          }, record.imageUrl ? {
            j: common_vendor.o(($event) => viewRecord(record), record.id)
          } : {}, {
            k: common_vendor.o(($event) => editRecord(record), record.id),
            l: common_vendor.o(($event) => deleteRecord(record), record.id),
            m: record.id
          });
        })
      }, {
        d: records.value.length === 0,
        f: showImageModal.value
      }, showImageModal.value ? common_vendor.e({
        g: common_vendor.t(currentCategory.value === "report" ? "新增检查报告" : "新增病历"),
        h: common_vendor.o(closeImageModal),
        i: common_vendor.t(currentCategory.value === "report" ? "检查报告" : "病历"),
        j: imagePreview.value
      }, imagePreview.value ? {
        k: imagePreview.value
      } : {}, {
        l: common_vendor.o(chooseImageFile),
        m: recognitionResult.value
      }, recognitionResult.value ? common_vendor.e({
        n: currentCategory.value === "report"
      }, currentCategory.value === "report" ? {
        o: common_vendor.o(($event) => recognitionResult.value.name = $event),
        p: common_vendor.p({
          label: "报告名称",
          required: true,
          placeholder: "请输入报告名称",
          modelValue: recognitionResult.value.name
        }),
        q: common_vendor.t(recognitionResult.value.checkTime || "请选择检查时间"),
        r: recognitionResult.value.checkTime,
        s: common_vendor.o(onCheckTimeChange)
      } : {
        t: common_vendor.t(recognitionResult.value.time || "请选择病历时间"),
        v: recognitionResult.value.time,
        w: common_vendor.o(onMedicalTimeChange),
        x: common_vendor.f(recognitionResult.value.keywords, (keyword, index, i0) => {
          return {
            a: common_vendor.t(keyword),
            b: index
          };
        }),
        y: additionalKeywords.value,
        z: common_vendor.o(($event) => additionalKeywords.value = $event.detail.value)
      }) : {}, {
        A: imagePreview.value && !recognitionResult.value
      }, imagePreview.value && !recognitionResult.value ? {
        B: common_vendor.t(recognizing.value ? "识别中..." : "开始识别"),
        C: common_vendor.o(recognizeImage),
        D: recognizing.value
      } : {}, {
        E: common_vendor.o(closeImageModal),
        F: common_vendor.o(submitImageRecord),
        G: !canSubmitImage.value,
        H: common_vendor.o(() => {
        }),
        I: common_vendor.o(closeImageModal)
      }) : {}, {
        J: showAllergyModal.value
      }, showAllergyModal.value ? common_vendor.e({
        K: common_vendor.t(editingRecord.value ? "编辑过敏史" : "新增过敏史"),
        L: common_vendor.o(closeAllergyModal),
        M: common_vendor.f(common_vendor.unref(data_allergyData.allergyData), (category, k0, i0) => {
          return {
            a: common_vendor.t(category.category),
            b: common_vendor.f(category.items, (item, k1, i1) => {
              return {
                a: common_vendor.t(item),
                b: item,
                c: formData.value.allergyName === item ? 1 : "",
                d: common_vendor.o(($event) => selectAllergy(item), item)
              };
            }),
            c: category.category
          };
        }),
        N: formData.value.allergyName === "其他（请说明）"
      }, formData.value.allergyName === "其他（请说明）" ? {
        O: formData.value.customAllergy,
        P: common_vendor.o(($event) => formData.value.customAllergy = $event.detail.value)
      } : {}, {
        Q: common_vendor.o(closeAllergyModal),
        R: common_vendor.o(submitAllergyRecord),
        S: common_vendor.o(() => {
        }),
        T: common_vendor.o(closeAllergyModal)
      }) : {}, {
        U: showMedicineModal.value
      }, showMedicineModal.value ? common_vendor.e({
        V: common_vendor.t(editingRecord.value ? "编辑用药记录" : "新增用药记录"),
        W: common_vendor.o(closeMedicineModal),
        X: common_vendor.f(common_vendor.unref(data_medicineData.medicineData), (category, k0, i0) => {
          return {
            a: common_vendor.t(category.category),
            b: common_vendor.f(category.items, (item, k1, i1) => {
              return common_vendor.e({
                a: common_vendor.t(item.name),
                b: item.unit
              }, item.unit ? {
                c: common_vendor.t(item.unit)
              } : {}, {
                d: item.name,
                e: formData.value.medicineName === item.name ? 1 : "",
                f: common_vendor.o(($event) => selectMedicine(item), item.name)
              });
            }),
            c: category.category
          };
        }),
        Y: formData.value.medicineName === "其他（请说明）"
      }, formData.value.medicineName === "其他（请说明）" ? {
        Z: formData.value.customMedicine,
        aa: common_vendor.o(($event) => formData.value.customMedicine = $event.detail.value)
      } : {}, {
        ab: common_vendor.t(formData.value.medicineDate || "选择日期"),
        ac: formData.value.medicineDate,
        ad: common_vendor.o(onMedicineDateChange),
        ae: common_vendor.t(formData.value.medicineTimeOnly || "选择时间"),
        af: formData.value.medicineTimeOnly,
        ag: common_vendor.o(onMedicineTimeOnlyChange),
        ah: common_vendor.o(closeMedicineModal),
        ai: common_vendor.o(submitMedicineRecord),
        aj: common_vendor.o(() => {
        }),
        ak: common_vendor.o(closeMedicineModal)
      }) : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-1fb28ba8"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/profile/health-record.js.map
