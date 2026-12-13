document.addEventListener('click', e => {
  const add=e.target.closest('[data-add]');
  const remove=e.target.closest('[data-remove]');
  const reindex=body => body.querySelectorAll('tr').forEach((row,index) => row.querySelectorAll('[name]').forEach(input => { input.name=input.name.replace(/lignes\[\d+\]/,'lignes['+index+']'); if(input.id) input.id=input.name.replace(/[^a-zA-Z0-9]/g,'_'); }));
  if(add) { const form=add.closest('form'); const body=form.querySelector('[data-lines] tbody'); const tpl=form.querySelector('template[data-row]'); const row=body.lastElementChild?.cloneNode(true) || tpl?.content.firstElementChild.cloneNode(true); if(row) {row.querySelectorAll('input').forEach(i => i.value=''); body.appendChild(row); reindex(body);} }
  if(remove) {const body=remove.closest('tbody'); if(body.children.length>1 || remove.closest('form').querySelector('template[data-row]')) {remove.closest('tr').remove();reindex(body);} }
  const open=e.target.closest('[data-open]'); if(open) document.getElementById(open.dataset.open)?.showModal();
  const close=e.target.closest('[data-close]'); if(close) close.closest('dialog').close();
});

const currentPath = location.pathname.replace(/\/$/, '') || '/';
const navLinks = [...document.querySelectorAll('.side > div > a')];
const section = navLinks.filter(link => currentPath === link.pathname || currentPath.startsWith(link.pathname + '/'))
  .sort((a, b) => b.pathname.length - a.pathname.length)[0];
if (section) section.setAttribute('aria-current', section.pathname === currentPath ? 'page' : 'location');
for (const link of navLinks) {
  const paths = {
    add: 'M8 3v10M3 8h10',
    box: 'M2 5l6-3 6 3v7l-6 3-6-3z M2 5l6 3 6-3M8 8v7',
    check: 'M3 8l3 3 7-7',
    doc: 'M4 2h6l3 3v9H4z M7 7h3M7 10h3'
  };
  const path = /ajouter|nouve|creer/.test(link.pathname) ? paths.add
    : /stock|livraison|reception|retour/.test(link.pathname) ? paths.box
    : /validation/.test(link.pathname) ? paths.check : paths.doc;
  const icon = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
  icon.setAttribute('viewBox', '0 0 16 16');
  icon.setAttribute('class', 'nav-icon');
  icon.setAttribute('aria-hidden', 'true');
  const stroke = document.createElementNS(icon.namespaceURI, 'path');
  stroke.setAttribute('d', path);
  icon.append(stroke);
  link.prepend(icon);
}
for (const table of document.querySelectorAll('main table')) {
  const columns = table.tHead?.rows[0]?.cells ?? [];
  for (const [index, head] of Array.from(columns).entries()) {
    if (!/^(total|montant|prix|quantit|ttc|ht\b|tva|payé|solde|reste à|trop-perçu)/i.test(head.textContent.trim())) continue;
    head.classList.add('numeric');
    for (const body of table.tBodies) for (const row of body.rows) {
      if (row.cells[index]?.colSpan === 1) row.cells[index].classList.add('numeric');
    }
  }
}
const art = document.querySelector('.access-art');
if (art && matchMedia('(pointer:fine) and (prefers-reduced-motion:no-preference)').matches) {
  art.addEventListener('pointermove', event => {
    const rect = art.getBoundingClientRect();
    art.style.setProperty('--scene-x', ((event.clientX - rect.left) / rect.width - .5) * 15 + 'px');
    art.style.setProperty('--scene-y', ((event.clientY - rect.top) / rect.height - .5) * 12 + 'px');
  });
  art.addEventListener('pointerleave', () => {
    art.style.removeProperty('--scene-x');
    art.style.removeProperty('--scene-y');
  });
}

const ariary = new Intl.NumberFormat('fr', {minimumFractionDigits: 2, maximumFractionDigits: 2});
const montantAr = value => ariary.format(value) + ' Ar';

for (const form of document.querySelectorAll('[data-payment-preview]')) {
  const facture = form.elements.factureId;
  const montant = form.elements.montantPaye;
  const render = () => {
    const option = facture.selectedOptions[0];
    form.querySelector('fieldset').hidden = !option?.value;
    if (!option?.value) return;
    montant.max = option.dataset.reste;
    const valeur = montant.valueAsNumber || 0;
    const totaux = {...option.dataset, montant: valeur,
      nouveauPaye: Number(option.dataset.paye) + valeur,
      nouveauReste: Math.max(0, Number(option.dataset.reste) - valeur)};
    for (const field of form.querySelectorAll('[data-preview]')) {
      const key = field.dataset.preview;
      field.textContent = key === 'fournisseur' ? totaux[key] : montantAr(Number(totaux[key]));
    }
  };
  facture.addEventListener('change', render);
  montant.addEventListener('input', render);
  render();
}

for (const table of document.querySelectorAll('[data-line-preview]')) {
  const form = table.closest('form');
  const render = () => {
    let ht = 0;
    let tva = 0;
    for (const ligne of table.querySelectorAll('[data-prix]')) {
      const quantite = ligne.querySelector('[name=quantites]').valueAsNumber || 0;
      const montant = quantite * Number(ligne.dataset.prix);
      const taxe = montant * Number(ligne.dataset.tva) / 100;
      ht += montant;
      tva += taxe;
      const totaux = {ht: montant, tva: taxe, ttc: montant + taxe};
      for (const cell of ligne.querySelectorAll('[data-ligne-total]')) {
        cell.textContent = montantAr(totaux[cell.dataset.ligneTotal]);
      }
    }
    const base = form.querySelector('[data-net-avoir]');
    const totaux = {ht, tva, ttc: ht + tva,
      net: base ? Math.max(0, Number(base.dataset.netAvoir) - ht - tva) : 0};
    for (const field of form.querySelectorAll('[data-total]')) {
      field.textContent = montantAr(totaux[field.dataset.total]);
    }
  };
  table.addEventListener('input', render);
  render();
}
