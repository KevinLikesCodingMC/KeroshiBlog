const inviteManage = document.getElementById("inviteManage");

if (inviteManage) {
	const generateButton = inviteManage.querySelector("#inviteGenerate");
	const list = inviteManage.querySelector("#inviteList");
	const tableBody = inviteManage.querySelector("#inviteTableBody");
	const rowTemplate = inviteManage.querySelector("#inviteRow");
	const listStatus = inviteManage.querySelector("#inviteListStatus");
	const copyStatus = inviteManage.querySelector("#inviteCopyStatus");
	const dateFormat = new Intl.DateTimeFormat(document.documentElement.lang, {
		dateStyle: "medium",
		timeStyle: "short",
		timeZone: "Asia/Shanghai",
	});

	function renderRow(invite) {
		const row = rowTemplate.content.cloneNode(true);
		row.querySelector("code").textContent = invite.code;
		row.querySelector(invite.used ? "[data-unused]" : "[data-used]").remove();
		if (invite.used) {
			row.querySelector("[data-copy-invite]").remove();
		}

		for (const time of row.querySelectorAll("time")) {
			const timestamp = invite[time.dataset.field];
			if (timestamp) {
				time.dateTime = timestamp;
				time.textContent = dateFormat.format(new Date(timestamp));
			}
			else {
				time.replaceWith("—");
			}
		}
		row.querySelector('[data-field="usedBy"]').textContent = invite.usedBy ?? "—";
		return row;
	}

	async function requestInvites(options) {
		const response = await fetch(inviteManage.dataset.apiUrl, { redirect: "error", ...options });
		if (! response.ok) {
			throw new Error();
		}
		const result = await response.json();
		if (! result.success) {
			throw new Error();
		}
		return result.data;
	}

	async function updateInvites(generate = false) {
		generateButton.disabled = true;
		let errorMessage = listStatus.dataset.loadError;
		try {
			if (generate) {
				errorMessage = listStatus.dataset.generateError;
				const csrfToken = document.querySelector('meta[name="_csrf"]').content;
				const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;
				await requestInvites({ method: "POST", headers: { [csrfHeader]: csrfToken } });
				errorMessage = listStatus.dataset.loadError;
			}

			const invites = await requestInvites();
			tableBody.replaceChildren(...invites.map(renderRow));
			list.hidden = ! invites.length;
			listStatus.textContent = invites.length ? "" : listStatus.dataset.empty;
			copyStatus.textContent = "";
		}
		catch {
			listStatus.textContent = errorMessage;
		}
		finally {
			generateButton.disabled = false;
		}
	}

	generateButton.addEventListener("click", () => updateInvites(true));
	inviteManage.addEventListener("click", async (event) => {
		const button = event.target.closest("[data-copy-invite]");
		if (! button) {
			return;
		}

		const code = button.closest("tr").querySelector("code");
		try {
			await navigator.clipboard.writeText(code.textContent);
			copyStatus.textContent = "";
		}
		catch {
			const range = document.createRange();
			range.selectNodeContents(code);
			const selection = window.getSelection();
			selection.removeAllRanges();
			selection.addRange(range);
			copyStatus.textContent = copyStatus.dataset.copyFailed;
		}
	});
	updateInvites();
}
