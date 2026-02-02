"use strict";
const medicineData = [
  // 抗生素类
  {
    category: "抗生素",
    items: [
      { name: "阿莫西林", unit: "胶囊/片" },
      { name: "头孢克肟", unit: "胶囊/片" },
      { name: "头孢拉定", unit: "胶囊/片" },
      { name: "头孢氨苄", unit: "胶囊/片" },
      { name: "阿奇霉素", unit: "片/胶囊" },
      { name: "罗红霉素", unit: "片/胶囊" },
      { name: "左氧氟沙星", unit: "片" },
      { name: "诺氟沙星", unit: "胶囊" },
      { name: "环丙沙星", unit: "片" },
      { name: "青霉素V钾", unit: "片" }
    ]
  },
  // 解热镇痛类
  {
    category: "解热镇痛",
    items: [
      { name: "布洛芬", unit: "片/胶囊" },
      { name: "对乙酰氨基酚", unit: "片" },
      { name: "阿司匹林", unit: "片" },
      { name: "双氯芬酸钠", unit: "片" },
      { name: "吲哚美辛", unit: "片/胶囊" },
      { name: "萘普生", unit: "片" },
      { name: "塞来昔布", unit: "胶囊" },
      { name: "美洛昔康", unit: "片" }
    ]
  },
  // 感冒药类
  {
    category: "感冒药",
    items: [
      { name: "复方氨酚烷胺", unit: "片/胶囊" },
      { name: "氨咖黄敏", unit: "片" },
      { name: "酚麻美敏", unit: "片" },
      { name: "维C银翘片", unit: "片" },
      { name: "板蓝根颗粒", unit: "袋" },
      { name: "感冒清热颗粒", unit: "袋" },
      { name: "连花清瘟胶囊", unit: "胶囊" },
      { name: "双黄连口服液", unit: "支" }
    ]
  },
  // 止咳化痰类
  {
    category: "止咳化痰",
    items: [
      { name: "右美沙芬", unit: "片" },
      { name: "氨溴索", unit: "片/口服液" },
      { name: "乙酰半胱氨酸", unit: "片/颗粒" },
      { name: "愈创甘油醚", unit: "片" },
      { name: "复方甘草片", unit: "片" },
      { name: "川贝枇杷膏", unit: "瓶" },
      { name: "急支糖浆", unit: "瓶" },
      { name: "咳特灵", unit: "片/胶囊" }
    ]
  },
  // 消化系统类
  {
    category: "消化系统",
    items: [
      { name: "奥美拉唑", unit: "胶囊" },
      { name: "雷尼替丁", unit: "片/胶囊" },
      { name: "多潘立酮", unit: "片" },
      { name: "莫沙必利", unit: "片" },
      { name: "铝碳酸镁", unit: "片" },
      { name: "蒙脱石散", unit: "袋" },
      { name: "双歧杆菌", unit: "胶囊" },
      { name: "乳酶生", unit: "片" },
      { name: "健胃消食片", unit: "片" }
    ]
  },
  // 心血管类
  {
    category: "心血管",
    items: [
      { name: "硝苯地平", unit: "片" },
      { name: "氨氯地平", unit: "片" },
      { name: "美托洛尔", unit: "片" },
      { name: "卡托普利", unit: "片" },
      { name: "依那普利", unit: "片" },
      { name: "阿司匹林肠溶片", unit: "片" },
      { name: "氯吡格雷", unit: "片" },
      { name: "阿托伐他汀", unit: "片" }
    ]
  },
  // 抗过敏类
  {
    category: "抗过敏",
    items: [
      { name: "氯雷他定", unit: "片" },
      { name: "西替利嗪", unit: "片" },
      { name: "扑尔敏", unit: "片" },
      { name: "赛庚啶", unit: "片" },
      { name: "依巴斯汀", unit: "片" },
      { name: "地氯雷他定", unit: "片" }
    ]
  },
  // 维生素类
  {
    category: "维生素",
    items: [
      { name: "维生素C", unit: "片" },
      { name: "维生素B1", unit: "片" },
      { name: "维生素B2", unit: "片" },
      { name: "维生素B6", unit: "片" },
      { name: "维生素E", unit: "胶囊" },
      { name: "复合维生素", unit: "片" },
      { name: "钙片", unit: "片" },
      { name: "叶酸", unit: "片" }
    ]
  },
  // 外用药类
  {
    category: "外用药",
    items: [
      { name: "红霉素软膏", unit: "支" },
      { name: "莫匹罗星软膏", unit: "支" },
      { name: "碘伏", unit: "瓶" },
      { name: "酒精", unit: "瓶" },
      { name: "创可贴", unit: "片" },
      { name: "云南白药", unit: "瓶" },
      { name: "风油精", unit: "瓶" },
      { name: "红花油", unit: "瓶" }
    ]
  },
  // 其他
  {
    category: "其他",
    items: [
      { name: "其他（请说明）", unit: "" }
    ]
  }
];
exports.medicineData = medicineData;
//# sourceMappingURL=../../.sourcemap/mp-weixin/data/medicine-data.js.map
