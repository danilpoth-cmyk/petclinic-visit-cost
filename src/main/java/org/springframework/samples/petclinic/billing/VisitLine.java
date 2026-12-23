package org.springframework.samples.petclinic.billing;

import java.math.BigDecimal;

import org.springframework.samples.petclinic.model.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * A service rendered during a visit. The name and price are copied from the catalogue at
 * the moment of creation, so later catalogue changes do not affect the line.
 */
@Entity
@Table(name = "visit_lines")
public class VisitLine extends BaseEntity implements PricedLine {

	@ManyToOne(optional = false)
	@JoinColumn(name = "service_item_id")
	private ServiceItem serviceItem;

	private String serviceName;

	private BigDecimal unitPrice;

	private Integer quantity;

	protected VisitLine() {
	}

	public VisitLine(ServiceItem serviceItem, int quantity) {
		// validates both the price and the quantity
		VisitCostCalculator.lineCost(serviceItem.getPrice(), quantity);
		this.serviceItem = serviceItem;
		this.serviceName = serviceItem.getName();
		this.unitPrice = serviceItem.getPrice();
		this.quantity = quantity;
	}

	public ServiceItem getServiceItem() {
		return this.serviceItem;
	}

	public String getServiceName() {
		return this.serviceName;
	}

	@Override
	public BigDecimal getUnitPrice() {
		return this.unitPrice;
	}

	@Override
	public Integer getQuantity() {
		return this.quantity;
	}

	public BigDecimal getCost() {
		return VisitCostCalculator.lineCost(this.unitPrice, this.quantity);
	}

}
