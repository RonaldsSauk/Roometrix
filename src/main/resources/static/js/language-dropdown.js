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

    // Set current language display for header dropdown
    function updateCurrentLanguage() {
        const currentLang = getCurrentLanguage();
        const langConfig = languages[currentLang] || languages['en'];

        if (currentFlag) {
            currentFlag.textContent = langConfig.flag;
        }
        if (currentCode) {
            currentCode.textContent = langConfig.code;
    // Navigate to new language - only include lang parameter
    function navigateToLanguage(lang) {
        const currentUrl = new URL(window.location.href);
        // Clear all params and only set lang
        const pathname = currentUrl.pathname;
        window.location.href = pathname + '?lang=' + lang;
    }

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
    }

    // Close dropdown
    function closeDropdown() {
        if (dropdown) {
            dropdown.classList.remove('open');
        }
    }

    // Event listeners for header dropdown
    if (dropdownBtn) {
        dropdownBtn.addEventListener('click', toggleDropdown);

    // Close dropdown on Escape key
    // Toggle dropdown
    function toggleDropdown(e) {
        if (!dropdown) return;
        e.preventDefault();
        e.stopPropagation();
    // Event listeners for header dropdown - clone to remove old listeners
    }
        const newDropdownBtn = dropdownBtn.cloneNode(true);
        dropdownBtn.parentNode.replaceChild(newDropdownBtn, dropdownBtn);

        newDropdownBtn.addEventListener('click', function(e) {
            if (!dropdown) return;
            e.preventDefault();
            e.stopPropagation();
            dropdown.classList.toggle('open');
            console.log('[LANG-DROPDOWN] Dropdown toggled:', dropdown.classList.contains('open'));
        });
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape') {
            closeDropdown();
        }
    });

    // Handle language option clicks - preserve current URL path (header dropdown)
    if (dropdownMenu) {
        const options = dropdownMenu.querySelectorAll('.language-option');
        dropdownBtn.addEventListener('click', toggleDropdown);
    const sidebarOptions = document.querySelectorAll('.sidebar-language-option');
    sidebarOptions.forEach(option => {
        option.addEventListener('click', function(e) {
            e.preventDefault();
            const lang = this.getAttribute('data-lang');
            navigateToLanguage(lang);
    // Handle language option clicks - clone to remove old listeners
    });

    // Navigate to new language - only include lang parameter
            const optionLang = option.getAttribute('data-lang');

            // Clone to remove old listeners
            const newOption = option.cloneNode(true);
            option.parentNode.replaceChild(newOption, option);

            newOption.addEventListener('click', function(e) {
        const currentUrl = new URL(window.location.href);
                e.stopPropagation();
                console.log('[LANG-DROPDOWN] Language option clicked:', optionLang);
                navigateToLanguage(optionLang);
        window.location.href = pathname + '?lang=' + lang;
    }
    // Handle language option clicks - preserve current URL path (header dropdown)
    // Initialize
    // Handle sidebar language option clicks - clone to remove old listeners
});

        const optionLang = option.getAttribute('data-lang');

        // Clone to remove old listeners
        const newOption = option.cloneNode(true);
        option.parentNode.replaceChild(newOption, option);

        newOption.addEventListener('click', function(e) {

            e.stopPropagation();
            console.log('[LANG-DROPDOWN] Sidebar language option clicked:', optionLang);
            navigateToLanguage(optionLang);
