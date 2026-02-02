"use strict";
const common_vendor = require("../common/vendor.js");
const WS_BASE_URL = "ws://localhost:8080/ws/message";
const logSocket = (event, detail = "") => {
  common_vendor.index.__f__("log", "at utils/message-socket.js:9", `【${event}】${detail}`);
};
class MessageSocket {
  constructor() {
    this.socketTask = null;
    this.listeners = {};
    this.heartbeatTimer = null;
    this.reconnectTimer = null;
    this.shouldReconnect = true;
  }
  connect(force = false) {
    const token = common_vendor.index.getStorageSync("token");
    if (!token) {
      logSocket("WebSocket跳过连接", "未找到 token，等待登录后再建立连接");
      return;
    }
    if (this.socketTask && !force) {
      logSocket("WebSocket保持连接", "已有连接存在，本次无需重新建立");
      return;
    }
    this.close(false);
    const url = `${WS_BASE_URL}?token=${token}`;
    logSocket("WebSocket开始连接", `目标地址：${url}`);
    this.socketTask = common_vendor.index.connectSocket({
      url,
      success: () => {
        this.shouldReconnect = true;
        logSocket("WebSocket连接请求成功", "等待服务器握手完成");
      },
      fail: () => {
        logSocket("WebSocket连接发起失败", "连接接口调用失败，准备重连");
        this.scheduleReconnect();
      }
    });
    this.socketTask.onOpen(() => {
      logSocket("WebSocket握手完成", "连接已建立，启动心跳");
      this.startHeartbeat();
    });
    this.socketTask.onMessage(({ data }) => {
      try {
        const payload = JSON.parse(data);
        if (payload && payload.type) {
          logSocket("WebSocket收到消息", `type=${payload.type}`);
          this.emit(payload.type, payload.data);
        }
      } catch (err) {
        common_vendor.index.__f__("warn", "at utils/message-socket.js:62", "【WebSocket消息解析失败】", err);
      }
    });
    this.socketTask.onClose(() => {
      logSocket("WebSocket连接关闭", "服务器或客户端主动关闭，准备清理资源");
      this.stopHeartbeat();
      this.socketTask = null;
      if (this.shouldReconnect) {
        this.scheduleReconnect();
      }
    });
    this.socketTask.onError(() => {
      logSocket("WebSocket连接异常", "发生错误，停止心跳并等待重连");
      this.stopHeartbeat();
      this.socketTask = null;
      this.scheduleReconnect();
    });
  }
  close(withoutReconnect = true) {
    logSocket("WebSocket准备断开", withoutReconnect ? "主动断开且不重连" : "主动断开但保留重连权限");
    this.stopHeartbeat();
    if (withoutReconnect) {
      this.shouldReconnect = false;
    }
    if (this.socketTask) {
      this.socketTask.close({});
      this.socketTask = null;
    }
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer);
      this.reconnectTimer = null;
    }
  }
  send(action, data = {}) {
    if (!this.socketTask) {
      logSocket("WebSocket尝试补救连接", "发送前检测到未建立连接，尝试强制重连");
      this.connect(true);
    }
    if (!this.socketTask)
      return;
    const payload = JSON.stringify({
      action,
      ...data
    });
    logSocket("WebSocket发送消息", `action=${action}`);
    this.socketTask.send({
      data: payload
    });
  }
  on(type, handler) {
    if (!this.listeners[type]) {
      this.listeners[type] = /* @__PURE__ */ new Set();
    }
    this.listeners[type].add(handler);
  }
  off(type, handler) {
    if (this.listeners[type]) {
      this.listeners[type].delete(handler);
    }
  }
  emit(type, data) {
    if (this.listeners[type]) {
      this.listeners[type].forEach((handler) => {
        try {
          handler(data);
        } catch (err) {
          common_vendor.index.__f__("warn", "at utils/message-socket.js:134", "【WebSocket监听回调执行失败】", err);
        }
      });
    }
  }
  startHeartbeat() {
    logSocket("WebSocket心跳启动", "开启 25s 定时 PING");
    this.stopHeartbeat();
    this.heartbeatTimer = setInterval(() => {
      this.send("PING", { ts: Date.now() });
    }, 25e3);
  }
  stopHeartbeat() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer);
      this.heartbeatTimer = null;
      logSocket("WebSocket心跳停止", "已清理心跳定时器");
    }
  }
  scheduleReconnect() {
    if (this.reconnectTimer)
      return;
    logSocket("WebSocket进入重连排队", "5 秒后尝试重新连接");
    this.reconnectTimer = setTimeout(() => {
      this.reconnectTimer = null;
      if (this.shouldReconnect) {
        this.connect(true);
      }
    }, 5e3);
  }
}
const messageSocket = new MessageSocket();
exports.messageSocket = messageSocket;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/message-socket.js.map
