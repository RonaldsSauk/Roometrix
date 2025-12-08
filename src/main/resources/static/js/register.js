/**
 * Registration form validation
 */

document.addEventListener('DOMContentLoaded', function() {
    const registerForm = document.getElementById('registerForm');

    if (registerForm) {
        registerForm.addEventListener('submit', function(event) {
            var password = document.getElementById('password').value;
            var confirmPassword = document.getElementById('confirmPassword').value;
            var errorDiv = document.getElementById('passwordMismatchError');

            if (password !== confirmPassword) {
                event.preventDefault();
                errorDiv.style.display = 'block';
                return false;
            } else {
                errorDiv.style.display = 'none';
            }
        });
    }

    const confirmPasswordField = document.getElementById('confirmPassword');
    if (confirmPasswordField) {
        confirmPasswordField.addEventListener('input', function() {
            var errorDiv = document.getElementById('passwordMismatchError');
            if (errorDiv) {
                errorDiv.style.display = 'none';
            }
        });
    }
});

