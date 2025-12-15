/**
 * Access Denied Page JavaScript
 * Handles interactions on the premium feature upgrade page
 */

document.addEventListener('DOMContentLoaded', function() {
    // Add entrance animation to container
    const container = document.querySelector('.upgrade-container');
    if (container) {
        container.style.opacity = '0';
        container.style.transform = 'translateY(20px)';

        setTimeout(() => {
            container.style.transition = 'opacity 0.5s ease, transform 0.5s ease';
            container.style.opacity = '1';
            container.style.transform = 'translateY(0)';
        }, 100);
    }

    // Track upgrade button clicks for analytics
    const upgradeBtn = document.querySelector('.btn-upgrade');
    if (upgradeBtn) {
        upgradeBtn.addEventListener('click', function() {
            // Could send analytics event here
            console.log('User clicked upgrade button');
        });
    }

    // Add hover effect to feature list items
    const featureItems = document.querySelectorAll('.feature-benefits li');
    featureItems.forEach(item => {
        item.addEventListener('mouseenter', function() {
            this.style.transform = 'translateX(5px)';
            this.style.transition = 'transform 0.2s ease';
        });

        item.addEventListener('mouseleave', function() {
            this.style.transform = 'translateX(0)';
        });
    });
});

