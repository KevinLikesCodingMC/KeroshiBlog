import { renderMarkdown, renderTetris } from "../render/render.js";

const output = document.getElementById("articleContent");
if (output) {
	const content = document.getElementById("contentInput").value;
	output.innerHTML = renderMarkdown(content);
	renderTetris(output);

	const blocks = output.querySelectorAll("pre > code");
	if (blocks.length) {
		import("../render/highlight.js").then(({ highlightCode }) => highlightCode(blocks));
	}
}
