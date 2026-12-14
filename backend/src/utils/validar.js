// Validaciones comunes (RNF-09: validar datos también en el servidor).

// Convierte un parámetro de la URL en id entero positivo, o null si no es válido.
function idValido(valor) {
  const id = Number(valor);
  return Number.isInteger(id) && id > 0 ? id : null;
}

// Texto no vacío (después de quitar espacios) y con un largo máximo.
function textoValido(valor, min = 1, max = 200) {
  return typeof valor === 'string' && valor.trim().length >= min && valor.trim().length <= max;
}

// Fecha en formato AAAA-MM-DD (o vacía).
function fechaValida(valor) {
  if (valor === undefined || valor === null || valor === '') return true;
  return /^\d{4}-\d{2}-\d{2}$/.test(valor) && !Number.isNaN(Date.parse(valor));
}

function emailValido(valor) {
  return typeof valor === 'string' && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(valor.trim());
}

module.exports = { idValido, textoValido, fechaValida, emailValido };
