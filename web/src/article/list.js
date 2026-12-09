const page = document.querySelector('[data-article-page]');
const status = document.querySelector('[data-article-page-status]');

if (page && status) {
	let pendingRequest;
	let displayedUrl = location.pathname + location.search;

	async function loadPage(url, addHistoryEntry) {
		pendingRequest?.abort();
		const request = new AbortController();
		pendingRequest = request;
		const pageUrl = url.pathname + url.search;

		if (pageUrl === displayedUrl) {
			page.removeAttribute('aria-busy');
			status.textContent = '';
			pendingRequest = undefined;
			return;
		}

		page.setAttribute('aria-busy', 'true');
		status.textContent = status.dataset.loading;

		try {
			const response = await fetch(url, {
				headers: { 'X-Article-List-Fragment': 'true' },
				signal: request.signal,
			});
			if (!response.ok) throw new Error(`HTTP ${response.status}`);

			const html = new DOMParser().parseFromString(await response.text(), 'text/html');
			const nextPage = html.body.querySelector(':scope > [data-article-page]');
			if (request.signal.aborted) return;
			if (!nextPage) throw new Error('Missing article page');

			if (addHistoryEntry) history.pushState(null, '', url);
			page.replaceChildren(...nextPage.childNodes);
			displayedUrl = pageUrl;
			status.textContent = '';
			if (addHistoryEntry) page.focus();
		} catch {
			if (request.signal.aborted) return;
			if (addHistoryEntry) {
				status.textContent = status.dataset.error;
			} else {
				location.reload();
			}
		} finally {
			if (pendingRequest === request) {
				page.removeAttribute('aria-busy');
				pendingRequest = undefined;
			}
		}
	}

	page.addEventListener('click', (event) => {
		const link = event.target.closest('a[data-article-page-link]');
		if (!link || event.defaultPrevented || event.button !== 0 ||
			event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;

		event.preventDefault();
		void loadPage(new URL(link.href), true);
	});

	window.addEventListener('popstate', () => {
		void loadPage(new URL(location.href), false);
	});
}
