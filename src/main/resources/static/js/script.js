// Helper function to handle search form submission
async function handleSearch(formId, locationId, checkInId, budgetId) {
    const form = document.getElementById(formId);

    form.addEventListener('submit', async function(event) {
        event.preventDefault();

        const location = document.getElementById(locationId).value;
        const checkIn = document.getElementById(checkInId).value;
        const budget = document.getElementById(budgetId).value || 0;

        try {
            const response = await fetch('/api/accommodations/search', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ location, checkIn, budget: parseFloat(budget) }),
            });

            const modal = new bootstrap.Modal(document.getElementById('modal'));

            if (response.ok) {
                const accommodations = await response.json();
                let output = '<ul>';
                accommodations.forEach(acc => {
                    output += `<li>${acc.name} - ${acc.location} - ${acc.price} BDT - ${acc.available ? 'Available' : 'Unavailable'}</li>`;
                });
                output += '</ul>';
                document.getElementById('modalResults').innerHTML = output;
                modal.show();
            } else {
                document.getElementById('modalResults').innerHTML = `<p>Error fetching data. Status: ${response.status}</p>`;
                modal.show();
            }
        } catch (error) {
            document.getElementById('modalResults').innerHTML = `<p>Network error: ${error.message}</p>`;
            new bootstrap.Modal(document.getElementById('modal')).show();
        }
    });
}

// Initialize both forms if they exist on the page
if (document.getElementById('searchForm')) {
    handleSearch('searchForm', 'location', 'checkIn', 'budget');
}
if (document.getElementById('shelterSearchForm')) {
    handleSearch('shelterSearchForm', 'shelterLocation', 'shelterCheckIn', 'shelterBudget');
}

// Modal close button
document.querySelector('.close').addEventListener('click', function() {
    bootstrap.Modal.getInstance(document.getElementById('modal')).hide();
});

// Clicking outside modal closes it
window.addEventListener('click', function(event) {
    const modal = document.getElementById('modal');
    if (event.target === modal) {
        bootstrap.Modal.getInstance(modal).hide();
    }
});
