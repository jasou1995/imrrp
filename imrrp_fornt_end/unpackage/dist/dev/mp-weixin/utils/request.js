"use strict";
const common_vendor = require("../common/vendor.js");
const BASE_URL = "http://localhost:8080/api";
const requestInterceptor = (config) => {
  const token = common_vendor.index.getStorageSync("token");
  if (token) {
    config.header = config.header || {};
    config.header["Authorization"] = "Bearer " + token;
  }
  config.header = {
    "Content-Type": "application/json",
    ...config.header
  };
  return config;
};
const responseInterceptor = (response) => {
  const { statusCode, data } = response;
  if (statusCode === 200) {
    if (data.code === 200 || data.success) {
      return Promise.resolve(data);
    } else if (data.code === 401) {
      common_vendor.index.removeStorageSync("token");
      common_vendor.index.removeStorageSync("userInfo");
      common_vendor.index.reLaunch({
        url: "/pages/login/index"
      });
      return Promise.reject(new Error("登录已过期，请重新登录"));
    } else {
      common_vendor.index.showToast({
        title: data.message || "请求失败",
        icon: "none"
      });
      return Promise.reject(new Error(data.message || "请求失败"));
    }
  } else if (statusCode === 401) {
    common_vendor.index.removeStorageSync("token");
    common_vendor.index.removeStorageSync("userInfo");
    common_vendor.index.reLaunch({
      url: "/pages/login/index"
    });
    return Promise.reject(new Error("未授权，请重新登录"));
  } else {
    common_vendor.index.showToast({
      title: "网络错误，请稍后重试",
      icon: "none"
    });
    return Promise.reject(new Error("网络错误"));
  }
};
const request = (options) => {
  return new Promise((resolve, reject) => {
    const config = requestInterceptor({
      url: options.url.startsWith("http") ? options.url : BASE_URL + options.url,
      method: options.method || "GET",
      data: options.data || {},
      header: options.header || {},
      timeout: options.timeout || 1e4
    });
    if (options.loading !== false) {
      common_vendor.index.showLoading({
        title: options.loadingText || "加载中...",
        mask: true
      });
    }
    common_vendor.index.request({
      ...config,
      success: (res) => {
        responseInterceptor(res).then((data) => {
          common_vendor.index.hideLoading();
          resolve(data);
        }).catch((err) => {
          common_vendor.index.hideLoading();
          reject(err);
        });
      },
      fail: (err) => {
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({
          title: "网络连接失败",
          icon: "none"
        });
        reject(err);
      }
    });
  });
};
const request$1 = {
  // GET请求
  get(url, data = {}, options = {}) {
    const filteredData = {};
    for (const key in data) {
      const value = data[key];
      if (value !== void 0 && value !== null && value !== "") {
        filteredData[key] = value;
      }
    }
    return request({
      url,
      method: "GET",
      data: filteredData,
      ...options
    });
  },
  // POST请求
  post(url, data = {}, options = {}) {
    return request({
      url,
      method: "POST",
      data,
      ...options
    });
  },
  // PUT请求
  put(url, data = {}, options = {}) {
    return request({
      url,
      method: "PUT",
      data,
      ...options
    });
  },
  // DELETE请求
  delete(url, data = {}, options = {}) {
    return request({
      url,
      method: "DELETE",
      data,
      ...options
    });
  },
  // 文件上传
  upload(url, filePath, options = {}) {
    return new Promise((resolve, reject) => {
      const token = common_vendor.index.getStorageSync("token");
      const header = {
        "Authorization": token ? "Bearer " + token : "",
        ...options.header
      };
      common_vendor.index.showLoading({
        title: "上传中...",
        mask: true
      });
      common_vendor.index.uploadFile({
        url: url.startsWith("http") ? url : BASE_URL + url,
        filePath,
        name: options.name || "file",
        formData: options.formData || {},
        header,
        success: (res) => {
          common_vendor.index.hideLoading();
          try {
            const data = JSON.parse(res.data);
            if (data.code === 200 || data.success) {
              resolve(data);
            } else {
              common_vendor.index.showToast({
                title: data.message || "上传失败",
                icon: "none"
              });
              reject(new Error(data.message || "上传失败"));
            }
          } catch (e) {
            reject(new Error("上传响应解析失败"));
          }
        },
        fail: (err) => {
          common_vendor.index.hideLoading();
          common_vendor.index.showToast({
            title: "上传失败",
            icon: "none"
          });
          reject(err);
        }
      });
    });
  }
};
exports.request = request$1;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/request.js.map
