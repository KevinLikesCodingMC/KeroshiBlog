import assert from "node:assert/strict";
import test from "node:test";
import { fromMarkdown } from "mdast-util-from-markdown";
import { toMarkdown } from "mdast-util-to-markdown";
import { mdxJsx } from "micromark-extension-mdx-jsx";
import { mdxJsxFromMarkdown, mdxJsxToMarkdown } from "mdast-util-mdx-jsx";
import { markdownImport, markdownExport, mathSyntax } from "./markdown.js";

function roundTrip(source) {
	const tree = fromMarkdown(source, {
		extensions: [mdxJsx(), mathSyntax],
		mdastExtensions: [mdxJsxFromMarkdown(), markdownImport]
	});
	return toMarkdown(tree, { extensions: [mdxJsxToMarkdown(), markdownExport] }).trim();
}

test("inline and standalone HTML breaks survive repeated imports", () => {
	const source = "a<br>b $a<0$\n\n<br>";
	const expected = "a<br />b $a<0$\n\n<br />";
	assert.equal(roundTrip(source), expected);
	assert.equal(roundTrip(expected), expected);
	assert.throws(() => roundTrip("<span>unclosed"), /closing tag/);
});

test("math stays literal and code keeps its own syntax", () => {
	for (const source of ["$a<0$", "值为 $x_i<y$ 或 $a<0$", "$$a<0$$", "`<br> $a<0$`", "```\n<br> $a<0$\n```"]) {
		assert.equal(roundTrip(source), source);
	}
});

test("TeX delimiters protect comparisons from JSX", () => {
	for (const source of ["\\(a<b\\)", "\\[a<b\\]", "\\[\na<b\\quad c<d\n\\]", "前 \\(x<y\\) 后 $a<0$"]) {
		assert.equal(roundTrip(roundTrip(source)), source);
	}
});

test("Problem 21 comparisons survive source edits inside a list", () => {
	const source = String.raw`1. 记
   \[
   S=\{x\in\operatorname{int}D\mid
   \exists\,1\leqslant i<j\leqslant3,\ h_i(x)=h_j(x)\},
   \]

设 \(|S|=n\)
\[
x_1<x_2<\cdots<x_n.
\]`;
	assert.equal(roundTrip(roundTrip(source)), source);
});
