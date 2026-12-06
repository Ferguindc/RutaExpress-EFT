package com.rutaexpress.notify.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class NotifyListenerTests {
    @Test
    void registraOrigenCausaYCodigoDesdeLaDlq(CapturedOutput output) {
        var props = new MessageProperties();
        props.setConsumerQueue("q.cmd.email.dlq");
        props.setHeader("x-death", List.of(Map.of("queue", "q.cmd.email", "reason", "rejected")));
        var listener = new NotifyListener(new ObjectMapper());
        listener.deadLetter(new Message("{\"codigoSeguimiento\":\"REX-EFT\"}".getBytes(StandardCharsets.UTF_8), props));
        assertThat(output.getAll()).contains("DLQ cola=q.cmd.email.dlq origen=q.cmd.email causa=rejected codigo=REX-EFT");
    }
}
