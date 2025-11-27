document.addEventListener("DOMContentLoaded", () => {

    const cards = document.querySelectorAll(".testimonial-card");

    cards.forEach(card => {

        card.addEventListener("mouseenter", () => {
            // Add highlight to hovered card
            card.classList.add("active-hover");

            // Dim all other cards
            cards.forEach(other => {
                if (other !== card) {
                    other.classList.add("dimmed");
                }
            });
        });

        card.addEventListener("mouseleave", () => {
            // Remove highlight
            card.classList.remove("active-hover");

            // Remove dimming
            cards.forEach(other => {
                other.classList.remove("dimmed");
            });
        });

    });

});




