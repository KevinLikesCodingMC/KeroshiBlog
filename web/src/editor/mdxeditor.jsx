import { createRoot } from "react-dom/client";
import {
	MDXEditor, headingsPlugin, listsPlugin, quotePlugin, markdownShortcutPlugin,
	toolbarPlugin, diffSourcePlugin, DiffSourceToggleWrapper,
	codeBlockPlugin, codeMirrorPlugin, CodeToggle, InsertCodeBlock,
	UndoRedo, BlockTypeSelect, BoldItalicUnderlineToggles, ListsToggle
} from "@mdxeditor/editor";
import "@mdxeditor/editor/style.css";

createRoot(document.getElementById("mdxEditor")).render(
	<MDXEditor
		markdown=""
		contentEditableClassName="py-4"
		plugins={[
			headingsPlugin(),
			listsPlugin(),
			quotePlugin(),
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
