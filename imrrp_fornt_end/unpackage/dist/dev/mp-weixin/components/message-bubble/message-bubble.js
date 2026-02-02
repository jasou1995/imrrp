"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_common = require("../../utils/common.js");
const utils_markdown = require("../../utils/markdown.js");
const _sfc_main = {
  __name: "message-bubble",
  props: {
    message: {
      type: Object,
      required: true
    },
    isSelf: {
      type: Boolean,
      default: false
    },
    avatar: {
      type: String,
      default: ""
    }
  },
  emits: ["appointment-action"],
  setup(__props, { emit: __emit }) {
    const logBubble = (event, detail = "") => common_vendor.index.__f__("log", "at components/message-bubble/message-bubble.vue:73", `【${event}】${detail}`);
    const props = __props;
    const defaultAvatar = common_vendor.computed(() => {
      if (props.message && props.message.senderType) {
        return utils_common.getDefaultAvatar(props.message.senderType);
      }
      return utils_common.getDefaultAvatar("patient");
    });
    const formatTime = (time) => {
      if (!time)
        return "";
      const date = new Date(time);
      const now = /* @__PURE__ */ new Date();
      const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
      const msgDate = new Date(date.getFullYear(), date.getMonth(), date.getDate());
      if (msgDate.getTime() === today.getTime()) {
        return utils_common.formatDate(date, "HH:mm");
      } else {
        return utils_common.formatDate(date, "MM-DD HH:mm");
      }
    };
    const previewImage = () => {
      common_vendor.index.previewImage({
        urls: [props.message.content],
        current: props.message.content
      });
    };
    const isAiMessage = common_vendor.computed(() => {
      if (!props.message)
        return false;
      if (props.message.from === "ai")
        return true;
      if (props.message.senderType === "ai")
        return true;
      if (!props.isSelf && props.message.content) {
        const content = props.message.content;
        if (/^#{1,3}\s|^\*\s|^-\s|^\d+\.\s|```|`[^`]+`|\*\*[^*]+\*\*/.test(content)) {
          return true;
        }
      }
      return false;
    });
    const aiMessageHtml = common_vendor.computed(() => {
      if (!isAiMessage.value || !props.message.content)
        return "";
      return utils_markdown.markdownToHtml(props.message.content);
    });
    const emit = __emit;
    const isAppointmentMessage = common_vendor.computed(() => {
      if (!props.message)
        return false;
      const type = String(props.message.type || "").toLowerCase();
      if (type !== "system")
        return false;
      const tag = String(props.message.systemTag || "").toUpperCase();
      const extra = props.message.extra || {};
      const hasAppointmentTag = tag.includes("APPOINTMENT");
      const hasAppointmentFields = !!extra.appointmentId || !!extra.appointmentTime || !!extra.appointmentDate || !!extra.patientName || !!extra.status || !!extra.appointmentStatus;
      return hasAppointmentTag || hasAppointmentFields;
    });
    const appointmentExtra = common_vendor.computed(() => props.message.extra || {});
    const formatAppointmentTime = (value) => {
      if (!value)
        return "";
      return utils_common.formatDate(value, "YYYY-MM-DD HH:mm");
    };
    const appointmentTimeText = common_vendor.computed(
      () => formatAppointmentTime(
        appointmentExtra.value.appointmentTime || appointmentExtra.value.appointmentDate || appointmentExtra.value.visitTime || appointmentExtra.value.time || props.message.time
      )
    );
    const appointmentPatientText = common_vendor.computed(() => {
      const patientName = appointmentExtra.value.patientName;
      const contact = appointmentExtra.value.patientContact;
      if (!patientName && !contact)
        return "";
      if (patientName && contact)
        return `${patientName} (${contact})`;
      return patientName || contact || "";
    });
    const appointmentDoctorText = common_vendor.computed(
      () => appointmentExtra.value.doctorName || ""
    );
    const appointmentSymptomText = common_vendor.computed(
      () => appointmentExtra.value.symptomDescription || appointmentExtra.value.remark || appointmentExtra.value.description || ""
    );
    const resolvedAppointmentStatus = common_vendor.computed(() => {
      const extra = appointmentExtra.value;
      const raw = extra.status || extra.appointmentStatus || extra.latestStatus || extra.progressStatus || "";
      return String(raw).toLowerCase();
    });
    const appointmentStatusLabel = common_vendor.computed(() => {
      const status = resolvedAppointmentStatus.value;
      const tag = String(props.message.systemTag || "").toUpperCase();
      const statusMap = {
        booked: "已预约",
        pending: "待就诊",
        completed: "已完成",
        cancelled: "已取消",
        canceled: "已取消",
        rejected: "已拒绝",
        accepted: "已接受",
        confirmed: "预约已确认",
        finished: "就诊已完成"
      };
      if (status && statusMap[status]) {
        return statusMap[status];
      }
      if (tag.includes("CREATED") || tag.includes("BOOKED"))
        return "已预约";
      if (tag.includes("ACCEPT"))
        return "预约已接受";
      if (tag.includes("REJECT"))
        return "预约已拒绝";
      if (tag.includes("COMPLETE") || tag.includes("FINISH"))
        return "就诊已完成";
      return "预约通知";
    });
    const appointmentStatusClass = common_vendor.computed(() => {
      const status = resolvedAppointmentStatus.value;
      if (status === "booked" || status === "confirmed")
        return "status-booked";
      if (status === "pending")
        return "status-pending";
      if (status === "completed" || status === "finished")
        return "status-completed";
      if (status === "cancelled" || status === "canceled" || status === "rejected")
        return "status-cancelled";
      if (status === "accepted")
        return "status-accepted";
      return "status-default";
    });
    const appointmentTitle = common_vendor.computed(() => {
      if (props.message.content)
        return props.message.content;
      return "预约通知";
    });
    const handleAppointmentCardClick = () => {
      if (!isAppointmentMessage.value) {
        return;
      }
      logBubble("预约卡片点击", `messageId=${props.message.id || "-"} status=${appointmentStatusLabel.value}`);
      emit("appointment-action", {
        message: props.message,
        extra: appointmentExtra.value
      });
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: isAppointmentMessage.value
      }, isAppointmentMessage.value ? common_vendor.e({
        b: common_vendor.t(appointmentTitle.value),
        c: common_vendor.t(appointmentStatusLabel.value),
        d: common_vendor.n(appointmentStatusClass.value),
        e: appointmentTimeText.value
      }, appointmentTimeText.value ? {
        f: common_vendor.t(appointmentTimeText.value)
      } : {}, {
        g: appointmentPatientText.value
      }, appointmentPatientText.value ? {
        h: common_vendor.t(appointmentPatientText.value)
      } : {}, {
        i: appointmentDoctorText.value
      }, appointmentDoctorText.value ? {
        j: common_vendor.t(appointmentDoctorText.value)
      } : {}, {
        k: appointmentSymptomText.value
      }, appointmentSymptomText.value ? {
        l: common_vendor.t(appointmentSymptomText.value)
      } : {}, {
        m: common_vendor.t(formatTime(__props.message.time)),
        n: common_vendor.o(handleAppointmentCardClick)
      }) : __props.message.type === "system" ? {
        p: common_vendor.t(__props.message.content),
        q: common_vendor.t(formatTime(__props.message.time))
      } : common_vendor.e({
        r: !__props.isSelf
      }, !__props.isSelf ? {
        s: __props.avatar || defaultAvatar.value
      } : {}, {
        t: __props.message.type === "text"
      }, __props.message.type === "text" ? common_vendor.e({
        v: isAiMessage.value
      }, isAiMessage.value ? {
        w: aiMessageHtml.value
      } : {
        x: common_vendor.t(__props.message.content)
      }) : __props.message.type === "image" ? {
        z: __props.message.content,
        A: common_vendor.o(previewImage)
      } : {}, {
        y: __props.message.type === "image",
        B: common_vendor.t(formatTime(__props.message.time)),
        C: __props.isSelf
      }, __props.isSelf ? {
        D: __props.avatar || defaultAvatar.value
      } : {}, {
        E: common_vendor.n(__props.isSelf ? "self" : "other")
      }), {
        o: __props.message.type === "system"
      });
    };
  }
};
const Component = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-6367dbc0"]]);
wx.createComponent(Component);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/components/message-bubble/message-bubble.js.map
