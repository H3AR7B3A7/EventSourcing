package com.example.bank_axoncqrs.config;

import jakarta.persistence.EntityManager;
import org.axonframework.common.transaction.TransactionManager;
import org.axonframework.config.EventProcessingConfigurer;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.eventhandling.deadletter.jpa.JpaSequencedDeadLetterQueue;
import org.axonframework.eventsourcing.EventCountSnapshotTriggerDefinition;
import org.axonframework.eventsourcing.Snapshotter;
import org.axonframework.modelling.saga.repository.jpa.JpaSagaStore;
import org.axonframework.serialization.Serializer;
import org.axonframework.spring.eventsourcing.SpringAggregateSnapshotterFactoryBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class AxonConfig {

	// Use the Spring-aware snapshotter
	@Bean
	public SpringAggregateSnapshotterFactoryBean snapshotterFactory() {
		return new SpringAggregateSnapshotterFactoryBean();
	}

	// Snapshot every 50 events for the aggregate
	@Bean
	public EventCountSnapshotTriggerDefinition accountSnapshotTrigger(Snapshotter snapshotter) {
		return new EventCountSnapshotTriggerDefinition(snapshotter, 50);
	}

	// Persist tokens & DLQ in the same Postgres
	@Bean
	public JpaSagaStore jpaSagaStore(EntityManager entityManager, Serializer serializer) {
		return JpaSagaStore.builder()
				.entityManagerProvider(() -> entityManager)
				.serializer(serializer)
				.build();
	}

	@Bean
	public org.axonframework.eventhandling.tokenstore.jpa.JpaTokenStore tokenStore(
			jakarta.persistence.EntityManager entityManager,
			org.axonframework.serialization.Serializer serializer) {
		return org.axonframework.eventhandling.tokenstore.jpa.JpaTokenStore
				.builder()
				.entityManagerProvider(() -> entityManager)
				.serializer(serializer)
				.build();
	}

	// Dead-Letter Queue (DLQ) for the 'account-projectors' processing group
//	@Bean
//	public JpaSequencedDeadLetterQueue<EventMessage<?>> deadLetterQueue(
//			EntityManager em,
//			TransactionManager transactionManager) {
//		return JpaSequencedDeadLetterQueue.builder()
//				.processingGroup("account-projectors")  // required
//				.entityManagerProvider(() -> em)
//				.transactionManager(transactionManager) // <--- important!
//				.build();
//	}
//
//	@Autowired
//	public void configureDlq(EventProcessingConfigurer configurer,
//	                         EntityManager em,
//	                         TransactionManager transactionManager) {
//		configurer.registerDeadLetterQueue("account-projectors",
//				c -> JpaSequencedDeadLetterQueue.builder()
//						.entityManagerProvider(() -> em)
//						.transactionManager(transactionManager)
//						.build());
//	}
}
