"use strict";
const common_vendor = require("../../common/vendor.js");
const _sfc_main = {
  __name: "form-input",
  props: {
    label: {
      type: String,
      required: true
    },
    modelValue: {
      type: [String, Number],
      default: ""
    },
    type: {
      type: String,
      default: "text"
    },
    placeholder: {
      type: String,
      default: "请输入"
    },
    required: {
      type: Boolean,
      default: false
    },
    disabled: {
      type: Boolean,
      default: false
    },
    maxlength: {
      type: Number,
      default: -1
    },
    autoHeight: {
      type: Boolean,
      default: false
    },
    pickerRange: {
      type: Array,
      default: () => []
    },
    error: {
      type: String,
      default: ""
    }
  },
  emits: ["update:modelValue", "blur"],
  setup(__props, { emit: __emit }) {
    const props = __props;
    const emit = __emit;
    const pickerIndex = common_vendor.computed(() => {
      if (props.type === "picker" && props.modelValue) {
        return props.pickerRange.findIndex((item) => item === props.modelValue || item.value === props.modelValue);
      }
      return 0;
    });
    const handleInput = (e) => {
      emit("update:modelValue", e.detail.value);
    };
    const handleBlur = (e) => {
      emit("blur", e);
    };
    const handlePickerChange = (e) => {
      const index = e.detail.value;
      const selected = props.pickerRange[index];
      emit("update:modelValue", typeof selected === "object" ? selected.value : selected);
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: __props.required
      }, __props.required ? {} : {}, {
        b: common_vendor.t(__props.label),
        c: __props.type === "text" || __props.type === "number"
      }, __props.type === "text" || __props.type === "number" ? {
        d: __props.type,
        e: __props.modelValue,
        f: __props.placeholder,
        g: __props.disabled,
        h: __props.maxlength,
        i: common_vendor.o(handleInput),
        j: common_vendor.o(handleBlur)
      } : __props.type === "textarea" ? {
        l: __props.modelValue,
        m: __props.placeholder,
        n: __props.disabled,
        o: __props.maxlength,
        p: __props.autoHeight,
        q: common_vendor.o(handleInput),
        r: common_vendor.o(handleBlur)
      } : __props.type === "picker" ? {
        t: common_vendor.t(__props.modelValue || __props.placeholder),
        v: common_vendor.n(!__props.modelValue ? "placeholder" : ""),
        w: pickerIndex.value,
        x: __props.pickerRange,
        y: common_vendor.o(handlePickerChange)
      } : {}, {
        k: __props.type === "textarea",
        s: __props.type === "picker",
        z: __props.error
      }, __props.error ? {
        A: common_vendor.t(__props.error)
      } : {});
    };
  }
};
const Component = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-dce4b452"]]);
wx.createComponent(Component);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/components/form-input/form-input.js.map
