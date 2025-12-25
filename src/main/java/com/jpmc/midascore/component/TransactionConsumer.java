package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.foundation.Incentive; // Ensure you created this class
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate; // Added this import

@Component
public class TransactionConsumer {
    private final DatabaseConduit databaseConduit;

    public TransactionConsumer(DatabaseConduit databaseConduit) {
        this.databaseConduit = databaseConduit;
    }

    @KafkaListener(topics = "${general.kafka-topic}", groupId = "midas-core")
    public void listen(Transaction transaction) {
        UserRecord sender = databaseConduit.findById(transaction.getSenderId());
        UserRecord recipient = databaseConduit.findById(transaction.getRecipientId());

        if (sender != null && recipient != null && sender.getBalance() >= transaction.getAmount()) {

            // --- STEP 3: THE REST CALL ---
            String url = "http://localhost:8080/incentive";
            RestTemplate restTemplate = new RestTemplate();
            Incentive response = restTemplate.postForObject(url, transaction, Incentive.class);
            float incentiveAmount = (response != null) ? response.getAmount() : 0;

            // --- STEP 4: THE UPDATED MATH ---
            sender.setBalance(sender.getBalance() - transaction.getAmount());
            // Added incentiveAmount to the recipient only
            recipient.setBalance(recipient.getBalance() + transaction.getAmount() + incentiveAmount);

            // Save users
            databaseConduit.save(sender);
            databaseConduit.save(recipient);

            // Save record (Update your TransactionRecord constructor if needed to include incentive)
            TransactionRecord record = new TransactionRecord(sender, recipient, transaction.getAmount(), incentiveAmount);
            databaseConduit.saveTransaction(record);
        }
    }
}