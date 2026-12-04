// Llena el modal unificado de categorías: vacío para agregar o con los datos de la categoría para editar
document.getElementById('categoriaModal').addEventListener('show.bs.modal', function (event) {
    const boton = event.relatedTarget;
    const modo = boton.getAttribute('data-modo');
    const header = document.getElementById('categoriaModalHeader');

    document.getElementById('categoriaModalTitulo').textContent = boton.getAttribute('data-titulo');
    document.getElementById('categoriaForm').reset();

    if (modo === 'editar') {
        header.className = 'modal-header bg-lila';
        document.getElementById('categoriaId').value = boton.getAttribute('data-id');
        document.getElementById('categoriaNombre').value = boton.getAttribute('data-nombre');
        document.getElementById('categoriaDescripcion').value = boton.getAttribute('data-descripcion') || '';
        document.getElementById('categoriaActivo').checked = boton.getAttribute('data-activo') === 'true';
    } else {
        header.className = 'modal-header bg-rosa';
        document.getElementById('categoriaId').value = '';
        document.getElementById('categoriaActivo').checked = true;
    }
});
