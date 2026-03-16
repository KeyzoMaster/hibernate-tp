package dev.lemzo.hibernatic;

import java.util.Optional;

import dev.lemzo.hibernatic.domain.Person;
import dev.lemzo.hibernatic.service.PersonService;

public class Main {

	public static void main(String[] args) {
		PersonService personService = new PersonService();

		// Create
		System.out.println("Creating new persons...");
		Person person1 = personService.create("Doudou", "Diouf");
		personService.save(person1);
		System.out.println("Saved: " + person1);

		Person person2 = personService.create("Fallou", "Fall");
		personService.save(person2);
		System.out.println("Saved: " + person2);

		// Read all
		System.out.println("\nRetrieving all persons:");
		personService.findAll().stream().forEach(System.out::println);

		// Read by ID
		System.out.println("\nRetrieving person with ID " + person1.getId() + ":");
		Optional<Person> foundPersonOptional = personService.findById(person1.getId());
		foundPersonOptional.ifPresent(p -> System.out.println("Found: " + p));

		// Update
		System.out.println("\nUpdating person with ID " + person2.getId() + "...");
		Optional<Person> person2Optional = personService.findById(person2.getId());
		person2Optional.ifPresent(p -> {
			p.setLastName("Faye");
			personService.update(p);
			System.out.println("Updated: " + p);
		});

		// Verify update
		System.out.println("\nRetrieving all persons after update:");
		personService.findAll().stream().forEach(System.out::println);

		// Delete
		System.out.println("\nDeleting person with ID " + person1.getId() + "...");
		personService.delete(person1.getId());
		System.out.println("Person with ID " + person1.getId() + " deleted.");

		// Verify deletion
		System.out.println("\nRetrieving all persons after deletion:");
		personService.findAll().stream().forEach(System.out::println);

		personService.close();
		System.out.println("\nDemonstration completed.");
	}
}
