package cl.duoc.tratohecho.domain.model

// Opción que se muestra en un selector: el valor que usa la lógica y el texto que llega de la API
data class OpcionLista<T>(val valor: T, val etiqueta: String, val descripcion: String = "")
