package service;

import model.Customer;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class CustomerService {
    // Static single instance for global access
    private static final CustomerService INSTANCE = new CustomerService();

    // Map storing email as the Key, Customer object as the Value
    private final Map<String, Customer> customers = new HashMap<>();

    // Private constructor prevents outside instantiation
    private CustomerService() {}

    public static CustomerService getInstance() {
        return INSTANCE;
    }

    public void addCustomer(String email, String firstName, String lastName) {
        Customer customer = new Customer(firstName, lastName, email);
        customers.put(email, customer);
    }

    public Customer getCustomer(String customerEmail) {
        return customers.get(customerEmail);
    }

    public Collection<Customer> getAllCustomers() {
        return customers.values();
    }
}