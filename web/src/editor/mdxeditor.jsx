import { createRoot } from "react-dom/client";
import {
	MDXEditor,
	headingsPlugin, listsPlugin, quotePlugin, markdownShortcutPlugin,
	linkPlugin, imagePlugin, tablePlugin, thematicBreakPlugin,
	toolbarPlugin, diffSourcePlugin, DiffSourceToggleWrapper,
	codeBlockPlugin, codeMirrorPlugin, CodeToggle, InsertCodeBlock,
	UndoRedo, BlockTypeSelect, BoldItalicUnderlineToggles, ListsToggle
} from "@mdxeditor/editor";
import "@mdxeditor/editor/style.css";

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
