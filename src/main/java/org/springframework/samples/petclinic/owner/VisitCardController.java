package org.springframework.samples.petclinic.owner;

import org.springframework.http.HttpStatus;
import org.springframework.samples.petclinic.billing.ServiceItem;
import org.springframework.samples.petclinic.billing.ServiceItemRepository;
import org.springframework.samples.petclinic.billing.VisitCostCalculator;
import org.springframework.samples.petclinic.billing.VisitLine;
import org.springframework.samples.petclinic.billing.VisitLineForm;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

/**
 * Visit card: shows the services of a visit with their cost and adds new ones.
 */
@Controller
class VisitCardController {

	private static final String VIEW = "pets/visitCard";

	private static final String PATH = "/owners/{ownerId}/pets/{petId}/visits/{visitId}";

	private final OwnerRepository owners;

	private final ServiceItemRepository services;

	VisitCardController(OwnerRepository owners, ServiceItemRepository services) {
		this.owners = owners;
		this.services = services;
	}

	@InitBinder("visitLineForm")
	void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setAllowedFields("serviceId", "quantity");
	}

	@GetMapping(PATH)
	String showCard(@PathVariable("ownerId") int ownerId, @PathVariable("petId") int petId,
			@PathVariable("visitId") int visitId, Model model) {
		Owner owner = findOwner(ownerId);
		Pet pet = findPet(owner, petId);
		fill(model, owner, pet, findVisit(pet, visitId));
		model.addAttribute("visitLineForm", new VisitLineForm());
		return VIEW;
	}

	@PostMapping(PATH + "/lines")
	String addLine(@PathVariable("ownerId") int ownerId, @PathVariable("petId") int petId,
			@PathVariable("visitId") int visitId, @Valid @ModelAttribute("visitLineForm") VisitLineForm form,
			BindingResult result, Model model) {
		Owner owner = findOwner(ownerId);
		Pet pet = findPet(owner, petId);
		Visit visit = findVisit(pet, visitId);

		ServiceItem service = null;
		if (form.getServiceId() != null) {
			service = this.services.findById(form.getServiceId()).orElse(null);
			if (service == null) {
				result.rejectValue("serviceId", "notFound");
			}
		}
		if (result.hasErrors()) {
			fill(model, owner, pet, visit);
			return VIEW;
		}

		visit.addLine(new VisitLine(service, form.getQuantity()));
		this.owners.save(owner);
		return "redirect:/owners/{ownerId}/pets/{petId}/visits/{visitId}";
	}

	private void fill(Model model, Owner owner, Pet pet, Visit visit) {
		model.addAttribute("owner", owner);
		model.addAttribute("pet", pet);
		model.addAttribute("visit", visit);
		model.addAttribute("total", VisitCostCalculator.total(visit.getLines()));
		model.addAttribute("services", this.services.findAllByOrderByNameAsc());
	}

	private Owner findOwner(int ownerId) {
		return this.owners.findById(ownerId).orElseThrow(VisitCardController::notFound);
	}

	private static Pet findPet(Owner owner, int petId) {
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw notFound();
		}
		return pet;
	}

	private static Visit findVisit(Pet pet, int visitId) {
		return pet.getVisits()
			.stream()
			.filter(visit -> visit.getId() != null && visit.getId() == visitId)
			.findFirst()
			.orElseThrow(VisitCardController::notFound);
	}

	private static ResponseStatusException notFound() {
		return new ResponseStatusException(HttpStatus.NOT_FOUND);
	}

}
