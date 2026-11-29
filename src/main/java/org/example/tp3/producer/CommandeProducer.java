package org.example.tp3.producer;

import org.example.tp3.model.Commande;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Service
public class CommandeProducer {

    private static final Logger log =
            LoggerFactory.getLogger(CommandeProducer.class);

    private final JmsTemplate queueTemplate;
    private final JmsTemplate topicTemplate;

    private final String queueName;
    private final String topicName;

    public CommandeProducer(
            @Qualifier("queueJmsTemplate") JmsTemplate queueTemplate,
            @Qualifier("topicJmsTemplate") JmsTemplate topicTemplate,
            @Value("${app.queue.commandes}") String queueName,
            @Value("${app.topic.notifications}") String topicName) {

        this.queueTemplate = queueTemplate;
        this.topicTemplate = topicTemplate;
        this.queueName = queueName;
        this.topicName = topicName;
    }

    public void envoyerCommande(Commande commande) {

        log.info("Envoi sur la queue {} : {}", queueName, commande);

        queueTemplate.convertAndSend(queueName, commande);
    }

    public void envoyerNotification(String texte) {

        log.info("Publication sur le topic {} : {}", topicName, texte);

        topicTemplate.convertAndSend(topicName, texte);
    }
}