export async function submitAuthForm(url, credentials, errorMessage) {
	errorMessage.classList.add("d-none");

	const csrfToken = document.querySelector('meta[name="_csrf"]').content;
	const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;
	let result;
	try {
		const response = await fetch(url, {
			method: "POST",
			headers: {
				"Content-Type": "application/json",
				[csrfHeader]: csrfToken,
			},
			body: JSON.stringify(credentials),
		});
		result = await response.json();
	}
	catch {
		// The response may be unavailable or contain a non-JSON error page.
	}

	if (result?.success === true) {
		return true;
	}

	errorMessage.textContent = result?.message || errorMessage.dataset.fallback;
	errorMessage.classList.remove("d-none");
	return false;
}
