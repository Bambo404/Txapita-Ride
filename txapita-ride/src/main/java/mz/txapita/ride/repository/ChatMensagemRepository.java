package mz.txapita.ride.repository;

import mz.txapita.ride.entity.ChatMensagem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatMensagemRepository extends JpaRepository<ChatMensagem, Long> {

    Page<ChatMensagem> findBySalaOrderByEnviadoEmDesc(String sala, Pageable pageable);

    Page<ChatMensagem> findAllByOrderByEnviadoEmDesc(Pageable pageable);
}
