package org.example.tp3.consumer;

import jakarta.jms.Message;
import org.example.tp3.model.Commande;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class CommandeConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(CommandeConsumer.class);

    @JmsListener(destination = "${app.queue.commandes}")
    public void recevoirCommande(Commande commande) {

        log.info("Commande reçue : {}", commande);

        if (commande.getMontant().signum() < 0) {
            throw new IllegalArgumentException(
                    "Montant négatif interdit : " + commande.getId());
        }

        log.info("Commande {} traitée pour {}",
                commande.getId(), commande.getClient());
    }

    //@JmsListener(destination = "${app.queue.commandes}")
    public void recevoirCommande(Message message) {
        System.out.println("Message reçu : " + message);
    }

    @JmsListener(
            destination = "${app.topic.notifications}",
            containerFactory = "topicListenerFactory"
    )
    public void abonneEmail(String message) {

        log.info("[Abonné Email] a reçu : {}", message);
    }

    @JmsListener(
            destination = "${app.topic.notifications}",
            containerFactory = "topicListenerFactory"
    )
    public void abonneSms(String message) {

        log.info("[Abonné SMS] a reçu : {}", message);
    }
}