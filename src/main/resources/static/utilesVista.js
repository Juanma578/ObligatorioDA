(function() {
  const dialogoHTML = `
    <div id="mensajeDlg" class="dialogo">
      <div class="contenido-dialogo">
        <p id="textoMensaje">Mensaje aqui</p>
        <div class="botones">
          <button id="botonAceptar" type="button">Aceptar</button>
        </div>
      </div>
    </div>
  `;

  const estiloCSS = `
    .dialogo {
      display: none;
      position: fixed;
      inset: 0;
      background-color: rgba(0, 0, 0, 0.5);
      z-index: 1000;
      justify-content: center;
      align-items: center;
    }
    .contenido-dialogo {
      background-color: #fff;
      border-radius: 8px;
      padding: 20px;
      width: 80%;
      max-width: 400px;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
      text-align: center;
    }
    .botones {
      display: flex;
      justify-content: center;
      gap: 12px;
    }
    .botones button {
      padding: 10px 20px;
      background-color: #2563eb;
      color: white;
      border: none;
      border-radius: 6px;
      cursor: pointer;
    }
  `;

  const styleSheet = document.createElement("style");
  styleSheet.type = "text/css";
  styleSheet.innerText = estiloCSS;
  document.head.appendChild(styleSheet);
  document.body.insertAdjacentHTML('beforeend', dialogoHTML);

  window.cerrarDialogoMensaje = function() {
    document.getElementById('mensajeDlg').style.display = 'none';
  };

  window.mostrarMensaje = function(textoMensaje) {
    return new Promise((resolve) => {
      document.getElementById('textoMensaje').textContent = textoMensaje;
      document.getElementById('mensajeDlg').style.display = 'flex';
      document.getElementById('botonAceptar').onclick = function() {
        cerrarDialogoMensaje();
        resolve();
      };
    });
  };

  window.serializarFormulario = function(formularioId) {
    const formulario = document.getElementById(formularioId);
    if (!formulario) {
      return {};
    }

    return Object.fromEntries(new FormData(formulario).entries());
  };
})();
