package com.gestion.inventaire.infrastructure.acl;

import com.gestion.inventaire.infrastructure.persistence.entity.ProduitRefEntity;
import com.gestion.inventaire.infrastructure.persistence.mapper.ProduitRefMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;


@Component
@RequiredArgsConstructor
@Slf4j
public class CatalogueACL {
    private final ProduitRefMapper produitRefMapper;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "catalogue-produit-cree-v1", groupId = "inventaire-acl")
    public void onProduitCree(ConsumerRecord<String, String> record) {
        try {
            var payload = objectMapper.readValue(record.value(), Map.class);
            var ref = new ProduitRefEntity();
            ref.setId(java.util.UUID.fromString((String) payload.get("produitId")));
            ref.setReference((String) ((Map) payload.get("reference")).get("valeur"));
            ref.setNom("Produit " + ref.getReference());
            ref.setUnite("piece");
            produitRefMapper.upsert(ref);
            log.info("ACL Catalogue -> Inventaire: produit synced {}", ref.getId());
        } catch (Exception e) {
            log.error("Erreur ACL CatalogueACL", e);
        }
    }
}
