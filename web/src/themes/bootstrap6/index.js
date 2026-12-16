import 'bootstrap6/js/dist/drawer.js';
import 'bootstrap6/js/dist/menu.js';
import './theme.scss';

const navbar = document.querySelector('nav.navbar');
if (navbar) {
	const row = navbar.querySelector('.container-fluid');

	function fitNavbar() {
		// Measure the full row even when the drawer is closed.
		navbar.classList.add('navbar-expand');
		navbar.classList.toggle('navbar-expand', row.offsetWidth <= navbar.clientWidth);
	}

	new ResizeObserver(fitNavbar).observe(navbar);
	document.fonts.ready.then(fitNavbar);
}
