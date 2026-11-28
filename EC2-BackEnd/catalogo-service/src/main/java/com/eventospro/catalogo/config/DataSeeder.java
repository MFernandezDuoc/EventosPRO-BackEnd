package com.eventospro.catalogo.config;

import com.eventospro.catalogo.domain.Categoria;
import com.eventospro.catalogo.domain.Orden;
import com.eventospro.catalogo.domain.OrdenItem;
import com.eventospro.catalogo.domain.Producto;
import com.eventospro.catalogo.repository.CategoriaRepository;
import com.eventospro.catalogo.repository.OrdenRepository;
import com.eventospro.catalogo.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final OrdenRepository ordenRepository;

    public DataSeeder(ProductoRepository productoRepository,
                      CategoriaRepository categoriaRepository,
                      OrdenRepository ordenRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.ordenRepository = ordenRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categoriaRepository.count() == 0) {
            categoriaRepository.saveAll(List.of(
                    new Categoria("CAT-01", "CAT-01", "Salones", "Espacios para eventos"),
                    new Categoria("CAT-02", "CAT-02", "Servicios", "Servicios adicionales"),
                    new Categoria("CAT-03", "CAT-03", "Bodas", "Eventos matrimoniales"),
                    new Categoria("CAT-04", "CAT-04", "Corporativos", "Eventos empresariales")
            ));
        }

        if (productoRepository.count() == 0) {
            productoRepository.saveAll(List.of(
                    new Producto("SL001", "SL001", "Salón Principal",
                            "Ideal para congresos, ferias y grandes eventos corporativos.",
                            1200000L, 100, "Salones", "salon", 500,
                            "Proyector, Sonido, Pantalla LED", "/img/salon-default.jpg", false, true),
                    new Producto("SL002", "SL002", "Salón Ejecutivo",
                            "Diseñado para reuniones directivas y presentaciones privadas.",
                            350000L, 100, "Salones", "salon", 50,
                            "Proyector, Sonido, Videoconferencia", "/img/salon-default.jpg", false, true),
                    new Producto("SL003", "SL003", "Salón de Seminarios",
                            "Perfecto para capacitaciones, talleres y charlas académicas.",
                            500000L, 100, "Salones", "salon", 120,
                            "Proyector, Sonido, Pizarra", "/img/salon-default.jpg", false, true),
                    new Producto("SL004", "SL004", "Salón de Bodas",
                            "Especialmente acondicionado para galas, matrimonios y banquetes.",
                            750000L, 100, "Salones", "salon", 200,
                            "Sonido, Iluminación", "/img/salon-default.jpg", false, true),
                    new Producto("SL005", "SL005", "Salón de Exposiciones",
                            "Amplio espacio multipropósito para muestras artísticas y comercialización.",
                            850000L, 100, "Salones", "salon", 300,
                            "Proyector, Sonido, Pantallas", "/img/salon-default.jpg", false, true)
            ));
        }

        if (ordenRepository.count() == 0) {
            List<OrdenItem> items1001 = List.of(
                    new OrdenItem("SL001", "Salón Principal", 1, 1200000L),
                    new OrdenItem("SE001", "Catering", 250, 15000L));
            List<OrdenItem> items1002 = List.of(
                    new OrdenItem("SL004", "Salón de Bodas", 1, 750000L),
                    new OrdenItem("SE004", "Decoración", 1, 200000L));

            ordenRepository.saveAll(List.of(
                    new Orden("BO-1001", LocalDate.of(2026, 10, 20), "TechCorp Chile",
                            "contacto@techcorp.cl", calcularTotal(items1001), "Pagado",
                            "Av. Providencia 1234, Santiago", items1001),
                    new Orden("BO-1002", LocalDate.of(2026, 10, 21), "María González",
                            "maria.gonzalez@mail.cl", calcularTotal(items1002), "Pendiente",
                            "Calle Los Aromos 45, Viña del Mar", items1002)
            ));
        }
    }

    private long calcularTotal(List<OrdenItem> items) {
        return items.stream().mapToLong(item -> item.getPrecio() * (long) item.getCantidad()).sum();
    }
}
