import { $createLineBreakNode, $createParagraphNode, $isLineBreakNode, $getState, $setState, createState } from "lexical";
import { markdownImport, markdownExport, mathSyntax } from "./markdown.js";
import { createRoot } from "react-dom/client";
import {
	MDXEditor,
	realmPlugin, addMdastExtension$, addSyntaxExtension$, addToMarkdownExtension$,
	addImportVisitor$, addExportVisitor$,
	headingsPlugin, listsPlugin, quotePlugin, markdownShortcutPlugin,
	linkPlugin, imagePlugin, tablePlugin, thematicBreakPlugin,
	toolbarPlugin, diffSourcePlugin, DiffSourceToggleWrapper,
	codeBlockPlugin, codeMirrorPlugin, CodeToggle, InsertCodeBlock,
	UndoRedo, BlockTypeSelect, BoldItalicUnderlineToggles, ListsToggle
} from "@mdxeditor/editor";
import "@mdxeditor/editor/style.css";

// HTML breaks must be leaves. A generic HTML element can swallow typed text.
const htmlBreak = createState("htmlBreak", { parse: value => value === true });

const markdownPlugin = realmPlugin({
	init(realm) {
		realm.pub(addSyntaxExtension$, mathSyntax);
		realm.pub(addMdastExtension$, markdownImport);
		realm.pub(addToMarkdownExtension$, markdownExport);
		realm.pub(addImportVisitor$, {
			testNode: node => (node.type === "mdxJsxTextElement" || node.type === "mdxJsxFlowElement") && node.name === "br" && !node.attributes.length,
			visitNode({ mdastNode, lexicalParent }) {
				const br = $setState($createLineBreakNode(), htmlBreak, true);
				lexicalParent.append(mdastNode.type === "mdxJsxFlowElement" ? $createParagraphNode().append(br) : br);
			}
		});
		realm.pub(addExportVisitor$, {
			priority: 1,
			testLexicalNode: node => $isLineBreakNode(node) && $getState(node, htmlBreak),
			visitLexicalNode({ mdastParent, actions }) {
				actions.appendToParent(mdastParent, { type: "html", value: "<br />" });
			}
		});
	}
});

export function mountMarkdownEditor(parent, markdown = "", onChange, onError) {
	// After a parse error MDXEditor can flag source edits as initial normalization.
	let parseFailed = false;
	createRoot(parent, { onUncaughtError: onError }).render(
		<MDXEditor
			markdown={markdown}
			onError={() => { parseFailed = true; }}
			onChange={(value, initialNormalize) => onChange?.(value, initialNormalize && !parseFailed)}
			trim={false}
			contentEditableClassName="py-4"
			plugins={[
				markdownPlugin(),
				headingsPlugin(),
				listsPlugin(),
				quotePlugin(),
				linkPlugin(),
				imagePlugin(),
				tablePlugin(),
				thematicBreakPlugin(),
				codeBlockPlugin(),
				codeMirrorPlugin({
					codeBlockLanguages: {
						"": "Plain text",
						cpp: "C++",
						python: "Python",
						java: "Java",
						js: "JavaScript",
						html: "HTML",
						css: "CSS"
					}
				}),
				markdownShortcutPlugin(),
				diffSourcePlugin(),
				toolbarPlugin({
					toolbarContents: () => (
						<DiffSourceToggleWrapper options={["rich-text", "source"]}>
							<UndoRedo />
							<BlockTypeSelect />
							<BoldItalicUnderlineToggles />
							<CodeToggle />
							<InsertCodeBlock />
							<ListsToggle />
						</DiffSourceToggleWrapper>
					)
				})
			]}
		/>
	);
}
