const page = document.querySelector('[data-article-page]');

if (page) {
	let pendingRequest;
	let displayedUrl = location.pathname + location.search;

	async function loadPage(url, addHistoryEntry) {
		pendingRequest?.abort();
		const pageUrl = url.pathname + url.search;

		if (pageUrl === displayedUrl) {
			pendingRequest = undefined;
			return;
		}

		const request = new AbortController();
		pendingRequest = request;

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
			if (addHistoryEntry) page.focus();
		} catch {
			if (request.signal.aborted) return;
			if (addHistoryEntry) {
				location.assign(url);
			} else {
				location.reload();
			}
		} finally {
			if (pendingRequest === request) {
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
