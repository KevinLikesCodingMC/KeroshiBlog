import { submitAuthForm } from "./auth.js";

const form = document.getElementById("registerForm");

if (form) {
	form.addEventListener("submit", async (e) => {
		e.preventDefault();

		const username = document.getElementById("usernameInput").value;
		const password = document.getElementById("passwordInput").value;
		const inviteCode = document.getElementById("inviteInput").value;

		const errorMessage = document.getElementById("errorMessage");
		const success = await submitAuthForm("/api/register", { username, password, inviteCode }, errorMessage);

		if (success) {
			window.location.href = "/login";
		}
	});

}
