"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_messageSocket = require("../../utils/message-socket.js");
const utils_api = require("../../utils/api.js");
const utils_common = require("../../utils/common.js");
if (!Math) {
  MessageBubble();
}
const MessageBubble = () => "../../components/message-bubble/message-bubble.js";
const _sfc_main = {
  __name: "chat",
  setup(__props) {
    const store = common_vendor.useStore();
    const logChat = (event, detail = "") => common_vendor.index.__f__("log", "at pages/message/chat.vue:151", `【${event}】${detail}`);
    const currentUserId = common_vendor.computed(() => {
      var _a;
      return (_a = store.state.userInfo) == null ? void 0 : _a.id;
    });
    const isDoctor = common_vendor.computed(() => store.getters.isDoctor);
    const sessionId = common_vendor.ref(null);
    const targetName = common_vendor.ref("");
    const targetRole = common_vendor.ref("doctor");
    const doctorId = common_vendor.ref(null);
    const patientId = common_vendor.ref(null);
    const messages = common_vendor.ref([]);
    const messageIds = /* @__PURE__ */ new Set();
    const inputText = common_vendor.ref("");
    const scrollTop = common_vendor.ref(0);
    const loadingMore = common_vendor.ref(false);
    const userAvatar = common_vendor.ref(utils_common.getDefaultAvatar("patient"));
    const doctorAvatar = common_vendor.ref(utils_common.getDefaultAvatar("doctor"));
    const socketListeners = [];
    const isPageVisible = common_vendor.ref(false);
    const showPatientPanel = common_vendor.ref(false);
    const patientContext = common_vendor.ref(null);
    const loadingContext = common_vendor.ref(false);
    const normalizeMessage = (raw) => ({
      id: raw.id,
      type: raw.messageType === "SYSTEM" ? "system" : (raw.messageType || "TEXT").toLowerCase(),
      content: raw.content,
      senderId: raw.senderId,
      senderType: raw.senderType,
      time: raw.createdAt,
      extra: raw.extraData,
      systemTag: raw.systemTag
    });
    const normalizeId = (value) => {
      if (value === void 0 || value === null || value === "")
        return null;
      const num = Number(value);
      return Number.isNaN(num) ? null : num;
    };
    const initSession = async (doctor) => {
      const doctorKey = normalizeId(doctor);
      if (!doctorKey)
        return;
      logChat("会话初始化", `根据 doctorId=${doctorKey} 创建会话`);
      const res = await utils_api.messageApi.createSession({ doctorId: doctorKey });
      if (res.code === 200 && res.data) {
        const session = res.data;
        sessionId.value = normalizeId(session.sessionId);
        targetName.value = session.targetName || targetName.value;
        targetRole.value = session.targetRole || targetRole.value;
        doctorId.value = normalizeId(session.doctorId);
        patientId.value = normalizeId(session.patientId);
      }
    };
    const upsertMessageIds = (list, { reset = false } = {}) => {
      if (reset) {
        messageIds.clear();
      }
      return list.filter((item) => {
        const messageKey = item == null ? void 0 : item.id;
        if (!messageKey)
          return false;
        if (messageIds.has(messageKey))
          return false;
        messageIds.add(messageKey);
        return true;
      });
    };
    const loadMessages = async (beforeId) => {
      if (!sessionId.value)
        return;
      try {
        logChat("消息加载", beforeId ? `继续加载 beforeId=${beforeId}` : "加载最新 30 条");
        const params = { size: 30 };
        if (beforeId) {
          params.lastId = beforeId;
        }
        const res = await utils_api.messageApi.getMessages(sessionId.value, params);
        if (res.code === 200) {
          const list = (res.data || []).map(normalizeMessage);
          if (beforeId) {
            const uniqueList = upsertMessageIds(list);
            if (uniqueList.length) {
              messages.value = [...uniqueList, ...messages.value];
              logChat("历史消息拼接", `追加 ${uniqueList.length} 条`);
            }
          } else {
            const uniqueList = upsertMessageIds(list, { reset: true });
            messages.value = uniqueList;
            common_vendor.nextTick$1(scrollToBottom);
            logChat("最新消息刷新", `共加载 ${uniqueList.length} 条`);
          }
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/message/chat.vue:249", "【聊天消息加载失败】", err);
      }
    };
    const loadMoreMessages = async () => {
      var _a;
      if (loadingMore.value || messages.value.length === 0)
        return;
      loadingMore.value = true;
      try {
        const firstId = (_a = messages.value[0]) == null ? void 0 : _a.id;
        logChat("上拉加载消息", `firstId=${firstId}`);
        await loadMessages(firstId);
      } finally {
        loadingMore.value = false;
      }
    };
    const sendTextMessage = () => {
      if (!inputText.value.trim() || !sessionId.value)
        return;
      utils_messageSocket.messageSocket.send("SEND_CHAT", {
        sessionId: sessionId.value,
        content: inputText.value.trim(),
        messageType: "TEXT"
      });
      logChat("发送文本消息", `sessionId=${sessionId.value}`);
      inputText.value = "";
    };
    const chooseImage = () => {
      common_vendor.index.showToast({
        title: "暂不支持发送图片",
        icon: "none"
      });
    };
    const scrollToBottom = () => {
      scrollTop.value = Date.now();
    };
    const markSessionRead = async () => {
      if (!sessionId.value)
        return;
      try {
        await utils_api.messageApi.markRead(sessionId.value);
        logChat("会话读状态更新", `sessionId=${sessionId.value}`);
      } catch (err) {
        common_vendor.index.__f__("warn", "at pages/message/chat.vue:299", "【标记会话已读失败】", err);
      }
    };
    const handleIncomingMessage = (message) => {
      if (!message || !sessionId.value)
        return;
      if (normalizeId(message.sessionId) !== sessionId.value)
        return;
      const normalized = normalizeMessage(message);
      const messageKey = normalized == null ? void 0 : normalized.id;
      if (messageKey && messageIds.has(messageKey))
        return;
      messages.value.push(normalized);
      if (messageKey) {
        messageIds.add(messageKey);
      }
      logChat("收到实时消息", `messageId=${messageKey || "-"} type=${normalized.type}`);
      common_vendor.nextTick$1(scrollToBottom);
      if (isPageVisible.value) {
        markSessionRead();
      }
    };
    const registerSocket = () => {
      const messageHandler = (msg) => handleIncomingMessage(msg);
      utils_messageSocket.messageSocket.on("CHAT_MESSAGE", messageHandler);
      socketListeners.push(["CHAT_MESSAGE", messageHandler]);
      logChat("Socket注册", "监听 CHAT_MESSAGE");
    };
    const cleanupSocket = () => {
      socketListeners.forEach(([type, handler]) => utils_messageSocket.messageSocket.off(type, handler));
      socketListeners.length = 0;
      logChat("Socket注销", "清除聊天页面全部监听");
    };
    const loadPatientContext = async () => {
      if (!sessionId.value)
        return;
      loadingContext.value = true;
      try {
        const res = await utils_api.messageApi.getPatientContext(sessionId.value);
        if (res.code === 200) {
          patientContext.value = res.data;
          logChat("患者档案加载成功", `sessionId=${sessionId.value}`);
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/message/chat.vue:346", "【加载患者档案失败】", err);
      } finally {
        loadingContext.value = false;
      }
    };
    const togglePatientPanel = async () => {
      if (!showPatientPanel.value && !patientContext.value) {
        await loadPatientContext();
      }
      showPatientPanel.value = !showPatientPanel.value;
      logChat("患者档案面板切换", showPatientPanel.value ? "已展开" : "已收起");
    };
    const normalizeImageList = (imageUrl) => {
      if (!imageUrl)
        return [];
      if (Array.isArray(imageUrl)) {
        return imageUrl.filter(Boolean);
      }
      if (typeof imageUrl === "string" && imageUrl.includes(",")) {
        return imageUrl.split(",").map((item) => item.trim()).filter(Boolean);
      }
      return [imageUrl];
    };
    const formatRecordTime = (value, mode = "date") => {
      if (!value) {
        return mode === "date" ? "未记录" : "暂无";
      }
      const date = new Date(value);
      if (Number.isNaN(date.getTime())) {
        return value;
      }
      const pad = (n) => n < 10 ? `0${n}` : `${n}`;
      const datePart = `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
      if (mode === "date") {
        return datePart;
      }
      return `${datePart} ${pad(date.getHours())}:${pad(date.getMinutes())}`;
    };
    const defaultRecordName = (category) => {
      if (category === "medical")
        return "病历记录";
      if (category === "report")
        return "检查报告";
      return "健康记录";
    };
    const handleRecordCardClick = (record, category) => {
      if (!record)
        return;
      if (category === "report" || category === "medical") {
        const urls = normalizeImageList(record.imageUrl);
        if (!urls.length) {
          common_vendor.index.showToast({
            title: "该记录暂无图片",
            icon: "none"
          });
          return;
        }
        common_vendor.index.previewImage({
          urls,
          current: urls[0]
        });
      }
    };
    const renderRecordTitle = (key) => {
      const map = {
        medical: "病历",
        report: "检查报告",
        allergy: "过敏史",
        medicine: "用药记录"
      };
      return map[key] || key;
    };
    const resolveAppointmentInfo = (payload) => {
      const source = (payload == null ? void 0 : payload.message) || payload;
      if (!source) {
        return {};
      }
      const extra = (payload == null ? void 0 : payload.extra) || source.extra || {};
      const status = extra.status || extra.appointmentStatus || extra.latestStatus || extra.progressStatus || "";
      const normalizedStatus = String(status).toLowerCase();
      const appointmentId = extra.appointmentId || extra.id || null;
      return {
        message: source,
        extra,
        appointmentId,
        status: normalizedStatus
      };
    };
    const cancelAppointmentFromChat = (appointmentId) => {
      if (!appointmentId)
        return;
      common_vendor.index.showModal({
        title: "提示",
        content: "确定要取消这个预约吗？",
        success: async (res) => {
          if (!res.confirm)
            return;
          try {
            common_vendor.index.showLoading({
              title: "取消中..."
            });
            const result = await utils_api.appointmentApi.cancelAppointment(appointmentId);
            if (result.code === 200) {
              common_vendor.index.showToast({
                title: "取消成功",
                icon: "success"
              });
              logChat("聊天操作预约", `取消预约成功，appointmentId=${appointmentId}`);
              await loadMessages();
            } else {
              common_vendor.index.showToast({
                title: result.message || "取消失败",
                icon: "none"
              });
            }
          } catch (err) {
            common_vendor.index.showToast({
              title: err.message || "取消失败",
              icon: "none"
            });
          } finally {
            common_vendor.index.hideLoading();
          }
        }
      });
    };
    const completeAppointmentFromChat = (appointmentId) => {
      if (!appointmentId)
        return;
      common_vendor.index.showModal({
        title: "提示",
        content: "确认已完成就诊吗？",
        success: async (res) => {
          if (!res.confirm)
            return;
          try {
            common_vendor.index.showLoading({
              title: "确认中..."
            });
            const result = await utils_api.appointmentApi.completeAppointment(appointmentId);
            if (result.code === 200) {
              common_vendor.index.showToast({
                title: "确认成功",
                icon: "success"
              });
              logChat("聊天操作预约", `确认完成成功，appointmentId=${appointmentId}`);
              await loadMessages();
            } else {
              common_vendor.index.showToast({
                title: result.message || "确认失败",
                icon: "none"
              });
            }
          } catch (err) {
            common_vendor.index.showToast({
              title: err.message || "确认失败",
              icon: "none"
            });
          } finally {
            common_vendor.index.hideLoading();
          }
        }
      });
    };
    const respondAppointmentFromChat = (appointmentId, accept) => {
      if (!appointmentId)
        return;
      const action = accept ? "接受" : "拒绝";
      common_vendor.index.showModal({
        title: "提示",
        content: `确定要${action}这个预约吗？`,
        editable: true,
        placeholderText: accept ? "请输入回复备注（选填）" : "请输入拒绝原因（选填）",
        success: async (res) => {
          if (!res.confirm)
            return;
          try {
            common_vendor.index.showLoading({
              title: `${action}中...`
            });
            const result = await utils_api.appointmentApi.respondAppointment(appointmentId, {
              accept,
              response: res.content || null
            });
            if (result.code === 200) {
              common_vendor.index.showToast({
                title: `${action}成功`,
                icon: "success"
              });
              logChat("聊天操作预约", `${action}预约成功，appointmentId=${appointmentId}`);
              await loadMessages();
            } else {
              common_vendor.index.showToast({
                title: result.message || `${action}失败`,
                icon: "none"
              });
            }
          } catch (err) {
            common_vendor.index.showToast({
              title: err.message || `${action}失败`,
              icon: "none"
            });
          } finally {
            common_vendor.index.hideLoading();
          }
        }
      });
    };
    const buildPatientActions = (info) => {
      const actions = [];
      if (["booked", "pending"].includes(info.status)) {
        actions.push({
          label: "取消预约",
          handler: () => cancelAppointmentFromChat(info.appointmentId)
        });
      }
      if (info.status === "pending") {
        actions.push({
          label: "确认完成",
          handler: () => completeAppointmentFromChat(info.appointmentId)
        });
      }
      return actions;
    };
    const buildDoctorActions = (info) => {
      const actions = [];
      if (info.status === "booked") {
        actions.push({
          label: "接受预约",
          handler: () => respondAppointmentFromChat(info.appointmentId, true)
        });
        actions.push({
          label: "拒绝预约",
          handler: () => respondAppointmentFromChat(info.appointmentId, false)
        });
      }
      return actions;
    };
    const handleAppointmentAction = (payload) => {
      const info = resolveAppointmentInfo(payload);
      if (!info.appointmentId) {
        common_vendor.index.showToast({
          title: "未找到预约信息",
          icon: "none"
        });
        return;
      }
      const actions = isDoctor.value ? buildDoctorActions(info) : buildPatientActions(info);
      if (!actions.length) {
        common_vendor.index.showToast({
          title: "暂无可执行操作",
          icon: "none"
        });
        return;
      }
      logChat("预约操作入口", `可执行动作 ${actions.map((item) => item.label).join("/")}`);
      if (actions.length === 1) {
        actions[0].handler();
        return;
      }
      common_vendor.index.showActionSheet({
        itemList: actions.map((item) => item.label),
        success: ({ tapIndex }) => {
          const action = actions[tapIndex];
          if (action) {
            action.handler();
          }
        }
      });
    };
    common_vendor.onLoad(async (options) => {
      targetName.value = decodeURIComponent(options.targetName || "");
      targetRole.value = options.targetRole || "doctor";
      doctorId.value = normalizeId(options.doctorId);
      patientId.value = normalizeId(options.patientId);
      if (options.sessionId) {
        sessionId.value = normalizeId(options.sessionId);
      } else if (options.doctorId) {
        await initSession(options.doctorId);
      }
      logChat("聊天页面加载", `sessionId=${sessionId.value || "新会话"}`);
      registerSocket();
      await loadMessages();
      markSessionRead();
    });
    common_vendor.onShow(() => {
      isPageVisible.value = true;
      logChat("聊天页面前台", "重新标记会话已读");
      markSessionRead();
    });
    common_vendor.onHide(() => {
      isPageVisible.value = false;
      logChat("聊天页面后台", "暂停自动已读");
    });
    common_vendor.onUnmounted(() => {
      cleanupSocket();
    });
    return (_ctx, _cache) => {
      var _a, _b, _c, _d;
      return common_vendor.e({
        a: common_vendor.t(targetName.value || "会话"),
        b: common_vendor.t(targetRole.value === "doctor" ? "医生" : "患者"),
        c: isDoctor.value
      }, isDoctor.value ? {
        d: common_vendor.t(showPatientPanel.value ? "收起档案" : "查看档案"),
        e: common_vendor.o(togglePatientPanel),
        f: loadingContext.value
      } : {}, {
        g: isDoctor.value && showPatientPanel.value
      }, isDoctor.value && showPatientPanel.value ? {
        h: common_vendor.t(((_a = patientContext.value) == null ? void 0 : _a.patientName) || "未知"),
        i: common_vendor.t(((_b = patientContext.value) == null ? void 0 : _b.contact) || "未填写"),
        j: common_vendor.t(((_c = patientContext.value) == null ? void 0 : _c.region) || "未填写"),
        k: common_vendor.f(((_d = patientContext.value) == null ? void 0 : _d.records) || {}, (list, key, i0) => {
          return common_vendor.e({
            a: common_vendor.t(renderRecordTitle(key)),
            b: common_vendor.t(list && list.length || 0),
            c: !list || list.length === 0
          }, !list || list.length === 0 ? {} : common_vendor.e({
            d: key === "report" || key === "medical"
          }, key === "report" || key === "medical" ? {
            e: common_vendor.f(list, (item, k1, i1) => {
              return common_vendor.e({
                a: item.imageUrl
              }, item.imageUrl ? {
                b: item.imageUrl
              } : {}, {
                c: common_vendor.t(item.name || defaultRecordName(key)),
                d: common_vendor.t(formatRecordTime(item.checkTime || item.createTime, "date")),
                e: key === "medical" && item.keywords && item.keywords.length
              }, key === "medical" && item.keywords && item.keywords.length ? {
                f: common_vendor.f(item.keywords, (keyword, k2, i2) => {
                  return {
                    a: common_vendor.t(keyword),
                    b: keyword
                  };
                })
              } : {}, {
                g: item.imageUrl
              }, item.imageUrl ? {} : {}, {
                h: item.id,
                i: common_vendor.o(($event) => handleRecordCardClick(item, key), item.id)
              });
            })
          } : key === "allergy" ? {
            g: common_vendor.f(list, (item, k1, i1) => {
              return common_vendor.e({
                a: common_vendor.t(item.allergyName || item.name || "过敏记录"),
                b: common_vendor.t(formatRecordTime(item.createTime || item.uploadTime, "datetime")),
                c: item.description || item.name
              }, item.description || item.name ? {
                d: common_vendor.t(item.description || item.name)
              } : {}, {
                e: item.id
              });
            })
          } : key === "medicine" ? {
            i: common_vendor.f(list, (item, k1, i1) => {
              return common_vendor.e({
                a: common_vendor.t(item.medicineName || item.name || "用药记录"),
                b: common_vendor.t(formatRecordTime(item.medicineTime || item.createTime, "datetime")),
                c: item.keywords && item.keywords.length
              }, item.keywords && item.keywords.length ? {
                d: common_vendor.t(item.keywords.join("、"))
              } : {}, {
                e: item.id
              });
            })
          } : {
            j: common_vendor.f(list, (item, k1, i1) => {
              return {
                a: common_vendor.t(item.name || "健康记录"),
                b: common_vendor.t(formatRecordTime(item.createTime, "datetime")),
                c: item.id
              };
            })
          }, {
            f: key === "allergy",
            h: key === "medicine"
          }), {
            k: key
          });
        })
      } : {}, {
        l: loadingMore.value
      }, loadingMore.value ? {} : {}, {
        m: common_vendor.f(messages.value, (message, k0, i0) => {
          return {
            a: message.id,
            b: common_vendor.o(handleAppointmentAction, message.id),
            c: "013fa921-0-" + i0,
            d: common_vendor.p({
              message,
              ["is-self"]: message.senderId === currentUserId.value,
              avatar: message.senderType === "patient" ? userAvatar.value : doctorAvatar.value
            })
          };
        }),
        n: scrollTop.value,
        o: common_vendor.o(loadMoreMessages),
        p: common_vendor.o(sendTextMessage),
        q: inputText.value,
        r: common_vendor.o(($event) => inputText.value = $event.detail.value),
        s: common_vendor.o(chooseImage),
        t: common_vendor.o(sendTextMessage),
        v: !inputText.value.trim()
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-013fa921"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/message/chat.js.map
