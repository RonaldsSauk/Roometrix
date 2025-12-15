// Sidebar mobile menu handler
document.addEventListener('DOMContentLoaded', function() {
    let sidebar = document.getElementById('sidebar');
    let closeBtn = document.getElementById('sidebarClose');
    let trigger = document.getElementById('mobileMenuTrigger');
    let overlay = document.getElementById('sidebarOverlay');

    if (!sidebar || !trigger) {
        return;
    }

    // Function to open sidebar
    function openSidebar() {
        sidebar.classList.add('active');
        if (overlay) overlay.classList.add('active');
        document.body.style.overflow = 'hidden';
    }

    // Function to close sidebar
    function closeSidebar() {
        sidebar.classList.remove('active');
        if (overlay) overlay.classList.remove('active');
        document.body.style.overflow = '';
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
            let isOpen = sidebar.classList.contains('active');
            if (isOpen) {
                closeSidebar();
            } else {
                openSidebar();
            }
        }
        e.preventDefault();
        return false;
    };

    // Close button handler
    if (closeBtn) {
        closeBtn.onclick = function() {
            closeSidebar();
        };
    }

    // Overlay click handler - close sidebar when clicking overlay
    if (overlay) {
        overlay.onclick = function() {
            closeSidebar();
        };
    }

    // Close sidebar when pressing Escape key
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape' && sidebar.classList.contains('active')) {
            closeSidebar();
        }
    });

    // Close sidebar when window is resized to desktop size
    window.addEventListener('resize', function() {
        if (window.innerWidth > 992 && sidebar.classList.contains('active')) {
            closeSidebar();
        }
    });
});


