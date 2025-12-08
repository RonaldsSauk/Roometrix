/**
 * Feedback page JavaScript
 * Star rating functionality
 */

document.addEventListener('DOMContentLoaded', function() {
    initStarRatings();
});

/**
 * Initialize star rating functionality for all categories
 */
function initStarRatings() {
    const categories = [
        {name: 'overall', inputId: 'ratingOverall', labelId: 'labelOverall'},
        {name: 'product', inputId: 'ratingProduct', labelId: 'labelProduct'},
        {name: 'subscription', inputId: 'ratingSubscription', labelId: 'labelSubscription'},
        {name: 'support', inputId: 'ratingSupport', labelId: 'labelSupport'},
        {name: 'dashboard', inputId: 'ratingDashboard', labelId: 'labelDashboard'}
    ];

    const ratingLabels = {
        0: 'Click to rate',
        1: '⭐ Poor',
        2: '⭐⭐ Fair',
        3: '⭐⭐⭐ Good',
        4: '⭐⭐⭐⭐ Very Good',
        5: '⭐⭐⭐⭐⭐ Excellent'
    };

    categories.forEach(category => {
        const container = document.querySelector(`.star-rating[data-category="${category.name}"]`);
        if (!container) return;

        const stars = container.querySelectorAll('.star');
        const input = document.getElementById(category.inputId);
        const label = document.getElementById(category.labelId);
        let selectedRating = 0;

        stars.forEach(star => {
            star.addEventListener('click', function() {
                selectedRating = parseInt(this.getAttribute('data-rating'));
                input.value = selectedRating;
                label.textContent = ratingLabels[selectedRating];
                updateStars();
            });

            star.addEventListener('mouseenter', function() {
                const rating = parseInt(this.getAttribute('data-rating'));
                highlightStars(rating);
            });
        });

        container.addEventListener('mouseleave', function() {
            updateStars();
        });

        function highlightStars(rating) {
            stars.forEach(star => {
                const starRating = parseInt(star.getAttribute('data-rating'));
                if (starRating <= rating) {
                    star.classList.add('filled');
                } else {
                    star.classList.remove('filled');
                }
            });
        }

        function updateStars() {
            highlightStars(selectedRating);
        }
    });
}

