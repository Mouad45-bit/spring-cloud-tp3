package org.example.tp3.controller;

import org.example.tp3.model.Commande;
import org.example.tp3.producer.CommandeProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CommandeController {

    private final CommandeProducer producer;

    public CommandeController(CommandeProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/commandes")
    public ResponseEntity<String> creerCommande(
            @RequestBody Commande commande) {

        producer.envoyerCommande(commande);

        return ResponseEntity.accepted()
                .body("Commande envoyée : " + commande.getId());
    }

    @PostMapping("/notifications")
    public ResponseEntity<String> notifier(
            @RequestParam String message) {

        producer.envoyerNotification(message);

        return ResponseEntity.accepted()
                .body("Notification publiée");
    }
}