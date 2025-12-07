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

    const dropdown = document.getElementById('languageDropdown');
    const dropdownBtn = document.getElementById('languageDropdownBtn');
    const dropdownMenu = document.getElementById('languageDropdownMenu');
    const currentFlag = document.getElementById('currentLanguageFlag');
    const currentCode = document.getElementById('currentLanguageCode');

    // Language configuration
    const languages = {
        'en': { flag: '🇬🇧', code: 'EN' },
        'nl': { flag: '🇳🇱', code: 'NL' },
        'fr': { flag: '🇫🇷', code: 'FR' },
        'de': { flag: '🇩🇪', code: 'DE' }
    };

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
        // Clear all params and only set lang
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

    // Close dropdown
    function closeDropdown() {
        if (dropdown) {
            dropdown.classList.remove('open');
        }
    }

    // Event listeners for header dropdown - clone to remove old listeners
    if (dropdownBtn) {
        const newDropdownBtn = dropdownBtn.cloneNode(true);
        dropdownBtn.parentNode.replaceChild(newDropdownBtn, dropdownBtn);

        newDropdownBtn.addEventListener('click', function(e) {
            if (!dropdown) return;
            e.preventDefault();
            e.stopPropagation();
            dropdown.classList.toggle('open');
            console.log('[LANG-DROPDOWN] Dropdown toggled:', dropdown.classList.contains('open'));
        });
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

    // Handle language option clicks - clone to remove old listeners
    if (dropdownMenu) {
        const options = dropdownMenu.querySelectorAll('.language-option');
        options.forEach(option => {
            const optionLang = option.getAttribute('data-lang');

            // Clone to remove old listeners
            const newOption = option.cloneNode(true);
            option.parentNode.replaceChild(newOption, option);

            newOption.addEventListener('click', function(e) {
                e.preventDefault();
                e.stopPropagation();
                console.log('[LANG-DROPDOWN] Language option clicked:', optionLang);
                navigateToLanguage(optionLang);
            });
        });
    }

    // Handle sidebar language option clicks - clone to remove old listeners
    const sidebarOptions = document.querySelectorAll('.sidebar-language-option');
    sidebarOptions.forEach(option => {
        const optionLang = option.getAttribute('data-lang');

        // Clone to remove old listeners
        const newOption = option.cloneNode(true);
        option.parentNode.replaceChild(newOption, option);

        newOption.addEventListener('click', function(e) {
            e.preventDefault();
            e.stopPropagation();
            console.log('[LANG-DROPDOWN] Sidebar language option clicked:', optionLang);
            navigateToLanguage(optionLang);
        });
    });

    // Initialize
    updateCurrentLanguage();

    dashboardLanguageInitialized = true;
    console.log('[LANG-DROPDOWN] Dashboard language selectors initialized');
}

// Initialize on DOMContentLoaded
document.addEventListener('DOMContentLoaded', function() {
    initDashboardLanguageSelectors();
});

// Also try to initialize immediately if document is already ready
if (document.readyState === 'complete' || document.readyState === 'interactive') {
    initDashboardLanguageSelectors();
}

