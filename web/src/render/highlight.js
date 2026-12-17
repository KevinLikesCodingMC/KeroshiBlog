import hljs from "highlight.js/lib/common";
import "highlight.js/styles/github.css";

export function highlightCode(blocks) {
	blocks.forEach(block => hljs.highlightElement(block));
}
