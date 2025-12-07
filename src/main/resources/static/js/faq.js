/**
 * FAQ Search functionality
 */

document.addEventListener('DOMContentLoaded', function() {
    const faqSearch = document.getElementById('faqSearch');

    if (faqSearch) {
        faqSearch.addEventListener('input', function(e) {
            const searchTerm = e.target.value.toLowerCase();
            const accordionItems = document.querySelectorAll('.accordion-item');

            accordionItems.forEach(item => {
                const text = item.textContent.toLowerCase();
                if (text.includes(searchTerm)) {
                    item.style.display = '';
                } else {
                    item.style.display = 'none';
                }
            });
        });
    }
});

