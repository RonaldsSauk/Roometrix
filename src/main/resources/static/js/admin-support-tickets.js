/**
 * Admin Support Tickets Page Scripts
 * Modal handling for ticket responses
 */

/**
 * Opens the respond modal with ticket data
 * @param {HTMLElement} button - The button element with ticket data attributes
 */
function openRespondModal(button) {
    const id = button.dataset.id;
    const subject = button.dataset.subject;
    const email = button.dataset.email;
    const description = button.dataset.description;

    document.getElementById('modalTicketId').textContent = id;
    document.getElementById('modalTicketSubject').textContent = subject;
    document.getElementById('modalTicketEmail').textContent = email;
    document.getElementById('modalTicketDescription').textContent = description;
    document.getElementById('respondForm').action = '/admin/support-tickets/' + id + '/respond';
    document.getElementById('responseMessage').value = '';
    document.getElementById('markResolved').checked = false;

    const modal = new bootstrap.Modal(document.getElementById('respondModal'));
    modal.show();
}

