package com.taskmanager.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test di base per verificare che l'applicazione Task Manager si avvii correttamente
 */
@SpringBootTest
class TaskManagerApplicationTests {

    /**
     * Verifica che il contesto dell'applicazione si carichi senza errori
     */
    @Test
    void contextLoads() {
        // Il test passa se Spring riesce a caricare il contesto applicativo
        // Verifica la correttezza della configurazione di base
    }
}
