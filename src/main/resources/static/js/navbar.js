/**
 * Roometrix Navbar JavaScript
 * Handles mobile menu toggle and language selector for public pages
 */

console.log('[NAVBAR-JS] navbar.js loaded');

// Language configuration
const navbarLanguages = {
    'en': { flag: '🇬🇧', code: 'EN' },
    'nl': { flag: '🇳🇱', code: 'NL' },
    'fr': { flag: '🇫🇷', code: 'FR' },
    'de': { flag: '🇩🇪', code: 'DE' }
};

// Track initialization
let navbarInitialized = false;

/**
 * Initialize navbar functionality
 */
function initNavbar() {
    if (navbarInitialized) {
        console.log('[NAVBAR-JS] Already initialized, skipping...');
        return;
    }
    navbarInitialized = true;

    console.log('[NAVBAR-JS] Initializing navbar...');

    initMobileMenu();
    initLanguageSelector();

    console.log('[NAVBAR-JS] Navbar initialization complete');
}

/**
 * Initialize mobile menu toggle
 */
function initMobileMenu() {
    const toggleBtn = document.getElementById('roometrixMobileToggle');
    const mobileMenu = document.getElementById('roometrixMobileMenu');

    if (!toggleBtn || !mobileMenu) {
        console.log('[NAVBAR-JS] Mobile menu elements not found');
        return;
    }

    console.log('[NAVBAR-JS] Mobile menu elements found');

    // Toggle menu on button click
    toggleBtn.addEventListener('click', function(e) {
        e.preventDefault();
        e.stopPropagation();
        mobileMenu.classList.toggle('active');
        console.log('[NAVBAR-JS] Mobile menu toggled:', mobileMenu.classList.contains('active'));
    });

    // Close menu when clicking a link
    const mobileLinks = mobileMenu.querySelectorAll('.roometrix-mobile-link');
    mobileLinks.forEach(link => {
        link.addEventListener('click', function() {
            mobileMenu.classList.remove('active');
        });
    });

    // Close menu when resizing to desktop
    window.addEventListener('resize', function() {
        if (window.innerWidth > 992 && mobileMenu.classList.contains('active')) {
            mobileMenu.classList.remove('active');
        }
    });
}

/**
 * Get current language from server or URL
 */
function getCurrentLanguage() {
    // Server-side locale (set by Thymeleaf)
    if (window.currentLocale && navbarLanguages[window.currentLocale]) {
        return window.currentLocale;
    }
    // URL parameter
    const urlParams = new URLSearchParams(window.location.search);
    const langParam = urlParams.get('lang');
    if (langParam && navbarLanguages[langParam]) {
        return langParam;
    }
    // Default
    return 'en';
}

/**
 * Navigate to new language
 */
function navigateToLanguage(lang) {
    const currentUrl = new URL(window.location.href);
    const pathname = currentUrl.pathname;
    window.location.href = pathname + '?lang=' + lang;
}

/**
 * Initialize language selector (desktop and mobile)
 */
function initLanguageSelector() {
    const currentLang = getCurrentLanguage();
    const langConfig = navbarLanguages[currentLang] || navbarLanguages['en'];

    console.log('[NAVBAR-JS] Current language:', currentLang);

    // Update current language display (desktop)
    const currentFlag = document.getElementById('navbarCurrentFlag');
    const currentCode = document.getElementById('navbarCurrentCode');

    if (currentFlag) currentFlag.textContent = langConfig.flag;
    if (currentCode) currentCode.textContent = langConfig.code;

    // Desktop dropdown
    const dropdown = document.getElementById('navbarLanguageDropdown');
    const dropdownBtn = document.getElementById('navbarLanguageDropdownBtn');
    const dropdownMenu = document.getElementById('navbarLanguageDropdownMenu');

    if (dropdownBtn && dropdown) {
        // Toggle dropdown on button click
        dropdownBtn.addEventListener('click', function(e) {
            e.preventDefault();
            e.stopPropagation();
            dropdown.classList.toggle('open');
            console.log('[NAVBAR-JS] Dropdown toggled:', dropdown.classList.contains('open'));
        });
    }

    // Close dropdown when clicking outside
    document.addEventListener('click', function(e) {
        if (dropdown && !dropdown.contains(e.target)) {
            dropdown.classList.remove('open');
        }
    });

    // Close dropdown on Escape key
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape' && dropdown) {
            dropdown.classList.remove('open');
        }
    });

    // Handle desktop dropdown options
    if (dropdownMenu) {
        const options = dropdownMenu.querySelectorAll('.roometrix-language-option');
        options.forEach(option => {
            const optionLang = option.getAttribute('data-lang');

            // Mark current language as active
            if (optionLang === currentLang) {
                option.classList.add('active');
            }

            option.addEventListener('click', function(e) {
                e.preventDefault();
                e.stopPropagation();
                console.log('[NAVBAR-JS] Language option clicked:', optionLang);
                navigateToLanguage(optionLang);
            });
        });
    }

    // Handle mobile language options
    const mobileOptions = document.querySelectorAll('.roometrix-mobile-language-option');
    mobileOptions.forEach(option => {
        const optionLang = option.getAttribute('data-lang');

        // Mark current language as active
        if (optionLang === currentLang) {
            option.classList.add('active');
        }

        option.addEventListener('click', function(e) {
            e.preventDefault();
            e.stopPropagation();
            console.log('[NAVBAR-JS] Mobile language option clicked:', optionLang);
            navigateToLanguage(optionLang);
        });
    });
}

// Initialize when DOM is ready
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initNavbar);
} else {
    // DOM already loaded
    initNavbar();
}

