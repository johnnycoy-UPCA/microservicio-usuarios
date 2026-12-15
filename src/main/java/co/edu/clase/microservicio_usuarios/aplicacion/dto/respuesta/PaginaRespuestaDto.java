package co.edu.clase.microservicio_usuarios.aplicacion.dto.respuesta;

import java.util.List;

public class PaginaRespuestaDto<T> {

    private final List<T> contenido;
    private final int paginaActual;
    private final int tamanoPagina;
    private final long totalElementos;
    private final int totalPaginas;
    private final boolean primera;
    private final boolean ultima;

    public PaginaRespuestaDto(
            List<T> contenido,
            int paginaActual,
            int tamanoPagina,
            long totalElementos,
            int totalPaginas,
            boolean primera,
            boolean ultima) {

        this.contenido = List.copyOf(contenido);
        this.paginaActual = paginaActual;
        this.tamanoPagina = tamanoPagina;
        this.totalElementos = totalElementos;
        this.totalPaginas = totalPaginas;
        this.primera = primera;
        this.ultima = ultima;
    }

    public List<T> getContenido() {
        return contenido;
    }

    public int getPaginaActual() {
        return paginaActual;
    }

    public int getTamanoPagina() {
        return tamanoPagina;
    }

    public long getTotalElementos() {
        return totalElementos;
    }

    public int getTotalPaginas() {
        return totalPaginas;
    }

    public boolean isPrimera() {
        return primera;
    }

    public boolean isUltima() {
        return ultima;
    }
}