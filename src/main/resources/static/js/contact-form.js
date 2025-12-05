/**
 * Contact Form Cache Handler
 * Saves form data to localStorage for 1 hour when there's an error,
 * allowing users to recover their data if submission fails.
 */
(function() {
    const CACHE_KEY = 'roometrix_contact_form';
    const CACHE_EXPIRY_KEY = 'roometrix_contact_form_expiry';
    const CACHE_DURATION = 60 * 60 * 1000; // 1 hour in milliseconds

    /**
     * Save form data to localStorage with 1 hour expiry
     */
    function saveFormToCache() {
        const formData = {
            fullName: document.getElementById('fullName').value,
            email: document.getElementById('email').value,
            subject: document.getElementById('subject').value,
            message: document.getElementById('message').value
        };

        localStorage.setItem(CACHE_KEY, JSON.stringify(formData));
        localStorage.setItem(CACHE_EXPIRY_KEY, (Date.now() + CACHE_DURATION).toString());
        console.log('Contact form data cached for 1 hour');
    }

    /**
     * Load form data from localStorage if not expired
     */
    function loadFormFromCache() {
        const expiry = localStorage.getItem(CACHE_EXPIRY_KEY);

        // Check if cache exists and is not expired
        if (!expiry || Date.now() > parseInt(expiry)) {
            clearCache();
            return null;
        }

        const cached = localStorage.getItem(CACHE_KEY);
        if (cached) {
            try {
                return JSON.parse(cached);
            } catch (e) {
                console.error('Failed to parse cached form data', e);
                clearCache();
                return null;
            }
        }
        return null;
    }

    /**
     * Clear cached form data
     */
    function clearCache() {
        localStorage.removeItem(CACHE_KEY);
        localStorage.removeItem(CACHE_EXPIRY_KEY);
        console.log('Contact form cache cleared');
    }

    /**
     * Restore form fields from cached data
     */
    function restoreFormFromCache() {
        const cached = loadFormFromCache();
        if (cached) {
            if (cached.fullName) document.getElementById('fullName').value = cached.fullName;
            if (cached.email) document.getElementById('email').value = cached.email;
            if (cached.subject) document.getElementById('subject').value = cached.subject;
            if (cached.message) document.getElementById('message').value = cached.message;
            console.log('Contact form restored from cache');
        }
    }

    /**
     * Initialize the contact form cache handler
     * @param {boolean} hasError - Whether the form submission resulted in an error
     * @param {boolean} hasSuccess - Whether the form submission was successful
     */
    function initContactFormCache(hasError, hasSuccess) {
        // If there was an error, restore form data from cache
        if (hasError) {
            restoreFormFromCache();
        } else if (hasSuccess) {
            // Message sent successfully - clear the cache
            clearCache();
        } else {
            // Normal page load - restore any cached data
            restoreFormFromCache();
        }

        // Save form data before submit (in case of error)
        const form = document.getElementById('contactForm');
        if (form) {
            form.addEventListener('submit', function() {
                saveFormToCache();
            });
        }
    }

    // Expose the init function globally
    window.initContactFormCache = initContactFormCache;
})();

