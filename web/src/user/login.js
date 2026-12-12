import { submitAuthForm } from "./auth.js";

const link = document.getElementById("loginLink");

if (link) {
	link.href += "?redirect=" +
		encodeURIComponent(
			window.location.pathname
			+ window.location.search
		);
}

const form = document.getElementById("loginForm");

if (form) {
	form.addEventListener("submit", async (e) => {
		e.preventDefault();

		const errorMessage = document.getElementById("errorMessage");
		const username = document.getElementById("usernameInput").value;
		const password = document.getElementById("passwordInput").value;

		const success = await submitAuthForm("/api/login", { username, password }, errorMessage);

		if (success) {
			const redirect =
				new URLSearchParams(window.location.search).get("redirect");
			window.location.href = redirect || "/";
		}
	});

}
