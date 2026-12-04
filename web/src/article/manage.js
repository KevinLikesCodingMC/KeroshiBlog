const articleManage = document.getElementById('articleManage');

if (articleManage) {
	const newBtn = articleManage.querySelector('#newBtn');
	const refreshBtn = articleManage.querySelector('#refreshBtn');
	const visibility = articleManage.querySelector('#articleVisibility');
	const list = articleManage.querySelector('#articleList');
	const status = articleManage.querySelector('#articleListStatus');
	const tbody = articleManage.querySelector('#articleTableBody');
	const rowTemplate = articleManage.querySelector('#articleRow');
	const dateFormat = new Intl.DateTimeFormat(document.documentElement.lang, {
		dateStyle: 'medium',
		timeStyle: 'short',
	});
	let articles = [];
	let feedback = status.dataset.loading;

	function showStatus(message) {
		status.textContent = message;
		status.hidden = !message;
	}

	function renderArticleList() {
		const matches = articles.filter(article =>
			!visibility.value || visibility.value === (article.hidden ? 'hidden' : 'public')
		);

		const rows = matches.map(article => {
			const row = rowTemplate.content.cloneNode(true);
			const title = row.querySelector('[data-field="title"]');
			if (article.title?.trim()) {
				title.innerHTML = article.title;
			} else {
				title.textContent = article.name;
			}
			row.querySelector('[data-field="name"]').textContent = article.name;
			row.querySelector('[data-field="author"]').textContent = article.authorName;

			const label = row.querySelector('[data-field="visibility"]');
			const option = visibility.querySelector(article.hidden ? '[value="hidden"]' : '[value="public"]');
			label.textContent = option.textContent;
			label.classList.add(article.hidden ? 'text-body-secondary' : 'article-visibility-public');

			const time = row.querySelector('time');
			const timestamp = article.updateTime || article.createTime;
			time.dateTime = timestamp;
			time.textContent = dateFormat.format(new Date(timestamp));

			for (const link of row.querySelectorAll('[data-action]')) {
				link.href = `/article/${link.dataset.action}/${article.id}`;
				link.setAttribute('aria-label', `${link.textContent} — ${title.textContent.trim() || article.name}`);
			}
			return row;
		});
		tbody.replaceChildren(...rows);
		list.hidden = !matches.length;
		const emptyMessage = articles.length ? status.dataset.noMatches : status.dataset.empty;
		showStatus(feedback || (matches.length ? '' : emptyMessage));
	}

	async function runArticleAction(create = false) {
		newBtn.disabled = true;
		refreshBtn.disabled = true;
		feedback = status.dataset.loading;
		showStatus(feedback);
		let errorMessage = create ? status.dataset.createError : status.dataset.loadError;

		try {
			if (create) {
				const csrfToken = document.querySelector('meta[name="_csrf"]').content;
				const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;
				const response = await fetch('/api/article/new', {
					method: 'POST',
					headers: { [csrfHeader]: csrfToken },
				});
				if (!response.ok || !(await response.json()).success) {
					throw new Error();
				}
				visibility.value = '';
			}
			errorMessage = status.dataset.loadError;
			const response = await fetch(articleManage.dataset.listUrl, {
				headers: { Accept: 'application/json' },
			});
			if (!response.ok) throw new Error();
			const result = await response.json();
			if (!result.success) throw new Error();
			articles = result.data.sort((a, b) =>
				Date.parse(b.updateTime || b.createTime) - Date.parse(a.updateTime || a.createTime)
				|| b.id - a.id
			);
			feedback = '';
		} catch {
			feedback = errorMessage;
		} finally {
			newBtn.disabled = false;
			refreshBtn.disabled = false;
			renderArticleList();
		}
	}

	visibility.addEventListener('change', renderArticleList);
	refreshBtn.addEventListener('click', () => runArticleAction());
	newBtn.addEventListener('click', () => runArticleAction(true));
	runArticleAction();
}
