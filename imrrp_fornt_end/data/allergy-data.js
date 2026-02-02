/**
 * 常见过敏源数据
 */
export const allergyData = [
	// 食物类
	{
		category: '食物',
		items: [
			'牛奶',
			'鸡蛋',
			'花生',
			'大豆',
			'小麦',
			'鱼类',
			'虾',
			'蟹',
			'贝类',
			'坚果（核桃、杏仁等）',
			'芒果',
			'菠萝',
			'草莓',
			'桃子',
			'猕猴桃',
			'海鲜',
			'牛肉',
			'羊肉',
			'猪肉',
			'鸡肉'
		]
	},
	// 药物类
	{
		category: '药物',
		items: [
			'青霉素',
			'头孢类抗生素',
			'阿司匹林',
			'布洛芬',
			'对乙酰氨基酚',
			'磺胺类药物',
			'链霉素',
			'四环素',
			'红霉素',
			'氯霉素',
			'胰岛素',
			'疫苗',
			'麻醉药',
			'造影剂',
			'抗癫痫药'
		]
	},
	// 环境类
	{
		category: '环境',
		items: [
			'花粉',
			'尘螨',
			'霉菌',
			'动物毛发',
			'蟑螂',
			'烟雾',
			'化学物质',
			'香水',
			'清洁剂',
			'油漆',
			'甲醛',
			'PM2.5',
			'冷空气',
			'紫外线'
		]
	},
	// 接触类
	{
		category: '接触',
		items: [
			'金属（镍、铬等）',
			'橡胶',
			'化妆品',
			'染发剂',
			'洗涤剂',
			'护肤品',
			'防晒霜',
			'胶带',
			'乳胶',
			'某些植物'
		]
	},
	// 其他
	{
		category: '其他',
		items: [
			'蜂毒',
			'蚊虫叮咬',
			'其他（请说明）'
		]
	}
]

/**
 * 获取所有过敏源列表（扁平化）
 */
export function getAllAllergies() {
	return allergyData.flatMap(category => category.items)
}

/**
 * 按分类获取过敏源
 */
export function getAllergiesByCategory(category) {
	const found = allergyData.find(item => item.category === category)
	return found ? found.items : []
}

