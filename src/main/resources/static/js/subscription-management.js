/**
 * Subscription Management - Modal handling
 */

document.addEventListener('DOMContentLoaded', function() {
    const downgradeModal = document.getElementById('downgradeModal');

    if (downgradeModal) {
        downgradeModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            const planId = button.getAttribute('data-plan-id');
            const planName = button.getAttribute('data-plan-name');

            document.getElementById('downgradePlanId').value = planId;
            document.getElementById('downgradePlanName').textContent = planName;
        });
    }
});

