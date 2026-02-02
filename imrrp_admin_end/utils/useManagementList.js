import { ref, computed } from 'vue'
// 分页控制器
export const useManagementList = (options = {}) => {
	const pagination = ref({
		page: 1,
		size: Number(options.pageSize) > 0 ? Number(options.pageSize) : 10,
		total: 0
	})

	const loading = ref(false)

	const totalPages = computed(() => {
		const total = Number(pagination.value.total) || 0
		const size = Number(pagination.value.size) || 10
		const pages = Math.ceil(total / size)
		return pages > 0 ? pages : 1
	})

	const pageItems = computed(() => {
		const pages = totalPages.value
		const current = pagination.value.page
		const items = []

		const addPage = (page) => {
			items.push({
				type: 'page',
				value: page
			})
		}

		const addEllipsis = (id) => {
			items.push({
				type: 'ellipsis',
				value: id
			})
		}

		if (pages <= 7) {
			for (let i = 1; i <= pages; i += 1) {
				addPage(i)
			}
			return items
		}

		const showLeft = current <= 4
		const showRight = current >= pages - 3

		addPage(1)
		if (showLeft) {
			for (let i = 2; i <= 5; i += 1) {
				addPage(i)
			}
			addEllipsis('right')
			addPage(pages)
			return items
		}

		if (showRight) {
			addEllipsis('left')
			for (let i = pages - 4; i < pages; i += 1) {
				addPage(i)
			}
			addPage(pages)
			return items
		}

		addEllipsis('left')
		for (let i = current - 1; i <= current + 1; i += 1) {
			addPage(i)
		}
		addEllipsis('right')
		addPage(pages)

		return items
	})

	const setTotal = (total) => {
		pagination.value.total = Number(total) || 0
	}

	const withLoading = async (task) => {
		if (typeof task !== 'function') return
		loading.value = true
		try {
			return await task()
		} finally {
			loading.value = false
		}
	}

	const goToFirstPage = (fetcher) => {
		pagination.value.page = 1
		if (typeof fetcher === 'function') {
			fetcher()
		}
	}

	const goToPage = (page, fetcher) => {
		const target = Number(page)
		if (
			Number.isNaN(target) ||
			target < 1 ||
			target > totalPages.value ||
			target === pagination.value.page
		) {
			return
		}
		pagination.value.page = target
		if (typeof fetcher === 'function') {
			fetcher()
		}
	}

	return {
		loading,
		pagination,
		totalPages,
		pageItems,
		setTotal,
		withLoading,
		goToFirstPage,
		goToPage
	}
}

