package io.github.hoangduoc0603.commercehub.hello.application;

import java.util.Optional;
import java.util.UUID;

import io.github.hoangduoc0603.commercehub.hello.application.port.out.GreetingRepository;
import io.github.hoangduoc0603.commercehub.hello.application.port.out.IdGenerator;
import io.github.hoangduoc0603.commercehub.hello.domain.Greeting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

// Use case của hello. Chỉ phụ thuộc port (interface), không import adapter (arc42 5.2).
// Không @Transactional: mỗi thao tác là một câu SQL, autocommit là đủ. Use case ghi nhiều bảng ở G1 mới cần.
@Service
public class GreetingService {

    private static final Logger log = LoggerFactory.getLogger(GreetingService.class);

    private final GreetingRepository greetings;
    private final IdGenerator ids;

    // Một constructor: Spring tự tiêm, không cần @Autowired.
    public GreetingService(GreetingRepository greetings, IdGenerator ids) {
        this.greetings = greetings;
        this.ids = ids;
    }

    public Greeting create(String name) {
        Greeting created = greetings.insert(ids.next(), name);
        // Một dòng INFO cho mỗi lời chào tạo ra (G0-30): log mang traceId của request (MDC), nên từ trace trên Tempo
        // tìm được dòng log trên Loki và ngược lại. Chỉ ghi id, KHÔNG ghi name: dữ liệu người dùng không vào log (N11).
        log.info("Greeting created id={}", created.id());
        return created;
    }

    public Optional<Greeting> get(UUID id) {
        return greetings.findById(id);
    }
}