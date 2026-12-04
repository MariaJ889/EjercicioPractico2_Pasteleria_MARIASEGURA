// Llena el modal de usuarios para agregar o editar un usuario
const usuarioModal = document.getElementById('usuarioModal');

if (usuarioModal) {
    usuarioModal.addEventListener('show.bs.modal', function (event) {
        const boton = event.relatedTarget;
        const modo = boton.getAttribute('data-modo');
        const editando = modo === 'editar';
        const formulario = document.getElementById('usuarioForm');
        const header = document.getElementById('usuarioModalHeader');

        formulario.reset();
        document.getElementById('usuarioModalTitulo').textContent = boton.getAttribute('data-titulo');
        header.className = editando ? 'modal-header bg-lila' : 'modal-header bg-rosa';
        document.getElementById('usuarioPassword').required = !editando;

        if (editando) {
            document.getElementById('usuarioId').value = boton.getAttribute('data-id');
            document.getElementById('usuarioUsername').value = boton.getAttribute('data-username');
            document.getElementById('usuarioCorreo').value = boton.getAttribute('data-correo');
            document.getElementById('usuarioNombre').value = boton.getAttribute('data-nombre');
            document.getElementById('usuarioApellidos').value = boton.getAttribute('data-apellidos');
            document.getElementById('usuarioActivo').checked = boton.getAttribute('data-activo') === 'true';

            const rolesSeleccionados = Array.from(
                boton.closest('tr').querySelectorAll('.usuarioRolId'),
                rol => rol.textContent.trim()
            );
            document.querySelectorAll('.usuarioRolCheck').forEach(function (check) {
                check.checked = rolesSeleccionados.includes(check.value);
            });
        } else {
            document.getElementById('usuarioId').value = '';
            document.getElementById('usuarioActivo').checked = true;
            document.querySelectorAll('.usuarioRolCheck').forEach(check => check.checked = false);
        }
    });
}
