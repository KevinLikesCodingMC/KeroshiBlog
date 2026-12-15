export function applyClasses(hooks) {
	for (const [name, hook] of Object.entries(hooks)) {
		for (const element of document.querySelectorAll('.' + name)) {
			element.classList.add(...hook.split(' '));
		}
	}
}
