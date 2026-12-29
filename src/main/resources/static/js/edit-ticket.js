
document.addEventListener("DOMContentLoaded", function () {

    const editTicketForm = document.getElementById("editTicketForm");
    const ticketId = editTicketForm.dataset.ticketId;

    editTicketForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const updatedTicket = {
            title: document.getElementById("title").value.trim(),
            description: document.getElementById("description").value.trim(),
            category: document.getElementById("category").value.trim(),
            priority: document.getElementById("priority").value
        };

        try {
            const response = await fetch(`/api/tickets/${ticketId}`, {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(updatedTicket)
            });

            if (!response.ok) {
                const errorData = await response.json();
                throw new Error(errorData.error || "Failed to update ticket");
            }

            alert("Ticket updated successfully!");
            window.location.href = `/tickets/${ticketId}`;

        } catch (error) {
            console.error("Ticket update error:", error);
            alert(error.message);
        }
    });
});
