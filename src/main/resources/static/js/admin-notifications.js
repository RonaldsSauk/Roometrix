/**
 * Admin Notifications - Email templates and helper functions
 */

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

    document.getElementById('previewRecipients').textContent = recipientType === 'all' ? 'All Users' : recipientType + ' Plan Users';
    document.getElementById('previewSubject').textContent = subject;
    document.getElementById('previewMessage').textContent = message;

    document.getElementById('previewSection').style.display = 'block';
    document.getElementById('previewSection').scrollIntoView({ behavior: 'smooth' });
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
}

