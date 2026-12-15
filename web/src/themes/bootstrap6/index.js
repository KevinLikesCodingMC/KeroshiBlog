import Collapse from 'bootstrap6/js/dist/collapse.js';
import Menu from 'bootstrap6/js/dist/menu.js';
import './navbar.scss';
import { applyClasses } from '../applyClasses.js';

window.bootstrap = { Collapse, Menu };

applyClasses({
	'keroshi-navbar-content': 'collapse',
	'keroshi-navbar-links': 'navbar-nav',
	'keroshi-navbar-menu': 'menu',
	'keroshi-navbar-option': 'menu-item',
});

for (const toggle of document.querySelectorAll('.keroshi-navbar-menu-toggle')) {
	toggle.dataset.bsToggle = 'menu';
}
