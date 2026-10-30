function pad(number) {
	return String(number).padStart(2, "0");
}

export function formatLocalDateTime(value) {
	const date = new Date(value);
	if (Number.isNaN(date.getTime())) {
		return value;
	}

	return [
		date.getFullYear(),
		pad(date.getMonth() + 1),
		pad(date.getDate()),
	].join("-") + " " + [
		pad(date.getHours()),
		pad(date.getMinutes()),
	].join(":");
}

document.querySelectorAll("time[data-local-datetime]")
		.forEach(element => {
			element.textContent = formatLocalDateTime(element.dateTime);
		});
