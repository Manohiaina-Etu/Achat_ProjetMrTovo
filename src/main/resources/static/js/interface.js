document.addEventListener('click', e => {
  const add=e.target.closest('[data-add]');
  const remove=e.target.closest('[data-remove]');
  const reindex=body => body.querySelectorAll('tr').forEach((row,index) => row.querySelectorAll('[name]').forEach(input => { input.name=input.name.replace(/lignes\[\d+\]/,'lignes['+index+']'); if(input.id) input.id=input.name.replace(/[^a-zA-Z0-9]/g,'_'); }));
  if(add) { const form=add.closest('form'); const body=form.querySelector('[data-lines] tbody'); const tpl=form.querySelector('template[data-row]'); const row=body.lastElementChild?.cloneNode(true) || tpl?.content.firstElementChild.cloneNode(true); if(row) {row.querySelectorAll('input').forEach(i => i.value=''); body.appendChild(row); reindex(body);} }
  if(remove) {const body=remove.closest('tbody'); if(body.children.length>1 || remove.closest('form').querySelector('template[data-row]')) {remove.closest('tr').remove();reindex(body);} }
  const open=e.target.closest('[data-open]'); if(open) document.getElementById(open.dataset.open)?.showModal();
  const close=e.target.closest('[data-close]'); if(close) close.closest('dialog').close();
});
