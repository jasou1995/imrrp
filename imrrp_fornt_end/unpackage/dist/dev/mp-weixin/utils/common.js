"use strict";
const common_vendor = require("../common/vendor.js");
function formatDate(date, format = "YYYY-MM-DD HH:mm:ss") {
  if (!date)
    return "";
  const d = new Date(date);
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  const hour = String(d.getHours()).padStart(2, "0");
  const minute = String(d.getMinutes()).padStart(2, "0");
  const second = String(d.getSeconds()).padStart(2, "0");
  return format.replace("YYYY", year).replace("MM", month).replace("DD", day).replace("HH", hour).replace("mm", minute).replace("ss", second);
}
function formatRelativeTime(date) {
  if (!date)
    return "";
  const now = /* @__PURE__ */ new Date();
  const target = new Date(date);
  const diff = now - target;
  const minute = 60 * 1e3;
  const hour = 60 * minute;
  const day = 24 * hour;
  if (diff < minute) {
    return "刚刚";
  } else if (diff < hour) {
    return Math.floor(diff / minute) + "分钟前";
  } else if (diff < day) {
    return Math.floor(diff / hour) + "小时前";
  } else if (diff < 7 * day) {
    return Math.floor(diff / day) + "天前";
  } else {
    return formatDate(date, "YYYY-MM-DD");
  }
}
function compressImage(filePath, quality = 80) {
  return new Promise((resolve, reject) => {
    common_vendor.index.compressImage({
      src: filePath,
      quality,
      success: (res) => {
        resolve(res.tempFilePath);
      },
      fail: (err) => {
        reject(err);
      }
    });
  });
}
function chooseImage(count = 1, compress = true) {
  return new Promise((resolve, reject) => {
    common_vendor.index.chooseImage({
      count,
      sizeType: ["compressed"],
      sourceType: ["album", "camera"],
      success: async (res) => {
        try {
          if (compress) {
            const compressedFiles = await Promise.all(
              res.tempFilePaths.map((path) => compressImage(path))
            );
            resolve(compressedFiles);
          } else {
            resolve(res.tempFilePaths);
          }
        } catch (err) {
          reject(err);
        }
      },
      fail: (err) => {
        reject(err);
      }
    });
  });
}
function getDefaultAvatar(userType) {
  if (userType === "doctor") {
    return "/static/doctor-default-avatar.png";
  }
  return "/static/user-default-avatar.png";
}
exports.chooseImage = chooseImage;
exports.formatDate = formatDate;
exports.formatRelativeTime = formatRelativeTime;
exports.getDefaultAvatar = getDefaultAvatar;
//# sourceMappingURL=../../.sourcemap/mp-weixin/utils/common.js.map
