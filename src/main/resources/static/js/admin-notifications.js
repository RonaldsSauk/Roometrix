/**
 * Admin Notifications - Email templates and helper functions
 */

const CACHE_KEY = 'admin_notification_draft';
const CACHE_DURATION_MS = 60 * 60 * 1000; // 1 hour in milliseconds

// Save form data to localStorage with expiry
function saveFormToCache() {
    const data = {
        recipientType: document.getElementById('recipientTypeSelect').value,
        subject: document.getElementById('emailSubject').value,
        message: document.getElementById('emailMessage').value,
        savedAt: Date.now()
    };
    localStorage.setItem(CACHE_KEY, JSON.stringify(data));
}

// Load form data from localStorage if not expired
function loadFormFromCache() {
    try {
        const cached = localStorage.getItem(CACHE_KEY);
        if (!cached) return;

        const data = JSON.parse(cached);
        const now = Date.now();

        // Check if cache is expired (1 hour)
        if (now - data.savedAt > CACHE_DURATION_MS) {
            localStorage.removeItem(CACHE_KEY);
            return;
        }

        // Restore form values
        if (data.recipientType) {
            document.getElementById('recipientTypeSelect').value = data.recipientType;
        }
        if (data.subject) {
            document.getElementById('emailSubject').value = data.subject;
        }
        if (data.message) {
            document.getElementById('emailMessage').value = data.message;
        }

        console.log('Restored form data from cache');
    } catch (e) {
        console.error('Failed to load form from cache:', e);
        localStorage.removeItem(CACHE_KEY);
    }
}

// Clear cache after successful send
function clearFormCache() {
    localStorage.removeItem(CACHE_KEY);
}

// Email templates
const emailTemplates = {
    maintenance: {
        subject: 'Scheduled Maintenance - Roometrix Platform',
        message: `Dear Roometrix User,

We wanted to inform you about scheduled maintenance on our platform.

📅 Date: [DATE]
⏰ Time: [TIME]
⌛ Duration: Approximately [DURATION]

During this time, you may experience brief service interruptions. We apologize for any inconvenience and appreciate your understanding.

If you have any questions, please don't hesitate to contact our support team.

Best regards,
The Roometrix Team`
    },
    newFeature: {
        subject: '✨ Exciting New Feature: [FEATURE NAME]',
        message: `Hello!

We're excited to announce a new feature that will enhance your Roometrix experience!

🎉 Introducing: [FEATURE NAME]

[FEATURE DESCRIPTION]

Key benefits:
• [BENEFIT 1]
• [BENEFIT 2]
• [BENEFIT 3]

Try it out now in your dashboard!

Best regards,
The Roometrix Team`
    },
    promotion: {
        subject: '🎁 Special Offer: [DISCOUNT]% Off [PRODUCT/PLAN]',
        message: `Dear Valued Customer,

We have a special offer just for you!

🎁 Get [DISCOUNT]% OFF on [PRODUCT/PLAN NAME]
⏰ Offer valid until: [DATE]

[PROMOTIONAL DESCRIPTION]

Don't miss out on this limited-time opportunity!

Use code: [PROMO_CODE] at checkout

Shop now: [LINK]

Best regards,
The Roometrix Team`
    },
    update: {
        subject: '📢 Important Update: [TOPIC]',
        message: `Dear Roometrix User,

We have an important update to share with you regarding [TOPIC].

[UPDATE DETAILS]

What this means for you:
• [POINT 1]
• [POINT 2]
• [POINT 3]

For more information, please visit: [LINK]

If you have any questions, our support team is here to help.

Best regards,
The Roometrix Team`
    }
};

function loadTemplate(templateName) {
    const template = emailTemplates[templateName];
    if (template) {
        document.getElementById('emailSubject').value = template.subject;
        document.getElementById('emailMessage').value = template.message;
    }
}

function previewEmail() {
    const recipientType = document.getElementById('recipientTypeSelect').value;
    const subject = document.getElementById('emailSubject').value;
    const message = document.getElementById('emailMessage').value;

    if (!subject || !message) {
        alert('Please fill in both subject and message before previewing.');
        return;
    }

    // Show local preview
    document.getElementById('previewRecipients').textContent = recipientType === 'all' ? 'All Users' : recipientType + ' Plan Users';
    document.getElementById('previewSubject').textContent = subject;
    document.getElementById('previewMessage').textContent = message;

    const previewSection = document.getElementById('previewSection');
    previewSection.classList.remove('d-none');
    previewSection.scrollIntoView({ behavior: 'smooth' });
}

function sendPreviewEmail() {
    const recipientType = document.getElementById('recipientTypeSelect').value;
    const subject = document.getElementById('emailSubject').value;
    const message = document.getElementById('emailMessage').value;

    if (!subject || !message) {
        alert('Please fill in both subject and message before sending preview.');
        return;
    }

    // Save to cache before submitting (so data persists after page reload)
    saveFormToCache();

    // Fill hidden form and submit
    document.getElementById('previewRecipientType').value = recipientType;
    document.getElementById('previewSubjectInput').value = subject;
    document.getElementById('previewMessageInput').value = message;
    document.getElementById('previewForm').submit();
}

function initRecipientCounter(totalUsers) {
    const recipientTypeSelect = document.getElementById('recipientTypeSelect');
    if (recipientTypeSelect) {
        recipientTypeSelect.addEventListener('change', function() {
            const recipientType = this.value;
            let count = totalUsers;

            // This is placeholder logic - in production, you'd fetch actual counts from backend
            if (recipientType === 'free') count = Math.floor(totalUsers * 0.4);
            else if (recipientType === 'basic') count = Math.floor(totalUsers * 0.3);
            else if (recipientType === 'professional') count = Math.floor(totalUsers * 0.2);
            else if (recipientType === 'enterprise') count = Math.floor(totalUsers * 0.1);

            document.getElementById('recipientCount').textContent = count;
        });
    }

    // Load cached form data on page load
    loadFormFromCache();

    // Auto-save form data every 30 seconds while typing
    const subjectInput = document.getElementById('emailSubject');
    const messageInput = document.getElementById('emailMessage');

    if (subjectInput) {
        subjectInput.addEventListener('input', debounce(saveFormToCache, 1000));
    }
    if (messageInput) {
        messageInput.addEventListener('input', debounce(saveFormToCache, 1000));
    }
    if (recipientTypeSelect) {
        recipientTypeSelect.addEventListener('change', saveFormToCache);
    }
}

// Debounce helper function
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

