package com.pedidos360.catalog;

import com.pedidos360.catalog.repository.ServicioEnvioRepository;
import com.pedidos360.catalog.entity.ServicioEnvio;
import org.springframework.beans.factory.annotation.Autowired;
import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:ruta;MODE=Oracle",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.rabbitmq.username=guest", "spring.rabbitmq.password=guest",
    "spring.rabbitmq.listener.simple.auto-startup=false"
})
class MsPedidos360CatalogApplicationTests {

    @Autowired ServicioEnvioRepository repository;

    @Test
    void persisteCapacidadYEliminaServicio() {
        var servicio = new ServicioEnvio();
        servicio.setNombre("Express");
        servicio.setTarifa(1000.0);
        servicio.setCapacidadDisponible(3);
        var id = repository.saveAndFlush(servicio).getId();
        servicio.setCapacidadDisponible(2);
        repository.saveAndFlush(servicio);
        assertThat(repository.findById(id).orElseThrow().getCapacidadDisponible()).isEqualTo(2);
        repository.deleteById(id);
        assertThat(repository.findById(id)).isEmpty();
    }
}
