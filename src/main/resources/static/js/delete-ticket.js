
document.addEventListener("DOMContentLoaded", () => {

    const deleteButton = document.getElementById("delete-ticket-btn");

    if (!deleteButton) {
        return;
    }

    deleteButton.addEventListener("click", async () => {

        const ticketId = deleteButton.dataset.ticketId;

        const confirmed = confirm(
            "Are you sure you want to delete this ticket?"
        );

        if (!confirmed) {
            return;
        }

        try {
            const response = await fetch(`/api/tickets/${ticketId}`, {
                method: "DELETE"
            });

            if (!response.ok) {
                throw new Error("Failed to delete ticket.");
            }

            window.location.href = "/tickets";

        } catch (error) {
            alert(error.message);
        }
    });
});
