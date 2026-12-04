// Llena el modal unificado de postres: vacío para agregar o con los datos del postre para editar
document.getElementById('postreModal').addEventListener('show.bs.modal', function (event) {
    const boton = event.relatedTarget;
    const modo = boton.getAttribute('data-modo');
    const header = document.getElementById('postreModalHeader');

    document.getElementById('postreModalTitulo').textContent = boton.getAttribute('data-titulo');
    document.getElementById('postreForm').reset();

    if (modo === 'editar') {
        header.className = 'modal-header bg-lila';
        document.getElementById('postreId').value = boton.getAttribute('data-id');
        document.getElementById('postreCategoria').value = boton.getAttribute('data-categoria');
        document.getElementById('postreNombre').value = boton.getAttribute('data-nombre');
        document.getElementById('postreDescripcion').value = boton.getAttribute('data-descripcion') || '';
        document.getElementById('postrePrecio').value = boton.getAttribute('data-precio');
        document.getElementById('postreExistencias').value = boton.getAttribute('data-existencias');
        document.getElementById('postreActivo').checked = boton.getAttribute('data-activo') === 'true';
    } else {
        header.className = 'modal-header bg-rosa';
        document.getElementById('postreId').value = '';
        document.getElementById('postreActivo').checked = true;
    }
});
