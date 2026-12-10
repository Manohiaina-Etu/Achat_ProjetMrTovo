document.addEventListener('click', event => {
    const opener = event.target.closest('[data-open]');
    if (opener) { event.preventDefault(); document.getElementById(opener.dataset.open)?.showModal(); }
    const closer = event.target.closest('dialog .x');
    if (closer) closer.closest('dialog').close();
    const toggle = event.target.closest('[data-toggle]');
    if (toggle) { const panel = document.getElementById(toggle.dataset.toggle); if(panel) panel.style.display = panel.style.display === "none" ? "block" : "none"; }
});
