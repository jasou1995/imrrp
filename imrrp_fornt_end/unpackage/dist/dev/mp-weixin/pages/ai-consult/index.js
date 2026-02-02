"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_messageSocket = require("../../utils/message-socket.js");
const utils_common = require("../../utils/common.js");
if (!Math) {
  MessageBubble();
}
const MessageBubble = () => "../../components/message-bubble/message-bubble.js";
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const store = common_vendor.useStore();
    const messages = common_vendor.ref([]);
    const inputText = common_vendor.ref("");
    const scrollTop = common_vendor.ref(0);
    const aiThinking = common_vendor.ref(false);
    const userInfo = common_vendor.computed(() => store.state.userInfo || {});
    const userAvatar = common_vendor.computed(() => {
      const userType = userInfo.value.userType || userInfo.value.role || "patient";
      return utils_common.getDefaultAvatar(userType);
    });
    const aiAvatar = common_vendor.ref("/static/doctor-default-avatar.png");
    const socketListeners = [];
    let currentAiMessageId = null;
    const logAiConsult = (event, detail = "") => common_vendor.index.__f__("log", "at pages/ai-consult/index.vue:62", `【${event}】${detail}`);
    const sendMessage = () => {
      if (!inputText.value.trim() || aiThinking.value)
        return;
      const question = inputText.value.trim();
      const userMessage = {
        id: Date.now(),
        from: "user",
        type: "text",
        content: question,
        time: /* @__PURE__ */ new Date()
      };
      messages.value.push(userMessage);
      inputText.value = "";
      common_vendor.nextTick$1(() => {
        scrollToBottom();
      });
      aiThinking.value = true;
      currentAiMessageId = Date.now() + 1;
      const aiMessage = {
        id: currentAiMessageId,
        from: "ai",
        type: "text",
        content: "",
        time: /* @__PURE__ */ new Date()
      };
      messages.value.push(aiMessage);
      utils_messageSocket.messageSocket.send("AI_CONSULT", {
        question
      });
      logAiConsult("发送AI咨询请求", `question=${question}`);
    };
    const handleAiConsultStart = (data) => {
      logAiConsult("AI咨询开始", JSON.stringify(data));
      aiThinking.value = true;
    };
    const handleAiConsultChunk = (data) => {
      if (!currentAiMessageId)
        return;
      const chunk = data.chunk || "";
      if (!chunk)
        return;
      logAiConsult("收到AI数据块", `chunk长度=${chunk.length}`);
      const aiMessage = messages.value.find((msg) => msg.id === currentAiMessageId);
      if (aiMessage) {
        aiMessage.content += chunk;
        common_vendor.nextTick$1(() => {
          scrollToBottom();
        });
      }
    };
    const handleAiConsultComplete = (data) => {
      var _a;
      logAiConsult("AI咨询完成", `总长度=${((_a = data.content) == null ? void 0 : _a.length) || 0}`);
      aiThinking.value = false;
      if (currentAiMessageId) {
        const aiMessage = messages.value.find((msg) => msg.id === currentAiMessageId);
        if (aiMessage && data.content) {
          aiMessage.content = data.content;
        }
      }
      currentAiMessageId = null;
      common_vendor.nextTick$1(() => {
        scrollToBottom();
      });
    };
    const handleAiConsultError = (data) => {
      logAiConsult("AI咨询错误", data.message || "未知错误");
      aiThinking.value = false;
      const aiMessage = messages.value.find((msg) => msg.id === currentAiMessageId);
      if (aiMessage) {
        aiMessage.content = data.message || "AI服务暂时不可用，请稍后再试";
      }
      currentAiMessageId = null;
      common_vendor.index.showToast({
        title: data.message || "AI服务暂时不可用",
        icon: "none",
        duration: 2e3
      });
      common_vendor.nextTick$1(() => {
        scrollToBottom();
      });
    };
    const registerSocket = () => {
      const startHandler = (data) => handleAiConsultStart(data);
      const chunkHandler = (data) => handleAiConsultChunk(data);
      const completeHandler = (data) => handleAiConsultComplete(data);
      const errorHandler = (data) => handleAiConsultError(data);
      utils_messageSocket.messageSocket.on("AI_CONSULT_START", startHandler);
      utils_messageSocket.messageSocket.on("AI_CONSULT_CHUNK", chunkHandler);
      utils_messageSocket.messageSocket.on("AI_CONSULT_COMPLETE", completeHandler);
      utils_messageSocket.messageSocket.on("AI_CONSULT_ERROR", errorHandler);
      socketListeners.push(
        ["AI_CONSULT_START", startHandler],
        ["AI_CONSULT_CHUNK", chunkHandler],
        ["AI_CONSULT_COMPLETE", completeHandler],
        ["AI_CONSULT_ERROR", errorHandler]
      );
      logAiConsult("Socket注册", "已注册AI咨询相关监听");
    };
    const cleanupSocket = () => {
      socketListeners.forEach(([type, handler]) => {
        utils_messageSocket.messageSocket.off(type, handler);
      });
      socketListeners.length = 0;
      logAiConsult("Socket注销", "已清除AI咨询相关监听");
    };
    const scrollToBottom = () => {
      scrollTop.value = Date.now();
    };
    common_vendor.onMounted(() => {
      utils_messageSocket.messageSocket.connect();
      registerSocket();
    });
    common_vendor.onUnmounted(() => {
      cleanupSocket();
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: messages.value.length === 0
      }, messages.value.length === 0 ? {} : {}, {
        b: common_vendor.f(messages.value, (message, k0, i0) => {
          return {
            a: message.id,
            b: "a78e275c-0-" + i0,
            c: common_vendor.p({
              message,
              ["is-self"]: message.from === "user",
              avatar: message.from === "user" ? userAvatar.value : aiAvatar.value
            })
          };
        }),
        c: aiThinking.value
      }, aiThinking.value ? {} : {}, {
        d: scrollTop.value,
        e: common_vendor.o(sendMessage),
        f: inputText.value,
        g: common_vendor.o(($event) => inputText.value = $event.detail.value),
        h: common_vendor.o(sendMessage),
        i: !inputText.value.trim() || aiThinking.value
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-a78e275c"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/ai-consult/index.js.map
