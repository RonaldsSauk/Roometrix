/**
 * Language Dropdown Handler for Dashboard Header
 * Handles language selection dropdown toggle and current language display
 */

// Track if already initialized to prevent duplicate listeners
let dashboardLanguageInitialized = false;

function initDashboardLanguageSelectors() {
    // Prevent duplicate initialization
    if (dashboardLanguageInitialized) {
        console.log('[LANG-DROPDOWN] Already initialized, skipping...');
        return;
    }
    dashboardLanguageInitialized = true;
    console.log('[LANG-DROPDOWN] Initializing language dropdown...');

    // Language configuration
    const languages = {
        'en': { flag: '🇬🇧', code: 'EN' },
        'nl': { flag: '🇳🇱', code: 'NL' },
        'fr': { flag: '🇫🇷', code: 'FR' },
        'de': { flag: '🇩🇪', code: 'DE' }
    };

    // Get DOM elements - using IDs from header.html
    const dropdown = document.getElementById('languageDropdown');
    const dropdownBtn = document.getElementById('languageDropdownBtn');
    const dropdownMenu = document.getElementById('languageDropdownMenu');
    const currentFlag = document.getElementById('currentLanguageFlag');
    const currentCode = document.getElementById('currentLanguageCode');

    // Get current language from server (set by Thymeleaf in header.html)
    function getCurrentLanguage() {
        // First priority: server-side locale (from session)
        if (window.currentLocale && languages[window.currentLocale]) {
            return window.currentLocale;
        }

        // Fallback: check URL parameter
        const urlParams = new URLSearchParams(window.location.search);
        const langParam = urlParams.get('lang');
        if (langParam && languages[langParam]) {
            return langParam;
        }

        // Default to English
        return 'en';
    }

    // Navigate to new language - only include lang parameter
    function navigateToLanguage(lang) {
        const currentUrl = new URL(window.location.href);
        const pathname = currentUrl.pathname;
        window.location.href = pathname + '?lang=' + lang;
    }

    // Set current language display for header dropdown
    function updateCurrentLanguage() {
        const currentLang = getCurrentLanguage();
        const langConfig = languages[currentLang] || languages['en'];

        if (currentFlag) {
            currentFlag.textContent = langConfig.flag;
        }
        if (currentCode) {
            currentCode.textContent = langConfig.code;
        }

        // Mark the current language option as active in header dropdown
        if (dropdownMenu) {
            const options = dropdownMenu.querySelectorAll('.language-option');
            options.forEach(option => {
                const optionLang = option.getAttribute('data-lang');
                if (optionLang === currentLang) {
                    option.classList.add('active');
                } else {
                    option.classList.remove('active');
                }
            });
        }

        // Mark the current language option as active in sidebar
        const sidebarOptions = document.querySelectorAll('.sidebar-language-option');
        sidebarOptions.forEach(option => {
            const optionLang = option.getAttribute('data-lang');
            if (optionLang === currentLang) {
                option.classList.add('active');
            } else {
                option.classList.remove('active');
            }
        });
    }

    // Toggle dropdown
    function toggleDropdown(e) {
        if (!dropdown) return;
        e.preventDefault();
        e.stopPropagation();
        dropdown.classList.toggle('open');
        console.log('[LANG-DROPDOWN] Dropdown toggled:', dropdown.classList.contains('open'));
    }

    // Close dropdown
    function closeDropdown() {
        if (dropdown) {
            dropdown.classList.remove('open');
        }
    }

    // Event listeners for header dropdown button
    if (dropdownBtn) {
        dropdownBtn.addEventListener('click', toggleDropdown);
    }

    // Close dropdown when clicking outside
    document.addEventListener('click', function(e) {
        if (dropdown && !dropdown.contains(e.target)) {
            closeDropdown();
        }
    });

    // Close dropdown on Escape key
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape') {
            closeDropdown();
        }
    });

    // Handle language option clicks (header dropdown)
    if (dropdownMenu) {
        const options = dropdownMenu.querySelectorAll('.language-option');
        options.forEach(option => {
            option.addEventListener('click', function(e) {
                e.preventDefault();
                e.stopPropagation();
                const lang = this.getAttribute('data-lang');
                console.log('[LANG-DROPDOWN] Language option clicked:', lang);
                navigateToLanguage(lang);
            });
        });
    }

    // Handle sidebar language option clicks
    const sidebarOptions = document.querySelectorAll('.sidebar-language-option');
    sidebarOptions.forEach(option => {
        option.addEventListener('click', function(e) {
            e.preventDefault();
            e.stopPropagation();
            const lang = this.getAttribute('data-lang');
            console.log('[LANG-DROPDOWN] Sidebar language option clicked:', lang);
            navigateToLanguage(lang);
        });
    });

    // Initialize current language display
    updateCurrentLanguage();
    console.log('[LANG-DROPDOWN] Language dropdown initialized successfully');
}

// Initialize on DOM ready
document.addEventListener('DOMContentLoaded', initDashboardLanguageSelectors);

