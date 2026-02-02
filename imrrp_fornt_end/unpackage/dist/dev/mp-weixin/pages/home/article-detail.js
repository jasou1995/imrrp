"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_common = require("../../utils/common.js");
const utils_api = require("../../utils/api.js");
const utils_markdown = require("../../utils/markdown.js");
const _sfc_main = {
  __name: "article-detail",
  setup(__props) {
    const articleId = common_vendor.ref("");
    const article = common_vendor.ref(null);
    const loading = common_vendor.ref(false);
    const isCollected = common_vendor.ref(false);
    common_vendor.onLoad((options) => {
      articleId.value = options.id;
      loadArticleDetail();
    });
    const loadArticleDetail = async () => {
      if (!articleId.value)
        return;
      loading.value = true;
      try {
        const res = await utils_api.communityApi.getArticleDetail(articleId.value);
        if (res.data) {
          article.value = {
            ...res.data,
            publishTime: res.data.publishTime || res.data.createdAt,
            contentHtml: utils_markdown.markdownToHtml(res.data.contentMd || "")
          };
        }
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/home/article-detail.vue:59", "加载文章详情失败:", err);
        common_vendor.index.showToast({
          title: err.message || "加载失败",
          icon: "none"
        });
      } finally {
        loading.value = false;
      }
    };
    const handleCollect = async () => {
      try {
        isCollected.value = !isCollected.value;
        common_vendor.index.showToast({
          title: isCollected.value ? "收藏成功" : "取消收藏",
          icon: "success"
        });
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/home/article-detail.vue:78", "收藏失败:", err);
      }
    };
    const handleShare = () => {
      common_vendor.index.share({
        provider: "weixin",
        scene: "WXSceneSession",
        type: 0,
        href: "",
        title: article.value.title,
        summary: "",
        imageUrl: "",
        success: () => {
          common_vendor.index.showToast({
            title: "分享成功",
            icon: "success"
          });
        },
        fail: (err) => {
          common_vendor.index.__f__("error", "at pages/home/article-detail.vue:99", "分享失败:", err);
        }
      });
    };
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: loading.value
      }, loading.value ? {} : article.value ? {
        c: common_vendor.t(article.value.title),
        d: common_vendor.t(article.value.author || "平台小编"),
        e: common_vendor.t(common_vendor.unref(utils_common.formatDate)(article.value.publishTime)),
        f: article.value.contentHtml,
        g: common_vendor.t(isCollected.value ? "已收藏" : "收藏"),
        h: isCollected.value ? 1 : "",
        i: common_vendor.o(handleCollect),
        j: common_vendor.o(handleShare)
      } : {}, {
        b: article.value
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-489253bb"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/home/article-detail.js.map
