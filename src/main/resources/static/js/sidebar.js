// Sidebar mobile menu handler
document.addEventListener('DOMContentLoaded', function() {
    var sidebar = document.getElementById('sidebar');
    var closeBtn = document.getElementById('sidebarClose');
    var trigger = document.getElementById('mobileMenuTrigger');

    if (!sidebar || !trigger) {
        return;
    }

    // Touch events for mobile hover effect
    trigger.addEventListener('touchstart', function() {
        trigger.style.backgroundColor = 'rgba(33, 150, 243, 0.08)';
        trigger.style.boxShadow = '0 0 0 8px rgba(33, 150, 243, 0.1)';
    }, { passive: true });

    trigger.addEventListener('touchend', function() {
        setTimeout(function() {
            trigger.style.backgroundColor = '';
            trigger.style.boxShadow = '';
        }, 300);
    }, { passive: true });

    // Click handler - toggle sidebar on mobile
    trigger.onclick = function(e) {
        if (window.innerWidth <= 992) {
            var isOpen = sidebar.classList.contains('active');
            if (isOpen) {
                sidebar.classList.remove('active');
                document.body.style.overflow = '';
            } else {
                sidebar.classList.add('active');
                document.body.style.overflow = 'hidden';
            }
        }
        e.preventDefault();
        return false;
    };

    // Close button handler
    if (closeBtn) {
        closeBtn.onclick = function() {
            sidebar.classList.remove('active');
            document.body.style.overflow = '';
        };
    }
});


