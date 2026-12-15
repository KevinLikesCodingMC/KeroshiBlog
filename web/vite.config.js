import { defineConfig } from "vite";

export default defineConfig({
	base: "/dist/",
	build: {
		outDir: '../src/main/resources/static/dist',
		emptyOutDir: true,
		rollupOptions: {
			input: {
				app: './src/main.js',
				bootstrap5: './src/themes/bootstrap5/index.js',
				bootstrap6: './src/themes/bootstrap6/index.js',
				bluearchive: './src/themes/bluearchive/index.js',
			},
			output: {
				entryFileNames: chunk => chunk.name === 'app' ? 'app.js' : 'themes/[name].js',
				assetFileNames: asset => {
					const name = asset.names[0];
					if (name === 'app.css') return name;
					if (name?.endsWith('.css')) return 'themes/[name][extname]';
					return 'assets/[name]-[hash][extname]';
				},
			},
		},
	},
	server: {
		host: true,
	}
})
