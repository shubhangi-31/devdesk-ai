
document.addEventListener("DOMContentLoaded", function () {

    const ticketForm = document.getElementById("ticketForm");
    const analyzeButton = document.getElementById("analyzeButton");

    // ------------------------------------
    // 1. Create Ticket
    // ------------------------------------

    ticketForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const ticket = {
            title: document.getElementById("title").value.trim(),
            description: document.getElementById("description").value.trim(),
            category: document.getElementById("category").value,
            priority: document.getElementById("priority").value
        };

        try {

            const response = await fetch("/api/tickets", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(ticket)
            });

            if (!response.ok) {
                const errorData = await response.json();
                throw new Error(
                    errorData.error || "Failed to create ticket"
                );
            }

            alert("Ticket created successfully!");

            window.location.href = "/dashboard";

        } catch (error) {

            console.error("Ticket creation error:", error);
            alert(error.message);

        }

    });


    // ------------------------------------
    // 2. Analyze Ticket using Gemini AI
    // ------------------------------------

    analyzeButton.addEventListener("click", async function () {

        const title = document.getElementById("title").value.trim();
        const description = document.getElementById("description").value.trim();

        if (!title || !description) {
            alert("Please enter ticket title and description first.");
            return;
        }

        analyzeButton.disabled = true;
        analyzeButton.innerHTML =
            '<span class="spinner-border spinner-border-sm me-2"></span>Analyzing...';

        try {

            const response = await fetch("/api/ai/tickets/analyze", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    title: title,
                    description: description
                })
            });

            if (!response.ok) {
                throw new Error("AI analysis failed. Please try again.");
            }

            const result = await response.json();

            // Populate category and priority dropdowns
            document.getElementById("category").value = result.category;
            document.getElementById("priority").value = result.priority;

            // Display AI recommendations
            document.getElementById("aiCategory").textContent =
                result.category;

            document.getElementById("aiPriority").textContent =
                result.priority;

            document.getElementById("aiReasoning").textContent =
                result.reasoning;

            document.getElementById("aiResult").style.display = "block";

        } catch (error) {

            console.error("AI analysis error:", error);
            alert(error.message);

        } finally {

            analyzeButton.disabled = false;

            analyzeButton.innerHTML =
                '<i class="bi bi-magic"></i> Analyze with AI';

        }

    });

});
