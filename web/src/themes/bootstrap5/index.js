import { applyClasses } from '../applyClasses.js';
import * as bootstrap from 'bootstrap';
import './navbar.scss';

window.bootstrap = bootstrap;

// Bootstrap looks up these classes when positioning menus and handling keyboard input.
applyClasses({
	'keroshi-main-navbar': 'navbar',
	'keroshi-admin-navbar': 'navbar',
	'keroshi-navbar-links': 'navbar-nav',
	'keroshi-navbar-content': 'collapse',
	'keroshi-navbar-menu': 'dropdown-menu',
	'keroshi-navbar-option': 'dropdown-item',
});
