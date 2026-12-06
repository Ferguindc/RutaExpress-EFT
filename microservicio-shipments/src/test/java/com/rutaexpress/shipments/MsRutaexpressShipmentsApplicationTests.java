package com.rutaexpress.shipments;

import com.rutaexpress.shipments.repository.EnvioRepository;
import com.rutaexpress.shipments.entity.Envio;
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
class MsRutaexpressShipmentsApplicationTests {

    @Autowired EnvioRepository repository;

    @Test
    void consultaPedidosPorCorreoSinDistinguirMayusculas() {
        for (String email : java.util.List.of("cliente@demo.cl", "otro@demo.cl")) {
            var envio = new Envio();
            envio.setCodigoSeguimiento("REX-" + email);
            envio.setClienteEmail(email);
            envio.setServicioId(1L);
            repository.saveAndFlush(envio);
        }
        assertThat(repository.findByClienteEmailIgnoreCase("CLIENTE@demo.cl"))
                .extracting(Envio::getClienteEmail).containsExactly("cliente@demo.cl");
    }
}
