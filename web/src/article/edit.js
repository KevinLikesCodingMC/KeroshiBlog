import { EditorView, basicSetup } from "codemirror";
import { EditorState } from "@codemirror/state"

const form = document.getElementById("articleEditForm");
if (form) {

	const nameInput = document.getElementById("nameInput");
	const isHiddenInput = document.getElementById("isHidden");
	const saveButton = document.getElementById("saveArticleButton");
	const saveStatus = document.getElementById("articleSaveStatus");

	function showSaveStatus(message, style = "secondary") {
		saveStatus.classList.remove("text-secondary", "text-success", "text-danger");
		saveStatus.classList.add(`text-${style}`);
		saveStatus.textContent = saveStatus.dataset[message];
	}

	function markUnsaved() {
		const unsaved = updateLeaveWarning();
		if (!saveButton.disabled) {
			showSaveStatus(unsaved ? "unsaved" : "saved", unsaved ? "secondary" : "success");
		}
	}

	nameInput.addEventListener("input", markUnsaved);
	isHiddenInput.addEventListener("change", markUnsaved);
	const trackDocChange = EditorView.updateListener.of((update) => {
		if (update.docChanged) {
			markUnsaved();
		}
	});

	nameInput.addEventListener("keydown", (event) => {
		if (event.key === "Enter") {
			event.preventDefault();
		}
	});

	const title = document.getElementById("titleInput").value;
	const contentInput = document.getElementById("contentInput");
	const originalContent = contentInput.value;
	let normalizedContent = originalContent;

	const titleEditor = new EditorView({
		state: EditorState.create({
			doc: title,
			extensions: [basicSetup, trackDocChange]
		}),
		parent: document.getElementById("titleEditor")
	});

	const contentEditor = document.getElementById("contentEditor");

	function updateContent(markdown, initialNormalize) {
		// Keep the original Markdown when opening an article or undoing all edits.
		if (initialNormalize) {
			normalizedContent = markdown;
			return;
		}
		contentInput.value = markdown === normalizedContent ? originalContent : markdown;
		markUnsaved();
	}

	function useSourceEditor(error) {
		console.error(error);
		contentEditor.hidden = true;
		contentInput.hidden = false;
		contentInput.addEventListener("input", markUnsaved);
	}

	import("../editor/mdxeditor.jsx").then(({ mountMarkdownEditor }) => {
		mountMarkdownEditor(contentEditor, originalContent, updateContent, useSourceEditor);
	}).catch(useSourceEditor);

	function articlePayload() {
		return JSON.stringify({
			id: document.body.dataset.id,
			name: nameInput.value,
			title: titleEditor.state.doc.toString(),
			content: contentInput.value,
			hidden: isHiddenInput.checked
		});
	}

	let savedPayload = articlePayload();

	function confirmLeave(event) {
		event.preventDefault();
		event.returnValue = true;
	}

	function updateLeaveWarning() {
		const unsaved = savedPayload !== articlePayload();
		if (unsaved) {
			window.addEventListener("beforeunload", confirmLeave);
		} else {
			window.removeEventListener("beforeunload", confirmLeave);
		}
		return unsaved;
	}

	form.addEventListener("submit", async (event) => {
		event.preventDefault();
		if (saveButton.disabled) {
			return;
		}

		const body = articlePayload();
		saveButton.disabled = true;
		showSaveStatus("saving");

		try {
			const csrfToken = document.querySelector('meta[name="_csrf"]').content;
			const csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;
			const response = await fetch(form.dataset.saveUrl, {
				method: "POST",
				headers: {
					"Content-Type": "application/json",
					[csrfHeader]: csrfToken,
				},
				body,
			}).catch(() => null);
			const result = await response?.json().catch(() => null);

			if (!response) {
				showSaveStatus("networkError", "danger");
			} else if (response.status === 401 || result?.code === "401 UNAUTHORIZED") {
				showSaveStatus("loginRequired", "danger");
			} else if (response.status === 403 || result?.code === "403 FORBIDDEN") {
				showSaveStatus("forbidden", "danger");
			} else if (result?.code === "ARTICLE_NOT_EXIST") {
				showSaveStatus("missing", "danger");
			} else if (response.ok && result?.success === true) {
				savedPayload = body;
				if (updateLeaveWarning()) {
					showSaveStatus("unsaved");
				} else {
					showSaveStatus("saved", "success");
				}
			} else {
				showSaveStatus("saveError", "danger");
			}
		} catch {
			showSaveStatus("saveError", "danger");
		} finally {
			saveButton.disabled = false;
		}
	});
}
