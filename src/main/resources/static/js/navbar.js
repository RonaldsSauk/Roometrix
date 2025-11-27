// Roometrix Mobile Menu Toggle - Complete implementation
console.log('🔵 [NAVBAR-JS] navbar.js file loaded at', new Date().toLocaleTimeString());

// Function to initialize navbar
function initNavbar() {
    console.log('[NAVBAR-JS] Initializing mobile menu...');

    let toggleBtn = document.getElementById('roometrixMobileToggle');
    let mobileMenu = document.getElementById('roometrixMobileMenu');

    console.log('[NAVBAR-JS] Toggle button:', toggleBtn);
    console.log('[NAVBAR-JS] Mobile menu:', mobileMenu);
    console.log('[NAVBAR-JS] Current window width:', window.innerWidth);

    if (!toggleBtn) {
        console.error('[NAVBAR-JS] Toggle button NOT FOUND with id="roometrixMobileToggle"');
        console.log('[NAVBAR-JS] Available buttons:', document.querySelectorAll('button'));
        return false;
    }

    if (!mobileMenu) {
        console.error('[NAVBAR-JS] Mobile menu NOT FOUND with id="roometrixMobileMenu"');
        console.log('[NAVBAR-JS] Available divs with class:', document.querySelectorAll('[class*="mobile"]'));
        return false;
    }

    console.log('[NAVBAR-JS] Both elements found!');
    console.log('[NAVBAR-JS] Menu initial display:', window.getComputedStyle(mobileMenu).display);
    console.log('[NAVBAR-JS] Menu initial classes:', mobileMenu.className);

    // Remove any existing listener (clone and replace)
    let newToggleBtn = toggleBtn.cloneNode(true);
    toggleBtn.parentNode.replaceChild(newToggleBtn, toggleBtn);
    toggleBtn = newToggleBtn;

    // Add click event with capture phase
    toggleBtn.addEventListener('click', function(e) {
        console.log('[NAVBAR-JS] ========== BUTTON CLICKED ==========');
        e.preventDefault();
        e.stopPropagation();

        let wasActive = mobileMenu.classList.contains('active');
        console.log('   Current state:', wasActive ? 'OPEN' : 'CLOSED');

        if (wasActive) {
            mobileMenu.classList.remove('active');
            console.log('Removing .active class');
        } else {
            mobileMenu.classList.add('active');
            console.log('Adding .active class');
        }

        let isNowActive = mobileMenu.classList.contains('active');
        console.log('   New state:', isNowActive ? 'OPEN' : 'CLOSED');
        console.log('   Menu classes:', mobileMenu.className);
        console.log('   Computed display:', window.getComputedStyle(mobileMenu).display);
        console.log('   Computed visibility:', window.getComputedStyle(mobileMenu).visibility);
        console.log('   Computed opacity:', window.getComputedStyle(mobileMenu).opacity);
        console.log('[NAVBAR-JS] =====================================');
    }, true);

    console.log('[NAVBAR-JS] Click event attached to button');

    // Close menu when clicking a link
    let mobileLinks = mobileMenu.querySelectorAll('.roometrix-mobile-link');
    console.log('[NAVBAR-JS] Found', mobileLinks.length, 'mobile links');

    mobileLinks.forEach(function(link, index) {
        link.addEventListener('click', function() {
            console.log('[NAVBAR-JS] Link', index, 'clicked - closing menu');
            mobileMenu.classList.remove('active');
        });
    });

    // Close menu when resizing to desktop
    window.addEventListener('resize', function() {
        if (window.innerWidth > 992 && mobileMenu.classList.contains('active')) {
            console.log('[NAVBAR-JS] Window resized to desktop - closing menu');
            mobileMenu.classList.remove('active');
        }
    });

    console.log('[NAVBAR-JS] Initialization complete!');
    return true;
}

// Load saved language on page load
function loadSavedLanguage() {
    let savedLang = localStorage.getItem('preferredLanguage') || 'en';
    console.log('[NAVBAR-JS] Loading saved language:', savedLang);

    let desktopSelect = document.getElementById('languageSelect');
    let mobileSelects = document.querySelectorAll('.roometrix-language-select-mobile');

    if (desktopSelect) {
        desktopSelect.value = savedLang;
    }

    mobileSelects.forEach(function(select) {
        select.value = savedLang;
    });
}

// Try multiple initialization strategies
if (document.readyState === 'loading') {
    console.log('[NAVBAR-JS] Document still loading, waiting for DOMContentLoaded...');
    document.addEventListener('DOMContentLoaded', function() {
        console.log('[NAVBAR-JS] DOMContentLoaded event fired');
        initNavbar();
        loadSavedLanguage();
    });
} else {
    console.log('⚡ [NAVBAR-JS] Document already loaded, initializing immediately');
    initNavbar();
    loadSavedLanguage();
}

// Fallback: try again after a short delay
setTimeout(function() {
    let toggleBtn = document.getElementById('roometrixMobileToggle');
    if (toggleBtn && !toggleBtn.onclick && !toggleBtn.__eventListenerAttached) {
        console.log('[NAVBAR-JS] Fallback initialization triggered');
        initNavbar();
    }
}, 1000);

// Test function - can be called from console
window.testNavbar = function() {
    console.log('🧪 [NAVBAR-JS] Manual test triggered');
    var menu = document.getElementById('roometrixMobileMenu');
    if (menu) {
        menu.classList.toggle('active');
        console.log('   Menu toggled, classes:', menu.className);
        console.log('   Display:', window.getComputedStyle(menu).display);
    } else {
        console.error('   Menu not found!');
    }
};

console.log('[NAVBAR-JS] TIP: Type testNavbar() in console to manually test menu');

