package mz.txapita.ride;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Classe principal do Txapita Ride.
 * Plataforma de mobilidade da Maxixe - Inhambane, Moçambique.
 *
 * @EnableScheduling -> permite tarefas agendadas (ex: expirar assinaturas à meia-noite)
 */
@SpringBootApplication
@EnableScheduling
public class TxapitaRideApplication {

    public static void main(String[] args) {
        SpringApplication.run(TxapitaRideApplication.class, args);
    }
}
