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

// Get current language from server session (set by Thymeleaf)
function getCurrentLanguage() {
    // First priority: server-side locale (from session)
    if (window.currentLocale) {
        return window.currentLocale;
    }
    // Fallback: check URL parameter
    const urlParams = new URLSearchParams(window.location.search);
    const langParam = urlParams.get('lang');
    if (langParam) {
        return langParam;
    }
    // Default to English
    return 'en';
}

// Language configuration
const languages = {
    'en': { flag: '🇬🇧', code: 'EN' },
    'nl': { flag: '🇳🇱', code: 'NL' },
    'fr': { flag: '🇫🇷', code: 'FR' },
    'de': { flag: '🇩🇪', code: 'DE' }
};

// Track if language selectors have been initialized
let languageSelectorsInitialized = false;

// Load current language and set up change handlers
function initLanguageSelectors() {
    // Prevent duplicate initialization
    if (languageSelectorsInitialized) {
        console.log('[NAVBAR-JS] Language selectors already initialized, skipping...');
        return;
    }

    let currentLang = getCurrentLanguage();
    console.log('[NAVBAR-JS] Current language from server:', currentLang);

    const langConfig = languages[currentLang] || languages['en'];

    // Desktop dropdown
    const dropdown = document.getElementById('navbarLanguageDropdown');
    const dropdownBtn = document.getElementById('navbarLanguageDropdownBtn');
    const dropdownMenu = document.getElementById('navbarLanguageDropdownMenu');
    const currentFlag = document.getElementById('navbarCurrentFlag');
    const currentCode = document.getElementById('navbarCurrentCode');

    // Update current language display
    if (currentFlag) currentFlag.textContent = langConfig.flag;
    if (currentCode) currentCode.textContent = langConfig.code;

    // Toggle dropdown on button click - use clone to remove old listeners
    if (dropdownBtn && dropdown) {
        const newDropdownBtn = dropdownBtn.cloneNode(true);
        dropdownBtn.parentNode.replaceChild(newDropdownBtn, dropdownBtn);

        newDropdownBtn.addEventListener('click', function(e) {
            e.preventDefault();
            e.stopPropagation();
            dropdown.classList.toggle('open');
            console.log('[NAVBAR-JS] Dropdown toggled:', dropdown.classList.contains('open'));
        });
    }

    // Close dropdown when clicking outside - use named function to avoid duplicates
    function closeDropdownOnClickOutside(e) {
        if (dropdown && !dropdown.contains(e.target)) {
            dropdown.classList.remove('open');
        }
    }

    // Close dropdown on Escape key - use named function
    function closeDropdownOnEscape(e) {
        if (e.key === 'Escape' && dropdown) {
            dropdown.classList.remove('open');
        }
    }

    // Remove old listeners and add new ones (using capture to ensure we get clean slate)
    document.removeEventListener('click', closeDropdownOnClickOutside);
    document.removeEventListener('keydown', closeDropdownOnEscape);
    document.addEventListener('click', closeDropdownOnClickOutside);
    document.addEventListener('keydown', closeDropdownOnEscape);

    // Handle desktop dropdown options - clone to remove old listeners
    if (dropdownMenu) {
        const options = dropdownMenu.querySelectorAll('.roometrix-language-option');
        options.forEach(function(option) {
            const optionLang = option.getAttribute('data-lang');
            if (optionLang === currentLang) {
                option.classList.add('active');
            } else {
                option.classList.remove('active');
            }

            // Clone to remove old listeners
            const newOption = option.cloneNode(true);
            option.parentNode.replaceChild(newOption, option);

            newOption.addEventListener('click', function(e) {
                e.preventDefault();
                e.stopPropagation();
                console.log('[NAVBAR-JS] Language option clicked:', optionLang);
                navigateToLanguage(optionLang);
            });
        });
    }

    // Handle mobile language options - clone to remove old listeners
    const mobileOptions = document.querySelectorAll('.roometrix-mobile-language-option');
    mobileOptions.forEach(function(option) {
        const optionLang = option.getAttribute('data-lang');
        if (optionLang === currentLang) {
            option.classList.add('active');
        } else {
            option.classList.remove('active');
        }

        // Clone to remove old listeners
        const newOption = option.cloneNode(true);
        option.parentNode.replaceChild(newOption, option);

        newOption.addEventListener('click', function(e) {
            e.preventDefault();
            e.stopPropagation();
            console.log('[NAVBAR-JS] Mobile language option clicked:', optionLang);
            navigateToLanguage(optionLang);
        });
    });

    languageSelectorsInitialized = true;
    console.log('[NAVBAR-JS] Language selectors initialized successfully');
}

// Navigate to new language
function navigateToLanguage(lang) {
    const pathname = window.location.pathname;
    window.location.href = pathname + '?lang=' + lang;
}

// Try multiple initialization strategies
if (document.readyState === 'loading') {
    console.log('[NAVBAR-JS] Document still loading, waiting for DOMContentLoaded...');
    document.addEventListener('DOMContentLoaded', function() {
        console.log('[NAVBAR-JS] DOMContentLoaded event fired');
        initNavbar();
        initLanguageSelectors();
    });
} else {
    console.log('⚡ [NAVBAR-JS] Document already loaded, initializing immediately');
    initNavbar();
    initLanguageSelectors();
}

// Fallback: try again after a short delay
setTimeout(function() {
    let toggleBtn = document.getElementById('roometrixMobileToggle');
    if (toggleBtn && !toggleBtn.onclick && !toggleBtn.__eventListenerAttached) {
        console.log('[NAVBAR-JS] Fallback initialization triggered');
        initNavbar();
        initLanguageSelectors();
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

