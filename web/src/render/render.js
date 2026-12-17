import { marked } from "marked";
import markedKatex from "marked-katex-extension";
import "katex/dist/katex.min.css";
import "./render.css";
import { TetrisDecoder } from "./tetris/decoder.js";
import { TetrisRenderer } from "./tetris/render.js";

function mathDelimiter(level, pattern, displayMode) {
	return {
		name: level + (displayMode ? "BracketMath" : "ParenMath"),
		level,
		start: level === "block" ? src => src.search(/\n {0,3}\\\[/) : undefined,
		tokenizer(src) {
			const match = pattern.exec(src);
			if (!match) return;

			return {
				type: level + "Katex",
				raw: match[0],
				text: match[1].trim(),
				displayMode,
			};
		},
	};
}

marked.use(
	markedKatex({
		throwOnError: false,
		nonStandard: true,
	}),
	{
		extensions: [
			mathDelimiter("inline", /^\\\(((?:\\.|[^\\\n])+?)\\\)/, false),
			mathDelimiter("inline", /^\\\[((?:\\.|[^\\\n])+?)\\\]/, true),
			mathDelimiter("block", /^ {0,3}\\\[((?:\\[\s\S]|[^\\])+?)\\\][ \t]*(?:\n|$)/, true),
		],
	}
);


export function renderMarkdown(markdown) {
	return marked.parse(markdown);
}

export function renderTetris(root) {
	root.querySelectorAll("code.language-tetris")
		.forEach(code => {
			const str = code.textContent.trim();
			const grid = TetrisDecoder.decode(str);
			const canvas = document.createElement("canvas");
			code.parentElement.replaceWith(canvas);
			TetrisRenderer.render(canvas, grid, true);
		});

	root.querySelectorAll("code.language-tetrispc")
		.forEach(code => {
			const str = code.textContent.trim();
			const grid = TetrisDecoder.decode(str);
			const canvas = document.createElement("canvas");
			code.parentElement.replaceWith(canvas);
			TetrisRenderer.render(canvas, grid, false);
		});
}
