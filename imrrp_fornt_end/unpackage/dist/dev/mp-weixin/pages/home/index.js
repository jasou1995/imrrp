"use strict";
const common_vendor = require("../../common/vendor.js");
const utils_common = require("../../utils/common.js");
const utils_api = require("../../utils/api.js");
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const store = common_vendor.useStore();
    const isLoggedIn = common_vendor.computed(() => store.getters.isLoggedIn);
    common_vendor.ref("");
    const banners = common_vendor.ref([
      { id: 1, image: "/static/banner1.png", link: "" },
      { id: 2, image: "/static/banner2.png", link: "" },
      { id: 3, image: "/static/banner3.png", link: "" }
    ]);
    const articles = common_vendor.ref([]);
    const loading = common_vendor.ref(false);
    const page = common_vendor.ref(1);
    const pageSize = common_vendor.ref(10);
    const hasMore = common_vendor.ref(true);
    const totalCount = common_vendor.ref(0);
    const loadArticles = async (reset = false) => {
      if (loading.value || !hasMore.value && !reset)
        return;
      if (reset) {
        page.value = 1;
        hasMore.value = true;
        articles.value = [];
        totalCount.value = 0;
      }
      loading.value = true;
      const currentPage = page.value;
      try {
        const res = await utils_api.communityApi.getArticles({
          page: currentPage,
          size: pageSize.value
        });
        const pageData = res.data || {};
        const records = (pageData.records || []).map((item) => ({
          ...item,
          publishTime: item.publishTime || item.createdAt
        }));
        if (reset) {
          articles.value = records;
        } else {
          articles.value = [...articles.value, ...records];
        }
        totalCount.value = pageData.total || articles.value.length;
        const loaded = articles.value.length;
        hasMore.value = loaded < totalCount.value;
        page.value = hasMore.value ? currentPage + 1 : currentPage;
      } catch (err) {
        common_vendor.index.__f__("error", "at pages/home/index.vue:112", "加载文章失败:", err);
        common_vendor.index.showToast({
          title: err.message || "加载失败",
          icon: "none"
        });
      } finally {
        loading.value = false;
        common_vendor.index.stopPullDownRefresh();
      }
    };
    const handleBannerClick = (item) => {
      if (item.link) {
        common_vendor.index.navigateTo({
          url: item.link
        });
      }
    };
    const navigateToAI = () => {
      common_vendor.index.navigateTo({
        url: "/pages/ai-consult/index"
      });
    };
    const navigateToHealthRecord = () => {
      common_vendor.index.navigateTo({
        url: "/pages/profile/health-record"
      });
    };
    const navigateToAppointment = () => {
      common_vendor.index.switchTab({
        url: "/pages/appointment/index"
      });
    };
    const navigateToArticleDetail = (id) => {
      common_vendor.index.navigateTo({
        url: `/pages/home/article-detail?id=${id}`
      });
    };
    common_vendor.onPullDownRefresh(() => {
      hasMore.value = true;
      loadArticles(true);
    });
    common_vendor.onReachBottom(() => {
      if (hasMore.value) {
        loadArticles();
      }
    });
    const checkLoginStatus = () => {
      if (!isLoggedIn.value) {
        common_vendor.index.reLaunch({
          url: "/pages/login/index"
        });
        return false;
      }
      return true;
    };
    common_vendor.onShow(() => {
      if (!checkLoginStatus()) {
        return;
      }
    });
    common_vendor.onMounted(() => {
      if (!checkLoginStatus()) {
        return;
      }
      loadArticles(true);
    });
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.f(banners.value, (item, index, i0) => {
          return {
            a: item.image,
            b: common_vendor.o(($event) => handleBannerClick(item), index),
            c: index
          };
        }),
        b: common_vendor.o(navigateToAI),
        c: common_vendor.o(navigateToHealthRecord),
        d: common_vendor.o(navigateToAppointment),
        e: loading.value
      }, loading.value ? {} : articles.value.length === 0 ? {} : {
        g: common_vendor.f(articles.value, (article, k0, i0) => {
          return {
            a: article.coverImage || "/static/banner1.png",
            b: common_vendor.t(article.title),
            c: common_vendor.t(common_vendor.unref(utils_common.formatRelativeTime)(article.publishTime)),
            d: common_vendor.t(article.viewCount || 0),
            e: article.id,
            f: common_vendor.o(($event) => navigateToArticleDetail(article.id), article.id)
          };
        })
      }, {
        f: articles.value.length === 0
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-4978fed5"]]);
wx.createPage(MiniProgramPage);
//# sourceMappingURL=../../../.sourcemap/mp-weixin/pages/home/index.js.map
