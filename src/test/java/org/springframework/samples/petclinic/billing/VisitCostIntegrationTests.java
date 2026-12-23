package org.springframework.samples.petclinic.billing;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.Visit;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class VisitCostIntegrationTests {

	@Autowired
	private OwnerRepository owners;

	@Autowired
	private ServiceItemRepository services;

	@Autowired
	private EntityManager entityManager;

	@Test
	void savedLineKeepsOldPrice() {
		ServiceItem service = this.services.findAllByOrderByNameAsc().get(0);
		BigDecimal oldPrice = service.getPrice();

		Owner owner = this.owners.findById(6).orElseThrow();
		Visit visit = owner.getPet(7).getVisits().iterator().next();
		int visitId = visit.getId();
		visit.addLine(new VisitLine(service, 2));
		visit.addLine(new VisitLine(service, 3));
		this.owners.save(owner);
		this.entityManager.flush();

		service.setPrice(oldPrice.add(BigDecimal.TEN));
		this.services.save(service);
		this.entityManager.flush();
		this.entityManager.clear();

		Owner reloadedOwner = this.owners.findById(6).orElseThrow();
		assertThat(reloadedOwner.getPets()).hasSize(2);
		Visit reloaded = reloadedOwner.getPet(7)
			.getVisits()
			.stream()
			.filter(v -> v.getId() == visitId)
			.findFirst()
			.orElseThrow();
		assertThat(reloaded.getLines()).hasSize(2)
			.allSatisfy(line -> assertThat(line.getUnitPrice()).isEqualByComparingTo(oldPrice));
	}

}
