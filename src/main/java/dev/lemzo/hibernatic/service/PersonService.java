package dev.lemzo.hibernatic.service;

import dev.lemzo.hibernatic.domain.Person;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class PersonService implements AutoCloseable {

    private final SessionFactory sessionFactory;

    public PersonService() {
        try {
            this.sessionFactory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
        } catch (Throwable ex) {
            System.getLogger("PersonService").log(System.Logger.Level.ERROR, "SessionFactory creation failed", ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    private <R> R inSession(Function<Session, R> action) {
        try (var session = sessionFactory.openSession()) {
            return action.apply(session);
        } catch (Exception e) {
            throw new RuntimeException("Database operation failed", e);
        }
    }

    private void doInSession(Consumer<Session> action) {
        try (var session = sessionFactory.openSession()) {
            action.accept(session);
        } catch (Exception e) {
            throw new RuntimeException("Database operation failed", e);
        }
    }

    private void inTransaction(Consumer<Session> action) {
        doInSession(session -> {
            try {
                session.beginTransaction();
                action.accept(session);
                session.getTransaction().commit();
            } catch (Exception e) {
                Optional.ofNullable(session.getTransaction())
                        .filter(Transaction::isActive)
                        .ifPresent(Transaction::rollback);
                throw new RuntimeException("Transaction failed, rolled back", e);
            }
        });
    }

    public Person create(String firstName, String lastName) {
        var person = new Person();
        person.setFirstName(firstName);
        person.setLastName(lastName);
        return person;
    }

    public void save(Person person) {
        inTransaction(session -> session.persist(person));
    }

    public void update(Person person) {
        inTransaction(session -> session.merge(person));
    }

    public Optional<Person> findById(Long id) {
        return inSession(session -> Optional.ofNullable(session.find(Person.class, id)));
    }

    public List<Person> findAll() {
        return inSession(session -> 
            session.createQuery("FROM Person", Person.class).getResultList()
        );
    }

    public void delete(Long id) {
        inTransaction(session -> 
            Optional.ofNullable(session.find(Person.class, id))
                    .ifPresent(session::remove)
        );
    }

    @Override
    public void close() {
        Optional.ofNullable(sessionFactory)
                .filter(Predicate.not(SessionFactory::isClosed))
                .ifPresent(SessionFactory::close);
    }
}