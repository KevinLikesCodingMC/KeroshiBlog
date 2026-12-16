import './keroshi.css';

import "./user/register.js";
import "./user/login.js";
import "./user/logout.js";

import "./admin/invite.js";

import "./article/manage.js";
import "./article/list.js";
import "./article/edit.js";
import "./article/view.js";

import "./editor/codemirror.js";

if (document.getElementById("mdxEditor")) {
	import("./editor/mdxeditor.jsx");
}

document.querySelectorAll('#theme-menu button').forEach(button => {
	button.addEventListener('click', () => {
		if (button.getAttribute('aria-pressed') === 'true') return;
		document.cookie = `theme=${encodeURIComponent(button.value)}; Path=/; Max-Age=31536000; SameSite=Lax`;
		window.location.reload();
	});
});
