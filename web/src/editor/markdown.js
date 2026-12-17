import { mdxJsxFromMarkdown } from "mdast-util-mdx-jsx";
import { math } from "micromark-extension-math";

// Let MDXEditor keep its HTML handling, including the normal JSX closing-tag checks.
const jsx = mdxJsxFromMarkdown();
function closeTag(token) {
	if (/^<br\s*>$/i.test(this.sliceSerialize(token))) {
		this.data.mdxJsxTag.name = "br";
		this.data.mdxJsxTag.selfClosing = true;
	}
	jsx.exit[token.type].call(this, token);
}

// Keep the delimiters and TeX editable as plain text.
function tokenizeTeX(effects, ok, nok) {
	let closing;
	let escaped = false;
	return function start(code) {
		effects.enter("data");
		effects.consume(code);
		return open;
	};

	function open(code) {
		const delimiter = String.fromCharCode(code);
		if (delimiter !== "(" && delimiter !== "[") return nok(code);
		closing = delimiter === "(" ? ")" : "]";
		effects.consume(code);
		return body;
	}

	function body(code) {
		// micromark uses -3, -4 and -5 for CRLF, LF and CR.
		const newline = code < -2;
		if (code === null || (closing === ")" && newline)) return nok(code);
		const char = String.fromCharCode(code);
		if (newline) {
			effects.exit("data");
			effects.enter("lineEnding");
		}
		effects.consume(code);
		if (newline) {
			effects.exit("lineEnding");
			effects.enter("data");
		}
		if (escaped && char === closing) {
			effects.exit("data");
			return ok;
		}
		escaped = !escaped && char === "\\";
		return body;
	}
}

export const mathSyntax = {
	text: { ...math().text, ["\\".charCodeAt(0)]: { tokenize: tokenizeTeX } }
};
export const markdownImport = {
	enter: {
		mathText() {
			this.buffer();
		}
	},
	exit: {
		mdxJsxFlowTag: closeTag,
		mdxJsxTextTag: closeTag,
		mathText(token) {
			this.resume();
			this.config.enter.data.call(this, token);
			this.config.exit.data.call(this, token);
		}
	}
};

const formulas = /([$]{1,2})(?!\$)(?:\\[\s\S]|[^\\$])+?\1|\\\((?:\\.|[^\\\n])+?\\\)|\\\[(?:\\[\s\S]|[^\\])+?\\\]/g;

export const markdownExport = {
	handlers: {
		text(node, parent, state, info) {
			let result = "";
			let start = 0;
			for (const match of node.value.matchAll(formulas)) {
				result += state.safe(node.value.slice(start, match.index), { ...info, after: match[0][0] });
				result += match[0];
				start = match.index + match[0].length;
				info = { ...info, before: match[0].at(-1) };
			}
			return result + state.safe(node.value.slice(start), info);
		}
	}
};
