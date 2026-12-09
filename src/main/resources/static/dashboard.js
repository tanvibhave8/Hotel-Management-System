document.querySelectorAll('[data-record]').forEach((row) => {
    row.addEventListener('click', (event) => {
        if (!event.target.closest('a, button') && !window.getSelection()?.toString()) {
            window.location.assign(row.querySelector('[data-detail]').href);
        }
    });
});

document.querySelector('[data-confirm-delete]')?.addEventListener('submit', (event) => {
    if (!window.confirm('Delete this record?')) event.preventDefault();
});
